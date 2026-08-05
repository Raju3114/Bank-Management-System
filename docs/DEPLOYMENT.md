# NovaBank — Deployment Guide

This guide explains how to build and deploy the NovaBank Bank Management System to
production. NovaBank is a zero-framework full-stack app: a **Java 17 `HttpServer`**
serves both the **REST API** and the **built React frontend**, backed by a **MySQL**
database.

---

## 1. Production Prerequisites

| Component | Requirement |
|---|---|
| Java | JDK **17+** (runtime only needs a JRE 17) |
| MySQL | MySQL **8.x** reachable over TCP |
| Frontend build | Node.js **18+** + npm (build-time only) |
| Backend build | Maven **3.8+** (build-time only) |

The runnable artifact is a single self-contained fat JAR
(`target/bank-management-system-1.0.0-jar-with-dependencies.jar`), so a production
host only needs a JRE — no Maven or Node at runtime.

---

## 2. Environment Variables

All configuration is supplied through environment variables. Nothing is hardcoded.

| Variable | Required | Default | Description |
|---|---|---|---|
| `PORT` | no | `8080` | HTTP port. Hosting platforms inject this automatically. |
| `DB_HOST` | no | `localhost` | MySQL host |
| `DB_PORT` | no | `3306` | MySQL port |
| `DB_NAME` | no | `bank_db` | Database name (created automatically if missing) |
| `DB_USER` | no | `root` | MySQL user |
| `DB_PASSWORD` | **yes** | *(empty)* | MySQL password |
| `FRONTEND_URL` | no | *(dev only)* | Allowed browser origin for CORS. Set to the URL where the frontend is served. |
| `APP_MODE` | no | *(interactive)* | Set to `server` for headless/server-only deployment |

> **Security:** `DB_PASSWORD` (and any real credentials) must come from the
> environment or the git-ignored `db.local.properties` file — never from the
> committed `db.properties` (which holds placeholders only).

### CORS behaviour

- Same-origin deployment (frontend + API behind the same URL): no CORS is needed —
  leave `FRONTEND_URL` unset.
- Cross-origin development: `http://localhost:5173` is allowed automatically.
- Production split deployment: set `FRONTEND_URL` (e.g. `https://nova-bank.example.com`).
  Only that origin receives the `Access-Control-Allow-Origin` header; all others are
  rejected by the browser.

### Run mode

- Interactive: default — starts the REST API **and** the console CLI.
- Server-only / headless: set `APP_MODE=server` or pass `--server-only`. The console
  is skipped entirely and only the HTTP server runs. This is the recommended
  production mode.
- Even in default mode, if stdin is unavailable the console exits gracefully and the
  API keeps running.

---

## 3. Backend Build

```bash
# from the project root
mvn clean package
```

Produces:

- `target/bank-management-system-1.0.0.jar` — thin JAR (classes + resources)
- `target/bank-management-system-1.0.0-jar-with-dependencies.jar` — **runnable fat JAR** (use this)

`mvn clean package` also runs the unit test suite (7 tests) as part of the build.

---

## 4. Frontend Build

```bash
cd frontend
npm install
npx tsc --noEmit        # type check
npm run build           # emits ./dist
```

The production build is written to `frontend/dist`. The Java HTTP server serves this
directory when it exists, so no separate static file server is required.

Optional: set `VITE_API_BASE_URL` at build time **only** if the frontend is served
from a different origin than the API (see section 9). Leave it unset for the
default same-origin deployment.

---

## 5. Database Configuration

NovaBank resolves database settings in this priority order:

1. **Environment variables** — `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`
2. **Local override file** — `./db.local.properties` (git-ignored, ideal for local dev)
3. **Committed placeholders** — `src/main/resources/db.properties` (safe defaults only)
4. **Built-in defaults** — `localhost:3306/bank_db`, user `root`

The JDBC URL is constructed from these values at runtime
(`jdbc:mysql://host:port/db_name?...`), so a custom `DB_HOST` or `DB_PORT` needs no
code changes.

On startup the application automatically:

1. Connects to the MySQL server and creates the database if missing (`CREATE DATABASE IF NOT EXISTS`).
2. Executes `db_schema.sql` (tables + seed data) idempotently.

> Seed data uses `INSERT ... ON DUPLICATE KEY UPDATE`, so re-running the initializer
> will not duplicate or destroy existing rows.

### Local development without committing secrets

Create `db.local.properties` in the project root (already git-ignored):

```properties
db.host=localhost
db.port=3306
db.name=bank_db
db.user=root
db.password=your_real_password
```

Or export the equivalent `DB_*` variables.

---

## 6. Local Production Test

Simulate the exact production deployment on your machine:

```bash
# 1. Build the frontend
cd frontend && npm install && npm run build && cd ..

# 2. Build the backend
mvn clean package

# 3. Configure the database (one of):
#    export DB_HOST=localhost DB_PORT=3306 DB_NAME=bank_db DB_USER=root DB_PASSWORD=your_password
#    — or create ./db.local.properties (git-ignored) with the real password

# 4. Start in server-only mode
java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar --server-only
```

Then open <http://localhost:8080/> — the built React dashboard is served directly by
the Java server, no Vite needed.

Quick smoke test:

```bash
curl http://localhost:8080/api/customers
curl http://localhost:8080/api/accounts
curl http://localhost:8080/api/transactions/history
curl -I http://localhost:8080/favicon.ico   # 200, no 404
```

---

## 7. Deployment Architecture

```
Browser
   │
   ▼
┌──────────────────────────────────────────────┐
│   Java HttpServer (single process :PORT)     │
│   • REST API  (/api/*)                       │
│   • Static UI (frontend/dist)                │
│   • CORS (FRONTEND_URL)                      │
└──────────────────────┬───────────────────────┘
                       │ JDBC
                       ▼
             ┌────────────────────┐
             │   MySQL (managed)  │
             │     bank_db        │
             └────────────────────┘
```

The entire application ships as **one process** — the React build is embedded in the
same JAR/server. MySQL is expected to be provisioned separately (managed service or
another container). This is the simplest possible deployment for this stack.

### Docker (optional)

A multi-stage `Dockerfile` is included:

```bash
docker build -t novabank .
docker run -d --name novabank -p 8080:8080 \
  -e DB_HOST=your-mysql-host -e DB_PORT=3306 \
  -e DB_NAME=bank_db -e DB_USER=root \
  -e DB_PASSWORD=your_password \
  -e PORT=8080 \
  novabank
```

The image builds the frontend, builds the fat JAR, and runs in server-only mode
(`APP_MODE=server`). Supply `DB_*` and `PORT` at runtime.

---

## 8. How to Start the Backend

```bash
# Server-only (recommended for production / headless)
java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar --server-only
# or
APP_MODE=server java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar

# Interactive (development — REST API + console menu)
java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar

# Custom port
PORT=9090 java -jar target/bank-management-system-1.0.0-jar-with-dependencies.jar --server-only
```

The server binds to `0.0.0.0` so it is reachable from containers and the network.

---

## 9. How the Frontend Connects to the Backend

The React app calls the API through `frontend/src/lib/api.ts`, which prefixes every
request with an optional base URL and otherwise uses relative paths:

- **Development:** requests go to `/api/*` and Vite proxies them to
  `http://localhost:8080` (`frontend/vite.config.ts`).
- **Production (same origin):** the Java server serves both `frontend/dist` and
  `/api/*`, so relative `/api/*` paths work with **zero configuration**.
- **Split deployment (different origins):** set `VITE_API_BASE_URL` at build time:

  ```bash
  cd frontend
  VITE_API_BASE_URL=https://api.nova-bank.example.com npm run build
  ```

  Every request is then sent to `https://api.nova-bank.example.com/api/...`. In this
  case also set `FRONTEND_URL` on the backend to the frontend's origin so CORS allows
  the browser to read responses.

---

## 10. Troubleshooting

| Symptom | Cause / Fix |
|---|---|
| `Failed to connect to MySQL ... Verify DB_HOST/DB_PORT/...` | MySQL not running, or `DB_PASSWORD` not set. Set the `DB_*` env vars or create `db.local.properties`. |
| `Access denied for user 'root'@'localhost'` | Wrong password/user. Check `DB_USER` / `DB_PASSWORD`. |
| `[HTTP SERVER ERROR] Failed to start HTTP server` | Port already in use. Change `PORT` or stop the conflicting process. |
| Port 8080 works locally but not in deployment | Confirm the platform injects `PORT`; the server reads `PORT` at startup. |
| Frontend loads but API calls fail (CORS) | Set `FRONTEND_URL` on the backend to the frontend's exact origin. For same-origin deployment it is not needed. |
| Frontend shows old UI after deploy | Rebuild the frontend (`npm run build`) so `frontend/dist` is current; restart the JAR. |
| `favicon.ico` 404 in the browser console | Fixed in this project — `frontend/public/favicon.svg` and `favicon.ico` are served and referenced in `index.html`. |
| Database schema seems stale | The initializer is idempotent. To reset, drop the database (`DROP DATABASE bank_db`) and restart the app. |
| Console CLI crashes in a headless environment | Use `--server-only` / `APP_MODE=server`. Even without it, the console now exits gracefully when stdin is closed. |

---

## Related Files

- `Dockerfile` / `.dockerignore` — optional container deployment
- `.env.example` — backend environment variable template (placeholders only)
- `frontend/.env.example` — frontend build-time variable template
- `src/main/resources/db.properties` — committed placeholders (never real secrets)
- `db.local.properties` — git-ignored local credentials override
