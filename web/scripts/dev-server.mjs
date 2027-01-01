// Local development server: uses the exact same handler as the Vercel
// function, plus static file serving for /public.
import http from 'node:http';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import dotenv from 'dotenv';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
dotenv.config({ path: path.join(root, '.env.local') });
dotenv.config({ path: path.join(root, '.env') });

const forceMemory = process.argv.includes('--memory');
if (forceMemory || !process.env.SUPABASE_URL) {
  process.env.DB_DRIVER = 'memory';
  console.log('[dev] DB_DRIVER=memory (offline demo data)');
  if (!process.env.MEMORY_OWNER_PASSWORD) console.log('[dev] Offline login is locked; configure MEMORY_OWNER_PASSWORD privately to enable it.');
}

const { default: handler } = await import('../api/index.js');

const { db } = await import('../src/db.mjs');
const publicDir = path.join(root, 'public');
const mime = {
  '.css': 'text/css; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.html': 'text/html; charset=utf-8',
  '.ico': 'image/x-icon',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.txt': 'text/plain; charset=utf-8',
  '.woff': 'font/woff',
  '.woff2': 'font/woff2',
  '.zip': 'application/zip',
};

const server = http.createServer((req, res) => {
  if (process.env.DB_DRIVER === 'memory' && (req.url || '').startsWith('/_offline/storage/')) {
    db().storage.handle(req, res).catch(() => { res.statusCode = 500; res.end(); });
    return;
  }
  let urlPath;
  try {
    urlPath = decodeURIComponent((req.url || '/').split('?')[0]);
  } catch {
    res.statusCode = 400;
    res.setHeader('Content-Type', 'text/plain; charset=utf-8');
    res.end('Bad Request');
    return;
  }
  const candidate = path.resolve(publicDir, '.' + urlPath);
  if (candidate.startsWith(publicDir + path.sep)) {
    try {
      if (fs.statSync(candidate).isFile()) {
        res.setHeader('Content-Type', mime[path.extname(candidate).toLowerCase()] || 'application/octet-stream');
        res.setHeader('Cache-Control', 'no-cache');
        res.setHeader('X-Content-Type-Options', 'nosniff');
        fs.createReadStream(candidate).pipe(res);
        return;
      }
    } catch { /* fall through to app handler */ }
  }
  Promise.resolve(handler(req, res)).catch((err) => {
    console.error(err);
    if (!res.headersSent) { res.statusCode = 500; res.setHeader('Content-Type', 'text/plain'); }
    res.end('Internal Server Error');
  });
});

const port = Number(process.env.PORT || 3000);
server.listen(port, '0.0.0.0', () => {
  console.log(`[dev] http://0.0.0.0:${port}  (root: ${root})`);
});
