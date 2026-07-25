# TraceLens

A small OSINT and phishing investigation tool. Work in progress.

## Run the backend

Needs Java 17 and Maven.

```
cd backend
mvn spring-boot:run
```

Then open http://localhost:8080/api/ping, you should see `{"status":"ok"}`.

## Run the frontend

Needs Node 18+.

```
cd frontend
npm install
npm run dev
```

Open http://localhost:5173 (the backend must be running too).

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET | `/api/ping` | health check |
| GET | `/api/osint/ip?ip=8.8.8.8` | country, city, ISP of an IP |
| GET | `/api/osint/links?url=https://example.com` | links on a page and subdomains found |
| GET | `/api/osint/username?name=torvalds` | checks 6 sites for the username, in parallel |
