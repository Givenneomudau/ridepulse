const Database = require('better-sqlite3');
const path = require('path');
require('dotenv').config();

const dbPath = process.env.DB_PATH || path.join(__dirname, '..', 'ridepulse.sqlite');
const db = new Database(dbPath);

db.pragma('journal_mode = WAL');
db.pragma('foreign_keys = ON');

// ---------- Schema ----------
db.exec(`
CREATE TABLE IF NOT EXISTS users (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  email TEXT UNIQUE NOT NULL,
  password_hash TEXT NOT NULL,
  created_at TEXT DEFAULT (datetime('now'))
);

CREATE TABLE IF NOT EXISTS user_settings (
  user_id TEXT PRIMARY KEY,
  notifications_arrival INTEGER DEFAULT 1,
  notifications_delay INTEGER DEFAULT 1,
  notifications_promo INTEGER DEFAULT 0,
  dark_mode INTEGER DEFAULT 0,
  large_text INTEGER DEFAULT 0,
  high_contrast INTEGER DEFAULT 0,
  voice_guidance INTEGER DEFAULT 0,
  language TEXT DEFAULT 'en',
  FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS routes (
  id TEXT PRIMARY KEY,
  name TEXT NOT NULL,
  short_name TEXT,
  accessible INTEGER DEFAULT 0,
  price REAL DEFAULT 0,
  eco_friendly INTEGER DEFAULT 0
);

CREATE TABLE IF NOT EXISTS stops (
  id TEXT PRIMARY KEY,
  route_id TEXT NOT NULL,
  name TEXT NOT NULL,
  lat REAL NOT NULL,
  lng REAL NOT NULL,
  sequence INTEGER NOT NULL,
  FOREIGN KEY(route_id) REFERENCES routes(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS buses (
  id TEXT PRIMARY KEY,
  route_id TEXT NOT NULL,
  plate TEXT,
  driver_name TEXT,
  driver_photo_url TEXT,
  lat REAL,
  lng REAL,
  progress REAL DEFAULT 0,
  occupancy TEXT DEFAULT 'green',
  seats_total INTEGER DEFAULT 40,
  seats_taken INTEGER DEFAULT 0,
  FOREIGN KEY(route_id) REFERENCES routes(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS bookings (
  id TEXT PRIMARY KEY,
  user_id TEXT NOT NULL,
  route_id TEXT NOT NULL,
  bus_id TEXT,
  seat_number TEXT,
  ticket_type TEXT DEFAULT 'single',
  status TEXT DEFAULT 'upcoming',
  qr_code TEXT,
  price REAL DEFAULT 0,
  recurring INTEGER DEFAULT 0,
  created_at TEXT DEFAULT (datetime('now')),
  FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE CASCADE,
  FOREIGN KEY(route_id) REFERENCES routes(id) ON DELETE CASCADE
);
`);

module.exports = db;
