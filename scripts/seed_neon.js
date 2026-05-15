const fs = require('fs');
const path = require('path');
const { Client } = require('pg');

function parseEnv(filePath) {
  const out = {};
  const text = fs.readFileSync(filePath, 'utf8');
  for (const raw of text.split(/\r?\n/)) {
    const line = raw.trim();
    if (!line || line.startsWith('#')) continue;
    const idx = line.indexOf('=');
    if (idx <= 0) continue;
    const key = line.slice(0, idx).trim();
    let val = line.slice(idx + 1).trim();
    if ((val.startsWith('"') && val.endsWith('"')) || (val.startsWith("'") && val.endsWith("'"))) {
      val = val.slice(1, -1);
    }
    out[key] = val;
  }
  return out;
}

(async () => {
  const root = process.cwd();
  const envPath = path.join(root, '.env');
  const sqlPath = path.join(root, 'scripts', 'seed_test_data.sql');

  if (!fs.existsSync(envPath)) throw new Error('.env not found in project root');
  if (!fs.existsSync(sqlPath)) throw new Error('scripts/seed_test_data.sql not found');

  const env = parseEnv(envPath);
  const connectionString = env.DATABASE_URL || (env.SPRING_DATASOURCE_URL || '').replace(/^jdbc:/, '');
  if (!connectionString) throw new Error('No DATABASE_URL (or SPRING_DATASOURCE_URL) in .env');

  const sql = fs.readFileSync(sqlPath, 'utf8').replace(/^\uFEFF/, '');
  const client = new Client({ connectionString, ssl: { rejectUnauthorized: false } });

  try {
    console.log('Connecting to Neon...');
    await client.connect();
    console.log('Running seed SQL...');
    const res = await client.query(sql);
    console.log('Seed completed. Last result rows:', res.rows);
  } finally {
    await client.end();
  }
})().catch((err) => {
  console.error('Seed failed:', err.message);
  process.exit(1);
});

