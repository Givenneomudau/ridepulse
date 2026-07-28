const request = require('supertest');
const fs = require('fs');
const path = require('path');

// Use an isolated throwaway DB file for tests
process.env.DB_PATH = path.join(__dirname, 'test.sqlite');
const dbFile = process.env.DB_PATH;
if (fs.existsSync(dbFile)) fs.unlinkSync(dbFile);

const app = require('../server');

describe('Auth API', () => {
  const validUser = { name: 'Test User', email: 'test@example.com', password: 'ValidPass123' };

  afterAll(() => {
    if (fs.existsSync(dbFile)) fs.unlinkSync(dbFile);
    const wal = dbFile + '-wal';
    const shm = dbFile + '-shm';
    if (fs.existsSync(wal)) fs.unlinkSync(wal);
    if (fs.existsSync(shm)) fs.unlinkSync(shm);
  });

  test('rejects registration with a short password', async () => {
    const res = await request(app)
      .post('/api/auth/register')
      .send({ name: 'A', email: 'bad-email', password: '123' });
    expect(res.status).toBe(400);
    expect(res.body.errors.length).toBeGreaterThan(0);
  });

  test('registers a valid user and never returns the plaintext password', async () => {
    const res = await request(app).post('/api/auth/register').send(validUser);
    expect(res.status).toBe(201);
    expect(res.body.token).toBeDefined();
    expect(res.body.user.email).toBe(validUser.email);
    expect(res.body.user.password).toBeUndefined();
    expect(res.body.user.password_hash).toBeUndefined();
  });

  test('rejects duplicate registration with the same email', async () => {
    const res = await request(app).post('/api/auth/register').send(validUser);
    expect(res.status).toBe(409);
  });

  test('logs in with correct credentials', async () => {
    const res = await request(app)
      .post('/api/auth/login')
      .send({ email: validUser.email, password: validUser.password });
    expect(res.status).toBe(200);
    expect(res.body.token).toBeDefined();
  });

  test('rejects login with wrong password', async () => {
    const res = await request(app)
      .post('/api/auth/login')
      .send({ email: validUser.email, password: 'WrongPassword' });
    expect(res.status).toBe(401);
  });

  test('protected route rejects requests without a token', async () => {
    const res = await request(app).get('/api/auth/me');
    expect(res.status).toBe(401);
  });

  test('protected route accepts a valid token', async () => {
    const login = await request(app)
      .post('/api/auth/login')
      .send({ email: validUser.email, password: validUser.password });
    const res = await request(app)
      .get('/api/auth/me')
      .set('Authorization', `Bearer ${login.body.token}`);
    expect(res.status).toBe(200);
    expect(res.body.user.email).toBe(validUser.email);
  });
});
