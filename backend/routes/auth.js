const express = require('express');
const bcrypt = require('bcryptjs');
const jwt = require('jsonwebtoken');
const { v4: uuid } = require('uuid');
const db = require('../db/db');
const { authenticate } = require('../middleware/auth');
require('dotenv').config();

const router = express.Router();

const EMAIL_RE = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

function validateRegisterInput({ name, email, password }) {
  const errors = [];
  if (!name || typeof name !== 'string' || name.trim().length < 2) {
    errors.push('Name must be at least 2 characters.');
  }
  if (!email || !EMAIL_RE.test(email)) {
    errors.push('A valid email address is required.');
  }
  if (!password || typeof password !== 'string' || password.length < 8) {
    errors.push('Password must be at least 8 characters.');
  }
  return errors;
}

function signToken(userId) {
  return jwt.sign({ sub: userId }, process.env.JWT_SECRET || 'dev_secret', {
    expiresIn: process.env.JWT_EXPIRES_IN || '7d',
  });
}

// POST /api/auth/register
router.post('/register', async (req, res) => {
  try {
    const { name, email, password } = req.body || {};
    const errors = validateRegisterInput({ name, email, password });
    if (errors.length) return res.status(400).json({ errors });

    const existing = db.prepare('SELECT id FROM users WHERE email = ?').get(email.toLowerCase().trim());
    if (existing) return res.status(409).json({ errors: ['An account with this email already exists.'] });

    // Passwords are salted + hashed with bcrypt (12 rounds) — plaintext is never stored.
    const passwordHash = await bcrypt.hash(password, 12);
    const id = uuid();

    db.prepare(
      'INSERT INTO users (id, name, email, password_hash) VALUES (?, ?, ?, ?)'
    ).run(id, name.trim(), email.toLowerCase().trim(), passwordHash);

    db.prepare('INSERT INTO user_settings (user_id) VALUES (?)').run(id);

    const token = signToken(id);
    res.status(201).json({
      token,
      user: { id, name: name.trim(), email: email.toLowerCase().trim() },
    });
  } catch (err) {
    console.error(err);
    res.status(500).json({ errors: ['Internal server error.'] });
  }
});

// POST /api/auth/login
router.post('/login', async (req, res) => {
  try {
    const { email, password } = req.body || {};
    if (!email || !password) {
      return res.status(400).json({ errors: ['Email and password are required.'] });
    }
    const user = db.prepare('SELECT * FROM users WHERE email = ?').get(email.toLowerCase().trim());
    if (!user) return res.status(401).json({ errors: ['Invalid email or password.'] });

    const match = await bcrypt.compare(password, user.password_hash);
    if (!match) return res.status(401).json({ errors: ['Invalid email or password.'] });

    const token = signToken(user.id);
    res.json({
      token,
      user: { id: user.id, name: user.name, email: user.email },
    });
  } catch (err) {
    console.error(err);
    res.status(500).json({ errors: ['Internal server error.'] });
  }
});

// GET /api/auth/me
router.get('/me', authenticate, (req, res) => {
  const user = db.prepare('SELECT id, name, email, created_at FROM users WHERE id = ?').get(req.userId);
  if (!user) return res.status(404).json({ errors: ['User not found.'] });
  res.json({ user });
});

module.exports = router;
