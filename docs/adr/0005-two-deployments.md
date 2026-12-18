# Two deployments: nginx frontend and Spring Boot backend

The platform ships as two Kubernetes deployments - an nginx container serving
the built Angular app and the Spring Boot backend - instead of one container
where Spring serves the SPA. This keeps frontend and backend independently
deployable and each container single-purpose; the price is CORS configuration
between the two origins and two images to maintain. `ng serve` with a proxy
stays the development workflow.

Kubernetes manifests live in this repository's `deploy/` folder rather than in
the workspace `ops/` repo (which is still empty); revisit if `ops/` becomes the
shared home for cluster-wide configuration.
