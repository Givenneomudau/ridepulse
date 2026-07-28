const express = require('express');
const cors = require('cors');
const http = require('http');
require('dotenv').config();

const authRoutes = require('./routes/auth');
const routesRoutes = require('./routes/routes');
const bookingsRoutes = require('./routes/bookings');
const profileRoutes = require('./routes/profile');
const { attachLiveTracking } = require('./ws/liveTracking');

const app = express();
app.use(cors());
app.use(express.json());

app.get('/api/health', (req, res) => res.json({ status: 'ok', time: new Date().toISOString() }));

app.use('/api/auth', authRoutes);
app.use('/api/routes', routesRoutes);
app.use('/api/bookings', bookingsRoutes);
app.use('/api/profile', profileRoutes);

// Central error handler so malformed input never crashes the server
app.use((err, req, res, next) => {
  console.error(err);
  res.status(500).json({ errors: ['Unexpected server error.'] });
});

const server = http.createServer(app);
attachLiveTracking(server);

// Only bind a port when run directly (e.g. `node server.js`), not when
// required by test files via supertest, which drives `app` in-memory.
if (require.main === module) {
  const PORT = process.env.PORT || 3000;
  server.listen(PORT, () => {
    console.log(`RidePulse API listening on port ${PORT}`);
    console.log(`WebSocket live-tracking available at ws://localhost:${PORT}/ws/live`);
  });
}

module.exports = app;
