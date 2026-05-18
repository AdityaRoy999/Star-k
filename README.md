# Idea Constellation

A small Java desktop app backed by a Java REST API and lightweight Postgres. The app lets you capture ideas as “stars,” tag their mood/category, rank their priority, and move them through simple statuses.

## Stack

- Desktop GUI: Java Swing
- Backend: Java 17 + Spring Boot REST API
- Database: PostgreSQL 16 Alpine
- Docker: Docker Compose for Postgres + backend, plus a desktop Dockerfile for image builds

## Run Backend And Database

```powershell
docker compose up --build
```

The backend will be available at:

```text
http://localhost:8080/api/health
```

Postgres is kept inside the Docker Compose network so it will not conflict with any local database already running on your machine.

## Run Desktop GUI On Windows

Open a second PowerShell window while Docker Compose is running:

```powershell
.\scripts\run-desktop.ps1
```

The desktop app defaults to `http://localhost:8080`. You can override it:

```powershell
$env:API_BASE_URL="http://localhost:8080"; .\scripts\run-desktop.ps1
```

## Useful API Calls

```powershell
Invoke-RestMethod http://localhost:8080/api/ideas
```

```powershell
Invoke-RestMethod http://localhost:8080/api/ideas `
  -Method Post `
  -ContentType "application/json" `
  -Body '{"title":"Build a solar desk lamp","note":"Sketch a foldable version with USB-C charging.","category":"Hardware","mood":"Inventive","priority":4}'
```

## Docker Notes

The practical local flow is Docker for the backend/database and the host JVM for the desktop GUI. A desktop image is also included and wired into Docker Compose under the optional `gui` profile:

```powershell
docker build -f desktop/Dockerfile -t constellation-desktop .
```

```powershell
docker compose --profile gui build
```

Running Swing GUI apps inside Docker requires a display server configuration, so the PowerShell script is the recommended desktop launch path on Windows.
