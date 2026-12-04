# Kubernetes Auto-scaling Demo

A tiny Flask app that shows which pod handled each request.
Used as an instructor demo during the Kubernetes lab to show auto-scaling and load balancing live.

---

## What students will see

- Each HTTP response shows the pod name that handled it
- Under load, a second pod appears automatically (HPA kicks in)
- Responses alternate between pod names — load balancing is visible
- When load stops, the extra pod terminates on its own

---

## Pre-session setup (do the day before)

### 1. Enable metrics-server

```bash
minikube addons enable metrics-server
```

Verify it is running (may take 1-2 minutes):

```bash
kubectl get pods -n kube-system | grep metrics-server
```

### 2. Build the demo image

Run from the repo root:

```bash
docker build -t demo-app:latest ./demo
```

### 3. Load into Minikube

```bash
minikube image load demo-app:latest
```

---

## Running the demo (quick start)

Run everything with one command from the repo root:

```bash
./demo/run-demo.sh
```

The script will:
1. Kill any existing port-forward on port 5000
2. Check metrics-server is ready (enables it if not)
3. Apply the demo manifest
4. Wait for the pod to be Running
5. Start port-forward in the background
6. Print instructions for the two terminals
7. Clean up everything on Ctrl+C

---

## Running the demo (manual steps)

### Step 1 — Deploy

```bash
kubectl apply -f demo/k8s/demo-deployment.yaml
```

This creates:
- A Deployment with 1 replica
- A NodePort Service on port 30080
- A HorizontalPodAutoscaler (min=1, max=5, target CPU=30%)

### Step 2 — Forward the port

On Mac with Docker driver, `minikube service` blocks the terminal.
Use `kubectl port-forward` in the background instead:

```bash
kubectl port-forward svc/demo-app 5000:5000 &
```

The app is now available at `http://localhost:5000` — no tunnel needed.

### Step 3 — Open two terminals side by side

**Terminal 1 — watch pods in real time:**

```bash
kubectl get pods -w
```

**Terminal 2 — send a loop of requests:**

```bash
for i in {1..200}; do curl -s http://localhost:5000; echo; done
```

### Step 4 — Watch what happens

- All responses initially come from one pod: `Hello from pod: demo-app-xxxxxxxxx-aaaaa`
- After ~30 seconds under load, a second pod appears in Terminal 1
- Responses start alternating between two pod names — load balancing in action
- After the loop ends, wait 1-2 minutes — the extra pod terminates automatically

---

## Prompts during the demo

**While requests are running:**
- "Watch the pod name in each response — notice anything changing?"
- "Who handled request 1? Who handled request 100? Same pod?"

**After the second pod appears:**
- "What just happened without you doing anything?"
- "How did Kubernetes know to add another pod?"

**After load stops and pod count drops:**
- "What happened to the second pod?"
- "Did you tell Kubernetes to remove it?"

---

## Optional — Show in Lens

Open Lens after Step 3 to show the visual view:
- CPU graph rising under load
- Replica count changing from 1 to 2
- Requests being distributed across pods

Keep this to 1 minute — it is a visual aid, not a new tool to teach.

---

## Clean up after the demo

```bash
kubectl delete -f demo/k8s/demo-deployment.yaml
```

---

## Troubleshooting

**Second pod never appears:**
  - Check metrics-server is running: `kubectl get pods -n kube-system | grep metrics`
  - HPA takes 30-60 seconds to react — keep the loop running longer
  - Check HPA status: `kubectl get hpa`

**curl: connection refused:**
  - Confirm port-forward is running: `ps aux | grep port-forward`
  - Re-run: `kubectl port-forward svc/demo-app 5000:5000 &`
  - Confirm the service is running: `kubectl get svc demo-app`

**Image pull error:**
  - Re-run `minikube image load demo-app:latest`
  - Confirm with `minikube image ls | grep demo-app`
