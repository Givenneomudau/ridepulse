const express = require('express');
const { v4: uuid } = require('uuid');
const db = require('../db/db');
const { authenticate } = require('../middleware/auth');

const router = express.Router();
router.use(authenticate);

// GET /api/bookings?status=upcoming|past|cancelled
router.get('/', (req, res) => {
  const { status } = req.query;
  let sql = 'SELECT * FROM bookings WHERE user_id = ?';
  const params = [req.userId];
  if (status) {
    sql += ' AND status = ?';
    params.push(status);
  }
  sql += ' ORDER BY created_at DESC';
  const bookings = db.prepare(sql).all(...params);
  res.json({ bookings });
});

// POST /api/bookings
router.post('/', (req, res) => {
  const { route_id, bus_id, seat_number, ticket_type, recurring } = req.body || {};
  if (!route_id) return res.status(400).json({ errors: ['route_id is required.'] });

  const route = db.prepare('SELECT * FROM routes WHERE id = ?').get(route_id);
  if (!route) return res.status(404).json({ errors: ['Route not found.'] });

  const id = uuid();
  const qrCode = `RIDEPULSE:${id}:${req.userId}:${Date.now()}`;

  db.prepare(
    `INSERT INTO bookings (id, user_id, route_id, bus_id, seat_number, ticket_type, status, qr_code, price, recurring)
     VALUES (?, ?, ?, ?, ?, ?, 'upcoming', ?, ?, ?)`
  ).run(
    id,
    req.userId,
    route_id,
    bus_id || null,
    seat_number || null,
    ticket_type || 'single',
    qrCode,
    route.price,
    recurring ? 1 : 0
  );

  if (bus_id) {
    db.prepare('UPDATE buses SET seats_taken = seats_taken + 1 WHERE id = ?').run(bus_id);
  }

  const booking = db.prepare('SELECT * FROM bookings WHERE id = ?').get(id);
  res.status(201).json({ booking });
});

// PATCH /api/bookings/:id/cancel
router.patch('/:id/cancel', (req, res) => {
  const booking = db
    .prepare('SELECT * FROM bookings WHERE id = ? AND user_id = ?')
    .get(req.params.id, req.userId);
  if (!booking) return res.status(404).json({ errors: ['Booking not found.'] });

  db.prepare("UPDATE bookings SET status = 'cancelled' WHERE id = ?").run(booking.id);
  if (booking.bus_id) {
    db.prepare('UPDATE buses SET seats_taken = MAX(0, seats_taken - 1) WHERE id = ?').run(booking.bus_id);
  }
  const updated = db.prepare('SELECT * FROM bookings WHERE id = ?').get(booking.id);
  res.json({ booking: updated });
});

module.exports = router;
