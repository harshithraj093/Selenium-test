#!/bin/bash
set -e

echo "=== Kubernetes Auto-scaling Demo ==="
echo ""

# Step 1: Kill any existing port-forward on 5000
echo ">> Cleaning up any existing port-forward on port 5000..."
pkill -f "kubectl port-forward svc/demo-app" 2>/dev/null || true
sleep 1

# Step 2: Check metrics-server
echo ">> Checking metrics-server..."
METRICS_READY=$(kubectl get pods -n kube-system | grep metrics-server | grep "1/1" | wc -l | tr -d ' ')
if [ "$METRICS_READY" = "0" ]; then
  echo "   metrics-server not ready — enabling addon..."
  minikube addons enable metrics-server
  echo "   Waiting for metrics-server to start (up to 60 seconds)..."
  for i in {1..12}; do
    READY=$(kubectl get pods -n kube-system | grep metrics-server | grep "1/1" | wc -l | tr -d ' ')
    if [ "$READY" = "1" ]; then
      echo "   metrics-server is ready."
      break
    fi
    echo "   Still waiting... ($((i*5))s)"
    sleep 5
  done
else
  echo "   metrics-server is ready."
fi

# Step 3: Remove stale cached image from Minikube
echo ""
echo ">> Removing stale demo-app image from Minikube cache..."
minikube image rm demo-app:latest 2>/dev/null || true
echo "   Cache cleared."

# Step 4: Build fresh image
echo ">> Building fresh demo-app image..."
docker build -t demo-app:latest ./demo --quiet
echo "   Image built."

# Step 5: Load fresh image into Minikube
echo ">> Loading image into Minikube..."
minikube image load demo-app:latest
echo "   Image loaded."

# Step 6: Delete existing deployment to force fresh pod
echo ""
echo ">> Removing any existing demo deployment..."
kubectl delete -f demo/k8s/demo-deployment.yaml 2>/dev/null || true
sleep 2

# Step 7: Apply manifest fresh
echo ">> Applying demo deployment..."
kubectl apply -f demo/k8s/demo-deployment.yaml

# Step 8: Wait for pod to be running
echo ">> Waiting for pod to be Running..."
kubectl wait --for=condition=ready pod -l app=demo-app --timeout=90s
echo "   Pod is ready."

# Step 9: Start port-forward silently in background
echo ""
echo ">> Starting port-forward on http://localhost:5000 ..."
kubectl port-forward svc/demo-app 5000:5000 > /dev/null 2>&1 &
PORT_FORWARD_PID=$!

# Step 10: Wait for port-forward to be ready with retries
echo ">> Verifying /load endpoint..."
RESPONSE=""
for i in {1..10}; do
  sleep 2
  RESPONSE=$(curl -s --max-time 3 http://localhost:5000/load 2>/dev/null || true)
  if echo "$RESPONSE" | grep -q "pod:"; then
    echo "   OK: $RESPONSE"
    break
  fi
  echo "   Waiting for port-forward... ($((i*2))s)"
done

if ! echo "$RESPONSE" | grep -q "pod:"; then
  echo "   ERROR: could not reach /load after 20 seconds."
  echo "   Response: $RESPONSE"
  echo "   Check: kubectl describe pod -l app=demo-app"
  kill $PORT_FORWARD_PID 2>/dev/null || true
  exit 1
fi
echo ""

# Step 11: Show HPA status
echo ">> Current HPA status:"
kubectl get hpa
echo ""

# Step 12: Launch load loops automatically
echo ">> Starting 2 parallel load loops..."
for j in 1 2; do
  while true; do curl -s http://localhost:5000/load; echo; sleep 0.5; done &
done
echo "   Load loops running. Watch the responses below."
echo ""

# Step 13: Watch HPA in background and print updates
echo "============================================"
echo "  Demo is running."
echo "  Watch pod names in the responses — they will alternate"
echo "  as Kubernetes adds a new pod under load."
echo ""
echo "  Checking HPA every 15 seconds..."
echo "============================================"
echo ""

# Clean up everything on Ctrl+C
trap "echo ''; echo '>> Cleaning up...'; \
  pkill -f 'curl.*localhost:5000' 2>/dev/null || true; \
  kill $PORT_FORWARD_PID 2>/dev/null || true; \
  kubectl delete -f demo/k8s/demo-deployment.yaml 2>/dev/null || true; \
  echo 'Done.'" EXIT

# Print HPA status every 15 seconds so scaling is visible
while true; do
  sleep 15
  echo ""
  echo "--- HPA status ---"
  kubectl get hpa
  echo "------------------"
  echo ""
done
