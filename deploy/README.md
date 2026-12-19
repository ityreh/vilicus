# Deployment - Raspberry Pi k3s cluster

Target: k3s with Traefik ingress and local-path storage. Two deployments
(nginx frontend, Spring Boot backend) plus PostgreSQL, as decided in ADR 0005.
The frontend proxies `/api` to the backend, so the browser only ever talks to
one origin.

## Prerequisites

- `kubectl` context pointing at the Pi cluster
- a container registry reachable from both the workstation and the cluster
- the images (see below) pushed to it

## 1. Build and push images

```bash
REGISTRY=registry.local:5000   # change to your registry
TAG=0.1.0

docker build -t $REGISTRY/vilicus/backend:$TAG .
docker build -t $REGISTRY/vilicus/frontend:$TAG frontend

docker push $REGISTRY/vilicus/backend:$TAG
docker push $REGISTRY/vilicus/frontend:$TAG
```

Set the tag in `deploy/kustomization.yaml` (`images:` section) - that is the
single place deployment tags live.

## 2. Create the database secret (once)

```bash
kubectl create namespace vilicus --dry-run=client -o yaml | kubectl apply -f -
kubectl -n vilicus create secret generic vilicus-db \
  --from-literal=username=vilicus \
  --from-literal=password='<strong password>'
```

`secrets.example.yaml` documents the shape; it is never applied.

## 3. Deploy

```bash
kubectl apply -k deploy
kubectl -n vilicus rollout status deploy/vilicus-postgres
kubectl -n vilicus rollout status deploy/vilicus-backend
kubectl -n vilicus rollout status deploy/vilicus-frontend
```

## 4. Access

Point `vilicus.local` at the Pi's ingress address (e.g. in `/etc/hosts` on
each household device, or via your router's DNS):

```
192.168.1.x  vilicus.local
```

Then open http://vilicus.local and run the setup wizard.

## Updating

```bash
docker build -t $REGISTRY/vilicus/backend:$NEW_TAG .
docker push $REGISTRY/vilicus/backend:$NEW_TAG
# bump the tag in deploy/kustomization.yaml
kubectl apply -k deploy
kubectl -n vilicus rollout status deploy/vilicus-backend
```

## Notes

- PostgreSQL data lives on a local-path PVC (`vilicus-postgres-data`).
  Back it up with `kubectl -n vilicus exec deploy/vilicus-postgres -- pg_dump ...`
  until automated backups exist.
- The ingress is plain HTTP on the LAN. TLS (Traefik + cert-manager or a local
  CA) is a later step; the session cookie is not marked `Secure` yet.
- One backend replica: sessions live in PostgreSQL, so scaling is possible
  later without changes.
