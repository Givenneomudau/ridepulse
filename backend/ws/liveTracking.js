const WebSocket = require('ws');
const jwt = require('jsonwebtoken');
const db = require('../db/db');
require('dotenv').config();

/**
 * Real-time bus tracking over WebSocket.
 * Client connects to: ws://<host>/ws/live?token=<JWT>&routeId=<routeId>
 * Server pushes a JSON message every BUS_TICK_MS with the bus's interpolated
 * GPS position (lerp between consecutive stops), ETA, and occupancy.
 */
function attachLiveTracking(server) {
  const wss = new WebSocket.Server({ noServer: true });
  const tickMs = Number(process.env.BUS_TICK_MS || 2000);

  server.on('upgrade', (request, socket, head) => {
    const url = new URL(request.url, `http://${request.headers.host}`);
    if (url.pathname !== '/ws/live') {
      socket.destroy();
      return;
    }
    const token = url.searchParams.get('token');
    try {
      jwt.verify(token, process.env.JWT_SECRET || 'dev_secret');
    } catch (e) {
      socket.write('HTTP/1.1 401 Unauthorized\r\n\r\n');
      socket.destroy();
      return;
    }
    wss.handleUpgrade(request, socket, head, (ws) => {
      ws.routeId = url.searchParams.get('routeId');
      wss.emit('connection', ws, request);
    });
  });

  wss.on('connection', (ws) => {
    const interval = setInterval(() => sendUpdate(ws), tickMs);
    sendUpdate(ws);
    ws.on('close', () => clearInterval(interval));
    ws.on('error', () => clearInterval(interval));
  });

  function sendUpdate(ws) {
    if (ws.readyState !== WebSocket.OPEN) return;
    const bus = db.prepare('SELECT * FROM buses WHERE route_id = ? LIMIT 1').get(ws.routeId);
    if (!bus) return;

    const stops = db
      .prepare('SELECT * FROM stops WHERE route_id = ? ORDER BY sequence ASC')
      .all(ws.routeId);
    if (stops.length < 2) return;

    // Advance progress along the polyline (0..1 across whole route), looping.
    let progress = bus.progress + 0.02;
    if (progress >= 1) progress = 0;

    const segmentCount = stops.length - 1;
    const segFloat = progress * segmentCount;
    const segIndex = Math.min(Math.floor(segFloat), segmentCount - 1);
    const segT = segFloat - segIndex;

    const a = stops[segIndex];
    const b = stops[segIndex + 1];
    const lat = a.lat + (b.lat - a.lat) * segT;
    const lng = a.lng + (b.lng - a.lng) * segT;

    db.prepare('UPDATE buses SET lat = ?, lng = ?, progress = ? WHERE id = ?').run(
      lat,
      lng,
      progress,
      bus.id
    );

    const etaMinutes = Math.max(1, Math.round((1 - segT) * 3));
    const occupancyRatio = bus.seats_taken / bus.seats_total;
    const occupancy = occupancyRatio > 0.85 ? 'red' : occupancyRatio > 0.5 ? 'yellow' : 'green';

    ws.send(
      JSON.stringify({
        type: 'bus_position',
        busId: bus.id,
        routeId: ws.routeId,
        lat,
        lng,
        nextStop: b.name,
        etaMinutes,
        occupancy,
        seatsAvailable: bus.seats_total - bus.seats_taken,
        seatsTotal: bus.seats_total,
      })
    );
  }

  return wss;
}

module.exports = { attachLiveTracking };
