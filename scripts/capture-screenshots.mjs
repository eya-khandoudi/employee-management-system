/**
 * Captures README screenshots (requires backend :8080 and frontend :4200).
 * Run: node scripts/capture-screenshots.mjs
 */
import { chromium } from 'playwright';
import fs from 'fs';
import path from 'path';
import { fileURLToPath } from 'url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const OUT = path.join(__dirname, '..', 'docs', 'screenshots');
const BASE = 'http://localhost:4200';
const API = 'http://localhost:8080';

fs.mkdirSync(OUT, { recursive: true });

async function shot(page, name, url, waitMs = 800) {
  await page.goto(`${BASE}${url}`, { waitUntil: 'networkidle' });
  await page.waitForTimeout(waitMs);
  await page.screenshot({ path: path.join(OUT, `${name}.png`), fullPage: true });
  console.log(`  ✓ ${name}.png`);
}

async function login(page, email, password) {
  await page.goto(`${BASE}/login`, { waitUntil: 'networkidle' });
  await page.locator('input[type=email]').fill(email);
  await page.locator('input[type=password]').fill(password);
  await page.locator('button[type=submit]').click();
  await page.waitForURL((u) => !u.pathname.includes('/login'), { timeout: 15000 });
}

async function ensureEmployeeAccount() {
  const email = 'demo.employee@example.com';
  const password = 'demo1234';
  const res = await fetch(`${API}/api/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      email,
      password,
      firstName: 'Demo',
      lastName: 'Employee',
      phone: '0600000000',
      jobTitle: 'Developer',
    }),
  });
  if (res.ok || res.status === 400) {
    return { email, password };
  }
  const text = await res.text();
  throw new Error(`Register failed: ${res.status} ${text}`);
}

const browser = await chromium.launch();
const page = await browser.newPage({ viewport: { width: 1280, height: 800 } });

try {
  console.log('Public pages…');
  await shot(page, 'login', '/login');
  await shot(page, 'register', '/register');

  console.log('Admin pages…');
  await login(page, 'admin@admin.com', 'admin123');
  await shot(page, 'dashboard', '/dashboard', 1200);
  await shot(page, 'employees', '/employees', 1200);
  await shot(page, 'departments', '/departments', 1200);
  await shot(page, 'admin-leaves', '/admin/leaves', 1200);

  console.log('Employee pages…');
  const emp = await ensureEmployeeAccount();
  await page.goto(`${BASE}/login`);
  await login(page, emp.email, emp.password);
  await shot(page, 'profile', '/profile', 1200);
  await shot(page, 'my-leaves', '/my-leaves', 1200);

  console.log(`\nDone → ${OUT}`);
} finally {
  await browser.close();
}
