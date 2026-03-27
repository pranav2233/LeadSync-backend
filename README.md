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
- Before public deployment, replace `leadsync.jwt-secret` in `src/main/resources/application.yml`.
