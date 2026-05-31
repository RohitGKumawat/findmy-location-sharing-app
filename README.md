# FindMy — Full-Stack Location Sharing App

A GitHub-ready portfolio project using Java + Spring Boot, React, PostgreSQL, JWT auth, WebSockets/STOMP, and Mapbox.

## Features

- Sign up / login / refresh tokens / logout
- Forgot password reset token flow
- Friend invites, accept/reject, block
- Live location sharing with 15 min / 1 hr / always
- Stop sharing
- Map UI with live moving markers
- Marker popup with last updated, speed, battery, exact/approx status
- WebSocket/STOMP live location stream
- Online / last seen presence heartbeat
- Location history by day
- Exact vs approximate location
- Invisible mode
- Geofence alert API and WebSocket notification topic

## Structure

```txt
backend/    Spring Boot API + WebSocket server
frontend/   React + Vite client
docker-compose.yml
```

## Local run

### 1. Database

```bash
docker compose up -d
```

### 2. Backend

```bash
cd backend
cp .env.example .env
mvn spring-boot:run
```

Backend: `http://localhost:8080`

### 3. Frontend

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

Frontend: `http://localhost:5173`

## Backend env

```txt
PORT=8080
JDBC_DATABASE_URL=jdbc:postgresql://localhost:5432/findmy
DB_USERNAME=findmy
DB_PASSWORD=findmy
APP_JWT_SECRET=change-this-secret-to-a-long-random-256-bit-value
APP_CORS_ALLOWED_ORIGINS=http://localhost:5173
```

## Frontend env

```txt
VITE_API_BASE_URL=http://localhost:8080/api
VITE_WS_URL=http://localhost:8080/ws
VITE_MAPBOX_TOKEN=your_mapbox_token_here
```

The app still works without a Mapbox token, but it shows a fallback location list instead of a map.

## WebSocket

Connect to `/ws` using STOMP with connect header:

```txt
Authorization: Bearer <accessToken>
```

Send location:

```txt
/app/location.update
```

Subscribe to:

```txt
/topic/location/{userId}
/topic/presence
/topic/geofence/{yourUserId}
```

## Main API routes

```txt
POST   /api/auth/signup
POST   /api/auth/login
POST   /api/auth/refresh
POST   /api/auth/logout
POST   /api/auth/forgot-password
POST   /api/auth/reset-password

GET    /api/friends
GET    /api/friends/pending
POST   /api/friends/invite
POST   /api/friends/{friendshipId}/accept
POST   /api/friends/{friendshipId}/reject
POST   /api/friends/{friendId}/block

POST   /api/sharing/start
DELETE /api/sharing/{targetUserId}/stop
GET    /api/sharing/me

POST   /api/location
GET    /api/location/latest/{userId}
GET    /api/location/history?userId={uuid}&date=2026-05-31

GET    /api/privacy
PUT    /api/privacy

GET    /api/geofences
POST   /api/geofences
DELETE /api/geofences/{id}
```

## Demo script for recruiters

1. Open two browsers and create two users.
2. User A invites User B.
3. User B accepts.
4. User A starts sharing for 15 minutes.
5. User B sees User A update live.
6. Toggle approximate location and invisible mode.
7. Show day history.
8. Add a geofence and explain the alert flow.

## Deployment

### Backend on Render/Railway

Use the `backend` directory. Set:

```txt
JDBC_DATABASE_URL=jdbc:postgresql://HOST:PORT/DB
DB_USERNAME=...
DB_PASSWORD=...
APP_JWT_SECRET=...
APP_CORS_ALLOWED_ORIGINS=https://your-vercel-app.vercel.app
```

### Frontend on Vercel

Use the `frontend` directory. Set:

```txt
VITE_API_BASE_URL=https://your-backend-url/api
VITE_WS_URL=https://your-backend-url/ws
VITE_MAPBOX_TOKEN=...
```

## Production improvements

- Real email provider for password reset
- Mobile background location service
- Push notifications
- Better WebSocket authorization per topic
- Rate limiting
- Audit logs
- End-to-end encryption for location updates
- CI tests
