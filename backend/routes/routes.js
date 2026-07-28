const express = require('express');
const db = require('../db/db');
const { authenticate } = require('../middleware/auth');

const router = express.Router();

// GET /api/routes?query=&accessible=1&maxPrice=&eco=1
router.get('/', authenticate, (req, res) => {
  const { query, accessible, maxPrice, eco } = req.query;

  let sql = 'SELECT * FROM routes WHERE 1=1';
  const params = [];

  if (query) {
    sql += ' AND (name LIKE ? OR short_name LIKE ?)';
    params.push(`%${query}%`, `%${query}%`);
  }
  if (accessible === '1') {
    sql += ' AND accessible = 1';
  }
  if (eco === '1') {
    sql += ' AND eco_friendly = 1';
  }
  if (maxPrice) {
    sql += ' AND price <= ?';
    params.push(Number(maxPrice));
  }

  const routes = db.prepare(sql).all(...params);

  const withDetails = routes.map((r) => {
    const stops = db
      .prepare('SELECT * FROM stops WHERE route_id = ? ORDER BY sequence ASC')
      .all(r.id);
    const bus = db.prepare('SELECT * FROM buses WHERE route_id = ? LIMIT 1').get(r.id);
    return { ...r, stops, bus };
  });

  res.json({ routes: withDetails });
});

// GET /api/routes/:id
router.get('/:id', authenticate, (req, res) => {
  const route = db.prepare('SELECT * FROM routes WHERE id = ?').get(req.params.id);
  if (!route) return res.status(404).json({ errors: ['Route not found.'] });

  const stops = db
    .prepare('SELECT * FROM stops WHERE route_id = ? ORDER BY sequence ASC')
    .all(route.id);
  const buses = db.prepare('SELECT * FROM buses WHERE route_id = ?').all(route.id);

  res.json({ route: { ...route, stops, buses } });
});

// GET /api/routes/:id/bus  -> current live position + occupancy (polled fallback to WebSocket)
router.get('/:id/bus', authenticate, (req, res) => {
  const bus = db.prepare('SELECT * FROM buses WHERE route_id = ? LIMIT 1').get(req.params.id);
  if (!bus) return res.status(404).json({ errors: ['No active bus for this route.'] });
  res.json({ bus });
});

module.exports = router;
