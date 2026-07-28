# RidePulse Backend (REST API + Real-Time WebSocket)

A Node.js/Express + SQLite backend for the RidePulse Android app. Handles
registration/login (bcrypt-hashed passwords, JWT sessions), routes/stops/bus
data, bookings with QR ticket codes, user settings, and a WebSocket server
that streams simulated real-time GPS bus positions.

## Tech stack
- Express 4 — REST API
- better-sqlite3 — embedded relational database (swap for Postgres/MySQL easily)
- bcryptjs — password hashing (12 salt rounds, never stores plaintext)
- jsonwebtoken — stateless auth tokens
- ws — WebSocket server for live bus tracking
- Jest + Supertest — unit/integration tests

## Run locally

```bash
npm install
cp .env.example .env
npm run seed      # inserts 3 sample routes, stops, and buses
npm start         # or: npm run dev (nodemon, auto-reload)
```

The API listens on `http://localhost:3000` and the WebSocket on
`ws://localhost:3000/ws/live`.

## Run tests

```bash
npx jest
```

## REST endpoints

| Method | Path                        | Auth | Description |
|--------|-----------------------------|------|--------------|
| POST   | /api/auth/register          | –    | Create account (name, email, password) |
| POST   | /api/auth/login             | –    | Login, returns JWT |
| GET    | /api/auth/me                | ✔    | Current user profile |
| GET    | /api/routes?query=&accessible=1&maxPrice=&eco=1 | ✔ | Search/filter routes, with stops + live bus |
| GET    | /api/routes/:id              | ✔    | Route detail |
| GET    | /api/routes/:id/bus          | ✔    | Current bus snapshot (poll fallback) |
| POST   | /api/bookings                | ✔    | Create booking (route_id, bus_id, seat_number, ticket_type) |
| GET    | /api/bookings?status=        | ✔    | List bookings (upcoming/past/cancelled) |
| PATCH  | /api/bookings/:id/cancel      | ✔    | Cancel a booking |
| GET    | /api/profile/settings         | ✔    | Get notification/accessibility settings |
| PUT    | /api/profile/settings         | ✔    | Update settings |

All authenticated routes require `Authorization: Bearer <token>`.

## WebSocket real-time tracking

Connect to `ws://<host>/ws/live?token=<JWT>&routeId=<routeId>`. The server
pushes a `bus_position` JSON message every 2 seconds (configurable via
`BUS_TICK_MS`) with interpolated GPS coordinates, ETA to next stop, and
occupancy level — this is what the app's Live Track screen and animated map
marker consume.

## Hosting for your demo video

Any free Node host works, e.g. **Render.com** or **Railway.app**:
1. Push this `backend/` folder to a GitHub repo.
2. Create a new Web Service on Render, connect the repo, set build command
   `npm install` and start command `npm start`.
3. Add environment variables from `.env.example` in the dashboard
   (use a strong random `JWT_SECRET`).
4. After the first deploy, run the seed once via the host's shell/console
   tab (`npm run seed`), or call it locally against the same DB before deploy.
5. Copy the deployed HTTPS URL (e.g. `https://ridepulse-api.onrender.com`)
   into the Android app's `RetrofitClient.BASE_URL` and
   `WebSocketManager.WS_BASE_URL` (use `wss://` for the WebSocket).

To show "what data is stored" in your video, you can open the SQLite file
with a tool like DB Browser for SQLite, or add a quick `GET /api/auth/me`
call in a REST client (Postman/Insomnia) alongside the hosting dashboard.
