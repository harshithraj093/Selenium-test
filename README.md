# Selenium Lab

A hands-on lab covering Selenium UI testing, Postman API testing, and Kubernetes container orchestration.

---

## Prerequisites

| Tool | Version | Install |
|------|---------|---------|
| Java JDK | 17+ | [adoptium.net](https://adoptium.net) |
| Maven | 3.8+ | [maven.apache.org](https://maven.apache.org) |
| VS Code | Latest | [code.visualstudio.com](https://code.visualstudio.com) |
| VS Code Java Extension Pack | Latest | Extension ID: `vscjava.vscode-java-pack` |
| Google Chrome | Latest | [chrome.google.com](https://chrome.google.com) |
| Git | Latest | [git-scm.com](https://git-scm.com) |
| Docker | Latest | [docker.com/get-started](https://docker.com/get-started) |
| Minikube | Latest | [minikube.sigs.k8s.io](https://minikube.sigs.k8s.io) |
| kubectl | Latest | [kubernetes.io/docs/tasks/tools](https://kubernetes.io/docs/tasks/tools) |

---

## Topic 1 — Selenium

### Get started

```bash
git clone <repo-url>
cd selenium-lab
```

### Run the robot demo

```bash
mvn test -Dtest=RaceTheRobotTest
```

Chrome opens and runs 10 logins automatically. Watch the console for results.

### Write your first test

Open `src/test/java/lab/MyFirstTest.java` and fill in the three blank lines using Find → Act → Check. Then run:

```bash
mvn test -Dtest=MyFirstTest
```

---

## Topic 2 — Postman / API Testing

Use Bruno, VS Code REST Client, or Postman.

### Practice API

Base URL: `https://jsonplaceholder.typicode.com`

| Verb | URL | What it does |
|------|-----|-------------|
| GET | /users/1 | Read user 1 |
| POST | /users | Create a new user |
| PUT | /users/1 | Update user 1 |
| DELETE | /users/1 | Delete user 1 |

### POST / PUT body

Set `Content-Type: application/json` and use:

```json
{
  "name": "Your Name",
  "email": "you@test.com"
}
```

### Expected status codes

| Verb | Expected status |
|------|----------------|
| GET | 200 OK |
| POST | 201 Created |
| PUT | 200 OK |
| DELETE | 200 OK |

---

## Topic 3 — Kubernetes

### Step 1 — Start Minikube

```bash
minikube start
```

Confirm it is running:

```bash
kubectl get nodes
```

You should see one node with status `Ready`.

### Step 2 — Build the Docker image

```bash
docker build -t selenium-lab:latest .
```

### Step 3 — Load the image into Minikube

```bash
minikube image load selenium-lab:latest
```

### Step 4 — Deploy

```bash
kubectl apply -f k8s/deployment.yaml
```

Check the pods are running:

```bash
kubectl get pods
```

### Step 5 — Scale up

```bash
kubectl scale deployment selenium-lab --replicas=3
```

Watch three pods appear:

```bash
kubectl get pods
```

### Step 6 — Break it (healing demo)

Copy a pod name from the list above, then delete it:

```bash
kubectl delete pod <pod-name>
```

Watch Kubernetes restart it automatically:

```bash
kubectl get pods
```

The pod count returns to 3 by itself.

### Step 7 — Run the tests as a Kubernetes Job

```bash
kubectl apply -f k8s/job.yaml
```

Watch the job run:

```bash
kubectl get jobs
kubectl get pods
```

Read the test output:

```bash
kubectl logs job/selenium-tests
```

### Step 8 — Clean up

```bash
kubectl delete -f k8s/
minikube stop
```

---

## Project structure

```
selenium-lab/
├── src/
│   └── test/java/lab/
│       ├── RaceTheRobotTest.java   # Robot demo — 10 logins
│       └── MyFirstTest.java        # Student starter file
├── k8s/
│   ├── deployment.yaml             # Kubernetes Deployment
│   └── job.yaml                    # Kubernetes Job (runs tests once)
├── Dockerfile                      # Containerises the test runner
├── pom.xml                         # Maven dependencies
└── README.md                       # This file
```

---

## Troubleshooting

**Chrome does not open when running from VS Code**
Confirm Chrome is installed. Run `google-chrome --version` or `chrome --version`.

**Maven not found**
Run `mvn --version`. If missing, install from maven.apache.org and add `bin/` to PATH.

**Minikube fails to start**
Confirm Docker is running first — `docker ps` should work. Then retry `minikube start`.

**Docker build fails on Chrome install**
Check internet access. The Dockerfile downloads Chrome during the build.

**kubectl logs shows no output**
The job may still be running. Wait a few seconds and retry. Check status with `kubectl get pods`.

**Pod stays in Pending state**
Run `kubectl describe pod <pod-name>` to see the reason. Usually an image pull issue — confirm `minikube image load` completed successfully.
