# 🏦 AI BankApp — GitOps Pipeline (Local + Cloud)

> A production-grade Spring Boot Banking Application with a fully automated
> GitOps CI/CD pipeline using **GitHub Actions → DockerHub → Argo CD**.
>
> 💻 Run it **locally with Minikube** (free) or ☁️ deploy to **Amazon EKS** (production).

---

## 📐 Architecture

```
Developer Push
      │
      ▼
┌─────────────────────────────────────────┐
│  GitHub  (feat/gitops-devops branch)    │
│  ├── src/          (Java source)        │
│  └── k8s/manifests (K8s YAML files)    │
└────────────────┬────────────────────────┘
                 │ triggers CI
                 ▼
┌─────────────────────────────────────────┐
│         GitHub Actions                  │
│  1. mvn clean package  (build)          │
│  2. mvn test           (test + lint)    │
│  3. docker build + push → DockerHub    │
│  4. Update image tag in deployment.yaml │
│  5. git commit + push  (GitOps commit) │
└────────────────┬────────────────────────┘
                 │ git push → main
                 ▼
┌─────────────────────────────────────────┐
│           Argo CD                       │
│  • Polls k8s/manifests every 3 min      │
│  • Detects new image tag commit         │
│  • Compares desired vs live state       │
│  • Auto-syncs + Rolling Update (0 DT)  │
└────────────────┬────────────────────────┘
                 │ applies manifests
                 ▼
        ┌────────┴────────┐
        │                 │
┌───────▼──────┐  ┌───────▼──────────┐
│   Minikube   │  │   Amazon EKS     │
│  (Local Dev) │  │  (Production)    │
│  Free!       │  │  Paid            │
└──────────────┘  └──────────────────┘
```

---

## 🆚 Local vs Cloud — Which Should I Use?

| | Local (Minikube) | Cloud (AWS EKS) |
|---|---|---|
| **Cost** | Free | ~₹500–₹2000/day |
| **Setup time** | ~15 mins | ~45 mins |
| **AWS account needed** | No | Yes |
| **Good for** | Learning & testing | Real production |

Start with Minikube. Move to EKS only when you're ready for production.

---

## 🗂 Project Structure

```
AI-BankApp-DevOps/
├── src/
│   ├── main/java/com/bankapp/
│   │   ├── AIBankAppApplication.java
│   │   ├── controller/AccountController.java
│   │   ├── service/AccountService.java
│   │   ├── model/Account.java
│   │   ├── model/Transaction.java
│   │   └── repository/
│   └── main/resources/application.properties
├── .github/workflows/ci-cd.yml      ← GitHub Actions pipeline
├── k8s/manifests/
│   ├── namespace.yaml
│   ├── deployment.yaml              ← image tag auto-updated by CI
│   ├── service.yaml
│   ├── ingress.yaml
│   ├── hpa.yaml
│   └── configmap-and-secrets.yaml
├── argocd/application.yaml         ← ArgoCD Application resource
├── Dockerfile                      ← Multi-stage build
└── pom.xml
```

---

## 🚀 REST API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/accounts` | Create new account |
| GET | `/api/v1/accounts` | List all accounts |
| GET | `/api/v1/accounts/{id}` | Get account by ID |
| GET | `/api/v1/accounts/number/{accNo}` | Get account by number |
| POST | `/api/v1/accounts/{accNo}/deposit` | Deposit funds |
| POST | `/api/v1/accounts/{accNo}/withdraw` | Withdraw funds |
| POST | `/api/v1/accounts/transfer` | Transfer between accounts |
| GET | `/api/v1/accounts/{id}/transactions` | Transaction history |
| GET | `/actuator/health` | Health check (K8s probe) |

---

## ⚙️ Prerequisites

### Required for Both Local & Cloud
- Java 17 — https://adoptium.net
- Maven 3.9+ — https://maven.apache.org/download.cgi
- Docker Desktop — https://www.docker.com/products/docker-desktop
- kubectl — https://kubernetes.io/docs/tasks/tools
- Git — https://git-scm.com/downloads

### Required for Local Only
- Minikube — https://minikube.sigs.k8s.io/docs/start

### Required for Cloud Only
- AWS CLI — https://aws.amazon.com/cli
- eksctl — https://eksctl.io/installation
- AWS account with IAM credentials

---

## 💻 Local Setup (Minikube) — Free, No Cloud Needed

### Step 1 — Install and Start Minikube

```bash
# macOS
brew install minikube

# Windows (PowerShell as Admin)
winget install minikube

# Linux
curl -LO https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
sudo install minikube-linux-amd64 /usr/local/bin/minikube

# Start the cluster (requires Docker Desktop to be running)
minikube start --cpus=2 --memory=4096
minikube addons enable ingress

# Verify
kubectl get nodes
# Should show: minikube   Ready
```

### Step 2 — Run the App Locally First

```bash
git clone https://github.com/YOUR_ORG/AI-BankApp-DevOps.git
cd AI-BankApp-DevOps
mvn spring-boot:run
# Visit: http://localhost:8080/actuator/health
```

### Step 3 — Install Argo CD on Minikube

```bash
kubectl create namespace argocd
kubectl apply -n argocd \
  -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

# Get admin password
kubectl -n argocd get secret argocd-initial-admin-secret \
  -o jsonpath="{.data.password}" | base64 -d

# Open Argo CD dashboard
kubectl port-forward svc/argocd-server -n argocd 8090:443
# Visit: https://localhost:8090  (user: admin, pass: from above)
```

### Step 4 — Apply Kubernetes Manifests

```bash
# Create namespace + deploy the app
kubectl apply -f k8s/manifests/

# Create the DB secret (H2 in-memory for local)
kubectl create secret generic bankapp-secrets \
  --from-literal=DB_URL="jdbc:h2:mem:bankdb" \
  --from-literal=DB_USER="sa" \
  --from-literal=DB_PASS="" \
  -n bankapp

# Verify everything is running
kubectl get all -n bankapp
```

### Step 5 — Connect Argo CD to Your GitHub

```bash
kubectl apply -f argocd/application.yaml
```

Open https://localhost:8090 — you should see `ai-bankapp` as Synced and Healthy.

### Step 6 — Access the Running App

```bash
# Minikube auto-opens the app in your browser
minikube service ai-bankapp-svc -n bankapp

# OR manually forward the port
kubectl port-forward svc/ai-bankapp-svc 8080:80 -n bankapp
# Visit: http://localhost:8080
```

### Cleanup (Local)

```bash
minikube stop       # Pause the cluster (keeps data)
minikube delete     # Fully delete everything
```

---

## ☁️ Cloud Setup (AWS EKS) — Production

### Step 1 — Configure AWS

```bash
aws configure
# Enter: Access Key ID, Secret Key, Region (e.g. ap-south-1), Output: json
```

### Step 2 — Create EKS Cluster

```bash
# Takes ~15-20 minutes
eksctl create cluster \
  --name ai-bankapp-cluster \
  --region ap-south-1 \
  --nodegroup-name bankapp-nodes \
  --node-type t3.medium \
  --nodes 2 \
  --nodes-min 2 \
  --nodes-max 5 \
  --managed

# Verify
kubectl get nodes
```

### Step 3 — Install Argo CD on EKS

```bash
kubectl create namespace argocd
kubectl apply -n argocd \
  -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml

kubectl -n argocd get secret argocd-initial-admin-secret \
  -o jsonpath="{.data.password}" | base64 -d

kubectl port-forward svc/argocd-server -n argocd 8090:443
```

### Step 4 — Apply Manifests

```bash
kubectl apply -f k8s/manifests/

# For production — use your RDS PostgreSQL URL
kubectl create secret generic bankapp-secrets \
  --from-literal=DB_URL="jdbc:postgresql://YOUR_RDS_ENDPOINT:5432/bankdb" \
  --from-literal=DB_USER="bankadmin" \
  --from-literal=DB_PASS="your-secure-password" \
  -n bankapp

kubectl apply -f argocd/application.yaml
```

### Cleanup (Cloud — avoids charges)

```bash
kubectl delete namespace bankapp
kubectl delete namespace argocd
eksctl delete cluster --name ai-bankapp-cluster --region ap-south-1
```

---

## 🔑 GitHub Secrets (Required for CI/CD)

In your GitHub repo → Settings → Secrets → Actions:

| Secret | Value |
|--------|-------|
| `DOCKERHUB_USERNAME` | Your DockerHub username |
| `DOCKERHUB_TOKEN` | DockerHub access token |
| `GITOPS_PAT` | GitHub Personal Access Token (repo scope) |

---

## 🔄 GitOps Flow

1. Developer pushes code to `main`
2. GitHub Actions builds JAR → runs tests → pushes Docker image to DockerHub
3. GitHub Actions updates the `image:` tag in `k8s/manifests/deployment.yaml` and commits back
4. Argo CD detects the new commit → compares desired vs live state → auto-syncs
5. Minikube / EKS performs a **Rolling Update** with zero downtime

---

## 🛡️ Features

- ✅ Zero-downtime deployments (RollingUpdate strategy)
- ✅ Auto-scaling — HPA (2–10 replicas based on CPU/memory)
- ✅ Health probes — Liveness, Readiness & Startup via Spring Actuator
- ✅ Non-root container (security context enforced)
- ✅ Resource limits (CPU & memory)
- ✅ GitOps drift detection — Argo CD `selfHeal: true`
- ✅ Runs fully on local machine with Minikube — no cloud required
