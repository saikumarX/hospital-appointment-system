# 🐳 Run the whole project with Docker

With Docker, nobody needs to install Java, Maven, MySQL or Node.js.
Only **Docker Desktop** is needed.

## Run
```bash
docker compose up -d --build
```
- The first build takes **10–20 minutes** (Docker downloads Maven, Node and all the libraries).
- Next time it takes about 1 minute.

Wait about 1–2 minutes after it finishes, then open:

| Open | What |
|---|---|
| http://localhost:3000 | The React app |
| http://localhost:8761 | Eureka (all 4 services should be UP) |
| http://localhost:1111 | Spring Boot Admin |
| http://localhost:9411 | Zipkin |

Admin login: `admin@hospital.com` / `admin123`

## Useful commands
| Command | What it does |
|---|---|
| `docker compose ps` | Shows every container and its status |
| `docker compose logs -f api-gateway` | Shows one service's logs (Ctrl + C to exit) |
| `docker compose down` | Stops everything (data stays saved) |
| `docker compose down -v` | Stops everything and **deletes the database data** |
| `docker compose up -d --build doctor-service` | Rebuilds one service after you change its code |

## How it works
- Each service has a **Dockerfile** with 2 stages:
  1. a Maven image **builds the JAR**
  2. a small Java image **runs the JAR**
- The frontend is built with Node and served by **Nginx**, which forwards `/api/...` to the API Gateway.
- Inside Docker, services find each other by **container name** (`mysql`, `service-registry`, `zipkin`),
  so `docker-compose.yml` overrides the `localhost` settings with **environment variables**.
  The `application.yml` files did not need to change.
- MySQL runs inside Docker with **no port published**, so your own MySQL on port 3306 keeps working.

## Before you run
Stop the services in STS and `npm run dev`, because they use the same ports (8080, 8761, 3000…).
