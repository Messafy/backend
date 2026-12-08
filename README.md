Messafy Backend

Messafy keeps personal notes private and makes sharing intentional. This repository contains the API behind account registration, email verification and the note lifecycle, including private and shared notes, tags, pinning and trash. Access rules are enforced on the server, and deleted notes are retained rather than immediately removed from storage.

Built with Java 21, Spring Boot 4 and MongoDB, the backend is a modular monolith organized around accounts, notes and notifications. Onion architecture keeps business rules independent of HTTP, persistence and framework code. Spring Modulith and architecture tests enforce those boundaries, while Spring Security, BCrypt and JWT handle authentication.

For local development, configure MONGO_URI, JWT_SECRET, EMAIL_USERNAME and EMAIL_PASSWORD in a .env file at the backend root, then run ./mvnw -Pdev spring-boot:run with Docker available. Spring Boot starts MongoDB 8.0 and Grafana LGTM from src/main/resources/docker-compose.yml, connects to them automatically and stops them when the application exits. The API runs at http://localhost:8080 and allows the local frontend at http://localhost:5173. Keep credentials out of version control.

Run ./mvnw test to check domain behavior, application services, HTTP contracts, persistence and module boundaries. Tests use embedded MongoDB and a local test mail server without requiring Docker. Requirements, diagrams and architecture decisions live in docs/.

To run the compose file without the backend, use docker compose -f src/main/resources/docker-compose.yml up -d; add `--profile backend` for the Java container and `--profile web` for React (5173) and Astro (4321) with hot reload.

Production runs on a VPS managed with Kamal, configured in the Messafy/infra repository. The Deploy with Kamal workflow, started manually, tests the backend, publishes a commit-tagged image to GHCR with Jib, then runs Kamal from infra to start it next to MongoDB and a Cloudflare Tunnel without downtime. Secrets and variables live in the `PRODUCTION` environment of this repository; the infra README lists them.
