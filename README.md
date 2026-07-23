# TraceLens

A small OSINT and phishing investigation tool. Work in progress.

## Run the backend

Needs Java 17 and Maven.

```
cd backend
mvn spring-boot:run
```

Then open http://localhost:8080/api/ping, you should see `{"status":"ok"}`.

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET | `/api/ping` | health check |
| GET | `/api/osint/ip?ip=8.8.8.8` | country, city, ISP of an IP |
