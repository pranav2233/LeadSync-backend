# LeadSync Backend

Standalone Kotlin + Spring Boot backend for LeadSync.

What it provides:

- email/password login
- JWT auth
- per-user snapshot sync
- SQLite persistence on your local machine

## Repo split

This folder is intended to be its own git repository. The Android app repo ignores `backend/`.

Initialize it locally:

```bash
cd backend
git init
git add .
git commit -m "Initial Spring backend"
```

## Run locally

```bash
cd backend
./gradlew bootRun
```

The server listens on `http://localhost:8000`.

For the Android emulator, use:

```text
http://10.0.2.2:8000
```

For a physical device, use your computer's LAN IP instead of `10.0.2.2`.

## Data storage

The SQLite file is stored at:

```text
backend/data/leadsync.db
```

## API

- `GET /health`
- `POST /auth/register`
- `POST /auth/login`
- `GET /sync/snapshot`
- `PUT /sync/snapshot`

## Notes

- The mobile app currently syncs a full-account snapshot instead of per-record conflict resolution.
- Before public deployment, set `LEADSYNC_JWT_SECRET` in your hosting platform.

## Free cloud deploy

This repo now includes a `render.yaml` and `Dockerfile` for a free Render web service.

Important limitation:

- Local development still falls back to SQLite at `data/leadsync.db`.
- Render deploys now use a free Render Postgres database instead of SQLite.
- Free Render Postgres expires 30 days after creation unless upgraded, so this is still for demo/testing use.

Deploy steps:

```bash
git add .
git commit -m "Add Render deployment"
git push origin main
```

Then in Render:

1. Create a new Blueprint from this GitHub repo.
2. Render will detect `render.yaml`.
3. Approve the free `web` service and free `Postgres` database creation.
4. After deploy, Render assigns a public URL like `https://leadsync-backend.onrender.com`.

Health check:

```text
https://<your-render-subdomain>.onrender.com/health
```
