# Travelathon Backend

Spring Boot 3.5.10 backend for event-based itinerary planner.

## Quick Start (Local)

```bash
# Create external network (once)
docker network create tf-live-network

# Start local PostgreSQL on host (port 5432)
# Ensure postgresql.conf and pg_hba.conf allow Docker subnet access

# Copy .env.example to .env and fill in API keys
cp .env.example .env
# Edit .env with your API keys

# Start backend only (connects to host PostgreSQL)
docker compose up --build
```

Backend runs on `http://localhost:8080`

## Production Deployment

### Prerequisites
- Oracle Cloud ARM64 Ubuntu server
- Docker & Docker Compose installed
- Domain pointing to server (e.g., `sumit.duckdns.org`)

### Server Setup

```bash
# Create external network
docker network create tf-live-network

# Copy .env.example to .env and fill in values
cp .env.example .env
# Edit .env with strong DB_PASSWORD and API keys
```

### Deploy

```bash
# Build and start production stack (backend + postgres)
docker compose -f docker-compose.prod.yml up --build -d

# Check logs
docker compose -f docker-compose.prod.yml logs -f
```

Services:
- Backend: `http://backend:8080` (internal)
- PostgreSQL: `postgres:5432` (internal)
- Health check: `http://backend:8080/health`

### Update

```bash
git pull
docker compose -f docker-compose.prod.yml build --no-cache backend
docker compose -f docker-compose.prod.yml up -d backend
```

### Backup Database

```bash
# Create dump
docker compose -f docker-compose.prod.yml exec -T postgres \
  pg_dump -U postgres -Fc travel_db > backup_$(date +%F).dump

# Copy to local
scp user@server:backup_$(date +%F).dump .
```

### Restore Database

```bash
# Copy dump to server
scp backup_2026-01-15.dump user@server:/tmp/

# Restore (run on server)
docker compose -f docker-compose.prod.yml exec -T postgres \
  pg_restore -U postgres -d travel_db --no-owner --no-privileges < /tmp/backup_2026-01-15.dump
```

## Environment Variables

| Variable | Description | Required |
|----------|-------------|----------|
| `DB_PASSWORD` | PostgreSQL password (strong!) | Yes (prod) |
| `TICKETMASTER_API_KEY` | Ticketmaster API key | Yes |
| `CRICAPI_API_KEY` | CricAPI key | Yes |
| `SPORTMONKS_API_KEY` | Sportmonks API key | Yes |
| `GROQ_API_KEY` | Groq API key | Yes |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed origins | Yes |

## Local Database Access (PostgreSQL on Host)

For local development, the backend connects to PostgreSQL on the host via `host.docker.internal:5432`.

### Configure PostgreSQL for Docker Access

1. **Find Docker subnet:**
   ```bash
   docker network inspect tf-live-network
   # Note the "Gateway" IP (e.g., 172.18.0.1)
   ```

2. **Edit `postgresql.conf`:**
   ```conf
   listen_addresses = 'localhost,172.18.0.1'  # Use your gateway IP
   ```

3. **Edit `pg_hba.conf`:**
   ```conf
   # TYPE  DATABASE  USER  ADDRESS           METHOD
   host    all       all   172.18.0.0/16     scram-sha-256
   ```

4. **Configure firewall:**
   ```bash
   sudo ufw allow from 172.18.0.0/16 to any port 5432
   ```

5. **Restart PostgreSQL:**
   ```bash
   sudo systemctl restart postgresql
   ```

## API Endpoints

- `GET /health` — Health check
- `POST /api/auth/signup` — User registration
- `POST /api/auth/login` — User login
- `POST /api/auth/logout` — User logout
- `GET /api/events` — List events (with filters)
- `GET /api/user/requests` — Get user travel requests
- `GET /api/user/bookings` — Get user bookings
- `POST /api/user/bookings` — Create booking
- `POST /api/ai/itinerary/json` — Generate structured itinerary
- `POST /api/ai/prompt` — Generate itinerary from prompt

## Tech Stack

- Java 17 (Eclipse Temurin)
- Spring Boot 3.5.10
- Maven
- Spring Data JPA / Hibernate
- PostgreSQL 18
- JWT Authentication