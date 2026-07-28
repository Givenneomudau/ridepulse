const { v4: uuid } = require('uuid');
const db = require('./db');

function seed() {
  const routeCount = db.prepare('SELECT COUNT(*) AS c FROM routes').get().c;
  if (routeCount > 0) {
    console.log('Database already seeded, skipping.');
    return;
  }

  const routes = [
    { name: 'Campus Shuttle A', short_name: 'CS-A', accessible: 1, price: 15, eco_friendly: 1 },
    { name: 'City Express 12', short_name: 'CE-12', accessible: 1, price: 22, eco_friendly: 0 },
    { name: 'Museum Line 7', short_name: 'ML-7', accessible: 0, price: 18, eco_friendly: 1 },
  ];

  const insertRoute = db.prepare(
    'INSERT INTO routes (id, name, short_name, accessible, price, eco_friendly) VALUES (?, ?, ?, ?, ?, ?)'
  );
  const insertStop = db.prepare(
    'INSERT INTO stops (id, route_id, name, lat, lng, sequence) VALUES (?, ?, ?, ?, ?, ?)'
  );
  const insertBus = db.prepare(
    `INSERT INTO buses (id, route_id, plate, driver_name, driver_photo_url, lat, lng, progress, occupancy, seats_total, seats_taken)
     VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)`
  );

  const stopSets = [
    [
      ['Main Gate', -26.1876, 28.2406],
      ['Library', -26.1901, 28.2432],
      ['Science Block', -26.1925, 28.2460],
      ['Sports Complex', -26.1949, 28.2488],
    ],
    [
      ['Central Station', -26.2041, 28.0473],
      ['Market Square', -26.2010, 28.0512],
      ['City Hall', -26.1978, 28.0555],
      ['North Terminal', -26.1940, 28.0601],
    ],
    [
      ['Riverside Stop', -26.1560, 28.2914],
      ['Art Gallery', -26.1532, 28.2951],
      ['History Museum', -26.1500, 28.2990],
      ['Science Museum', -26.1470, 28.3025],
    ],
  ];

  routes.forEach((r, i) => {
    const routeId = uuid();
    insertRoute.run(routeId, r.name, r.short_name, r.accessible, r.price, r.eco_friendly);

    stopSets[i].forEach((s, seq) => {
      insertStop.run(uuid(), routeId, s[0], s[1], s[2], seq);
    });

    const firstStop = stopSets[i][0];
    insertBus.run(
      uuid(),
      routeId,
      `GP ${100 + i}-${200 + i} MP`,
      ['Thabo M.', 'Sarah K.', 'John D.'][i],
      `https://i.pravatar.cc/150?u=driver${i}`,
      firstStop[1],
      firstStop[2],
      0,
      ['green', 'yellow', 'red'][i % 3],
      40,
      10 + i * 8
    );
  });

  console.log('Seed data inserted.');
}

seed();
