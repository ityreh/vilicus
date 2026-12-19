# 006 - Deployment on the Pi k3s cluster

| | |
|---|---|
| Status | review |
| Author | main + SubQ Savant |
| Date | 2026-12-19 |
| Related | ADR 0005, spec 005 |

## Problem

Vilicus exists only as a development setup on the workstation: docker-compose
Postgres, `mvn spring-boot:run` and `ng serve`. The household needs it
always-on in the local Kubernetes cluster, reachable from every device at one
address.

## Goals

- Reproducible container images for backend and frontend.
- A kustomize deployment in `deploy/` for the k3s cluster (Traefik ingress,
  local-path storage, local registry).
- PostgreSQL with persistent storage.
- Secrets created out of band; only an example committed.
- A documented build, push, deploy and update workflow.

## Non-goals

- TLS/HTTPS (later, Traefik + cert-manager or a local CA).
- Automated database backups.
- A CI pipeline - images are built on the workstation for now.
- High availability: one replica per deployment on one Pi.

## Constraints

- k3s defaults only: Traefik ingress, local-path storage class.
- The browser talks to one origin: the frontend nginx proxies `/api` to the
  backend, so the backend needs no production CORS.
- The Pi cannot build the images comfortably - builds happen on the
  workstation and go through the LAN registry.
- Secrets never live in the repo (workspace rule): `deploy/secrets.example.yaml`
  documents the shape, `kubectl create secret` creates the real one.

## Proposed design

### Images

| Image | Content |
|---|---|
| `registry.local:5000/vilicus/backend:<tag>` | multi-stage: Maven + JDK 25 build, `eclipse-temurin:25-jre` runtime, port 8080 |
| `registry.local:5000/vilicus/frontend:<tag>` | multi-stage: Node 24 build, nginx serving `dist/frontend/browser` and proxying `/api` to `vilicus-backend:8080`, port 80 |

Tags are set in exactly one place: the `images:` section of
`deploy/kustomization.yaml`.

### Manifests (`deploy/`)

```
deploy/
├── kustomization.yaml        namespace + resources + image tags
├── namespace.yaml
├── ingress.yaml              vilicus.local -> vilicus-frontend:80 (Traefik)
├── secrets.example.yaml      not applied
├── postgres/                 PVC 5Gi local-path, Deployment (Recreate), Service :5432
├── backend/                  Deployment + Service :8080
└── frontend/                 nginx ConfigMap, Deployment + Service :80
```

- Probes: TCP for the backend (no actuator endpoint yet), HTTP for the
  frontend, `pg_isready` for Postgres.
- Resources sized for a Pi: backend 384Mi request/1Gi limit, Postgres
  256Mi/512Mi, frontend 32Mi/96Mi.
- Postgres 18 mounts `/var/lib/postgresql` with
  `PGDATA=/var/lib/postgresql/18/docker` (the 18+ image layout).
- Session state lives in Postgres (Spring Session JDBC), so the backend could
  scale out later without changes.

## Acceptance criteria

- [ ] `kubectl kustomize deploy` renders all resources and the YAML parses
      (verified locally; applying needs the cluster).
- [ ] `docker build` succeeds for both images.
- [ ] `deploy/README.md` covers build, push, secret creation, apply, update.
- [ ] On the cluster: all pods Ready, `http://vilicus.local` shows the setup
      wizard, and Postgres data survives a pod restart (PVC).

## Task breakdown

1. **Backend image**: multi-stage Dockerfile + `.dockerignore`, build verified.
2. **Frontend image**: multi-stage Dockerfile, nginx config as ConfigMap.
3. **Manifests**: namespace, Postgres, backend, frontend, ingress, kustomize.
4. **Docs**: deploy README with the full workflow.
5. **Validation**: kustomize render + both image builds (cluster apply is the
   household's step).

## Open questions

| Question | Owner | Answer |
|---|---|---|
| Registry address and hostname? | you | `registry.local:5000` is assumed |
| Who runs `kubectl apply` on the Pi - you from the workstation? | you | |

## Implementation notes (2026-12-19)

Verified locally: `kubectl kustomize deploy` renders 10 resources and the YAML
parses; both images build and run (frontend serves the SPA, backend reaches
Postgres and answers `/api/setup/status`). Applying to the Pi cluster and the
PVC-survives-restart check remain for the household, per `deploy/README.md`.
