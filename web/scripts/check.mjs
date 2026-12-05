// Build-time validation: templates compile, every module imports, the Owner
// password compatibility verifies with ephemeral fixtures, the stylesheet exists and key rules hold.
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import Handlebars from 'handlebars';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const errors = [];

Handlebars.registerHelper('eq', () => true);
Handlebars.registerHelper('neq', () => true);
Handlebars.registerHelper('gt', () => true);
Handlebars.registerHelper('lt', () => true);
Handlebars.registerHelper('and', () => true);
Handlebars.registerHelper('or', () => true);
Handlebars.registerHelper('json', () => '');
Handlebars.registerHelper('alertClass', () => 'alert-info');

const { templates } = await import('../src/templates.generated.mjs');
Handlebars.registerPartial('header', templates.header);
Handlebars.registerPartial('msgStatus', templates.msgStatus);
Handlebars.registerPartial('release_channel', templates.release_channel);
for (const [name, source] of Object.entries(templates)) {
  try {
    // Handlebars.compile is lazy, so parse explicitly to catch syntax errors.
    if (source !== fs.readFileSync(path.join(root, 'views', `${name}.hbs`), 'utf8')) errors.push(`template ${name}: bundle is stale (run npm run build)`);
    Handlebars.parse(source);
    Handlebars.compile(source);
    process.stdout.write(`  ok  template ${name}\n`);
  } catch (e) {
    errors.push(`template ${name}: ${e.message}`);
  }
}

for (const mod of ['../src/config.mjs', '../src/memory-db.mjs', '../src/db.mjs',
  '../src/auth.mjs', '../src/render.mjs', '../src/http.mjs',
  '../src/licensing.mjs', '../src/key-service.mjs',
  '../src/channels.mjs', '../src/owners.mjs', '../src/referrals.mjs', '../src/library-package.mjs', '../src/library-release.mjs', '../src/library-storage.mjs', '../src/library-storage-core.mjs', '../src/library-storage-worker.mjs', '../src/library-link.mjs',
  '../src/app.mjs', '../api/index.js']) {
  try { await import(mod); process.stdout.write(`  ok  module ${mod}\n`); }
  catch (e) { errors.push(`module ${mod}: ${e.stack || e.message}`); }
}

try {
  const { verifyPassword, hashPassword } = await import('../src/auth.mjs');
  const { randomBytes } = await import('node:crypto');
  const sample = randomBytes(24).toString('base64url');
  const fresh = hashPassword(sample);
  const legacy = fresh.replace(/^\$2a\$/, '$2y$');
  if (!verifyPassword(sample, legacy)) errors.push('PHP-compatible bcrypt check failed');
  if (!verifyPassword(sample, fresh) || verifyPassword('wrong', fresh)) errors.push('password hashing round-trip failed');
  if (verifyPassword(sample, '!setup-required!')) errors.push('unprovisioned account must remain locked');
  process.stdout.write('  ok  password compatibility (ephemeral fixture)\n');
} catch (e) { errors.push(`password check: ${e.message}`); }

// ---- static assets ----------------------------------------------------------
for (const asset of ['public/assets/css/ui.css', 'public/assets/js/app-ui.js', 'public/favicon.svg',
  'public/assets/fonts/inter-latin-wght-normal.woff2', 'public/assets/fonts/INTER-LICENSE.txt',
  'public/assets/fonts/jetbrains-mono-latin-400-normal.woff2', 'public/assets/fonts/jetbrains-mono-latin-500-normal.woff2',
  'public/assets/fonts/JETBRAINS-MONO-LICENSE.txt']) {
  if (!fs.existsSync(path.join(root, asset))) errors.push(`missing static asset: ${asset}`);
}
const src = (rel) => fs.readFileSync(path.join(root, rel), 'utf8');
const uiCss = src('public/assets/css/ui.css');
if (/gradient\(/.test(uiCss)) errors.push('ui.css contains a gradient');
// 2.3.4: flat look - no shadows. The Quiet Dark PRD (§5) allows one standard
// press feedback: scale 0.98 plus a surface step. Any other scale stays banned.
if (/box-shadow:\s*(?!none)[^;]*\d/.test(uiCss)) errors.push('ui.css contains a box-shadow');
const badScale = uiCss.match(/:active[^{]*\{[^}]*scale\(([^)]*)\)/);
if (badScale && !/^0?\.98$/.test(badScale[1].trim())) errors.push('ui.css contains a press-scale other than the PRD 0.98');
if (!/--bg:\s*#000000/.test(uiCss) || !/--blue:\s*#0a84ff/i.test(uiCss) || !/data-theme="light"/.test(uiCss)) errors.push('ui.css must keep the Quiet Dark palette and light theme');

// ---- views: no CDN, no logo, no PHP, no legacy frameworks -------------------
const viewsDir = path.join(root, 'views');
for (const file of fs.readdirSync(viewsDir).filter((f) => f.endsWith('.hbs'))) {
  const source = fs.readFileSync(path.join(viewsDir, file), 'utf8');
  if (/<\?|&lt;\?/.test(source)) errors.push(`${file}: untranslated PHP`);
  if (/https?:\/\/(cdn|code\.jquery|cdnjs|unpkg)/.test(source)) errors.push(`${file}: loads a CDN asset`);
  if (/ic_anoy|logo\.(png|svg)|brand-mark/.test(source)) errors.push(`${file}: uses a logo`);
  if (/\$\(|jQuery|DataTable|Swal\./.test(source)) errors.push(`${file}: legacy jQuery/DataTables/SweetAlert code`);
  if (/tailwind|bg-white|text-gray-|rounded-xl/.test(source)) errors.push(`${file}: leftover Tailwind classes`);
}
const appSource = src('src/app.mjs');
if (/<i class|<strong>|&middot;/.test(appSource)) errors.push('server messages still contain HTML markup');

// ---- billing / security / key format guards ---------------------------------
const keyService = src('src/key-service.mjs');
if (!/create_keys_atomic/.test(keyService) || !/p_total_price/.test(keyService)) errors.push('key-service.mjs must use the atomic SQL transaction');
if (!/FAIL CLOSED/.test(keyService)) errors.push('key-service.mjs must fail closed when the transaction is unavailable');
if (!/delete_keys_refund/.test(keyService) || !/price_paid/.test(keyService)) errors.push('key-service.mjs must refund never-used keys');
if (!/handleFailure/.test(appSource) || !/sameOriginMutation/.test(appSource) || !/cross_site_blocked/.test(appSource)) {
  errors.push('app.mjs must keep the friendly error handler and the same-origin guard');
}
if (!/let p = '\/';/.test(appSource)) errors.push('handle() must declare the path outside try so the error handler can use it');
if (!/if \(!user\.isOwner\) query = query\.eq\('registrator', user\.username\);/.test(appSource)) {
  errors.push('non-owner key lists and downloads must be scoped to their own keys');
}
if (!/pv:/.test(src('src/auth.mjs')) || !/session\.pv/.test(src('src/auth.mjs'))) errors.push('sessions must be bound to the password hash');
const generateView = src('views/keys_generate.hbs');
if (!/name="count"/.test(generateView) || !/name="request_id"/.test(generateView) || !/name="custom"/.test(generateView)) {
  errors.push('generate view must post count, custom and an idempotency id');
}
if (!/floating_form/.test(src('views/server.hbs'))) errors.push('server view must post the hidden floating_form marker');
{
  // One publish card: a file OR an https link, one Publish button.
  const libView = src('views/lib.hbs');
  if (!/name="external_url"/.test(libView) || !/id="lib-file"/.test(libView)) errors.push('library view must offer a file and an external link in one form');
  if ((libView.match(/<form\b/g) || []).length !== 1 || /link-form/.test(libView)) errors.push('library view must have exactly one publish form');
  const appView = src('views/app_update.hbs');
  for (const field of ['version_name', 'version_code', 'apk_url', 'changelog', 'type']) {
    if (!new RegExp(`name="${field}"`).test(appView)) errors.push(`app update view must post ${field}`);
  }
}

try {
  const ks = await import('../src/key-service.mjs');
  const samples = [];
  for (const h of [1, 2, 5, 12, 24, 72, 168, 336, 720, 1440]) samples.push(ks.keyPrefix('Anoy', h) + ks.randomKeyPart());
  const bad = samples.filter((k) => !/^ANOY-(1H|2H|5H|12H|1D|3D|7D|14D|30D|60D)-[A-Z0-9]{5}$/.test(k));
  if (bad.length) errors.push(`key format wrong: ${bad.join(', ')}`);
  if (ks.parseCustomSuffix('anoy-7d-vip1', 'ANOY-7D-').suffix !== 'VIP1') errors.push('custom key prefix stripping failed');
  if (!ks.parseCustomSuffix('ab', 'ANOY-7D-').error) errors.push('too-short custom key accepted');
  if (!errors.length) process.stdout.write(`  ok  key format (${samples[4]})\n`);
} catch (e) { errors.push(`key format check: ${e.message}`); }

if (!errors.length) process.stdout.write('  ok  billing, security and UI guards\n');

if (errors.length) {
  console.error('\n[check] FAILED:');
  for (const e of errors) console.error('  - ' + e);
  process.exit(1);
}
console.log('\n[check] all checks passed');
