const express = require('express');
const db = require('../db/db');
const { authenticate } = require('../middleware/auth');

const router = express.Router();

router.use(authenticate);

// GET /api/profile/settings
router.get('/settings', (req, res) => {
  const settings = db.prepare('SELECT * FROM user_settings WHERE user_id = ?').get(req.userId);
  if (!settings) return res.status(404).json({ errors: ['Settings not found.'] });
  res.json({ settings });
});

// PUT /api/profile/settings
router.put('/settings', (req, res) => {
  const allowed = [
    'notifications_arrival',
    'notifications_delay',
    'notifications_promo',
    'dark_mode',
    'large_text',
    'high_contrast',
    'voice_guidance',
    'language',
  ];
  const updates = req.body || {};
  const fields = Object.keys(updates).filter((k) => allowed.includes(k));
  if (!fields.length) return res.status(400).json({ errors: ['No valid settings fields provided.'] });

  const setClause = fields.map((f) => `${f} = @${f}`).join(', ');
  db.prepare(`UPDATE user_settings SET ${setClause} WHERE user_id = @user_id`).run({
    ...updates,
    user_id: req.userId,
  });

  const settings = db.prepare('SELECT * FROM user_settings WHERE user_id = ?').get(req.userId);
  res.json({ settings });
});

module.exports = router;
