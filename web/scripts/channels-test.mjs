import { ownerPassword } from './offline-fixtures.mjs';
// HTTP integration + archive adversarial tests. Offline only: no live owner,
// referral, licence, storage object or release is touched.
import assert from 'node:assert/strict';
import http from 'node:http';
import { once } from 'node:events';
import { PassThrough } from 'node:stream';
import { Script } from 'node:vm';
import { test, before, after } from 'node:test';
import crypto from 'node:crypto';
import { zipSync, unzipSync } from 'fflate';
import { normalizeLibrary, MAX_LIBRARY_BYTES, LIBRARY_STORAGE_BYTES, LIBRARY_BUCKET } from '../src/library-package.mjs';

process.env.DB_DRIVER = 'memory';
process.env.APK_VERIFY_STUB = '1';
process.env.NODE_ENV = 'test';
process.env.AUTH_SECRET = crypto.randomBytes(32).toString('hex');
const { handle } = await import('../src/app.mjs');
const { db } = await import('../src/db.mjs');
const { hashPassword } = await import('../src/auth.mjs');
const { registerFromReferral } = await import('../src/referrals.mjs');
const { publicChannel, assertWriteChannel } = await import('../src/channels.mjs');
const { cleanLibraryStorage, libraryStoragePlan } = await import('../src/library-storage.mjs');
const { verifyLibraryLink } = await import('../src/library-link.mjs');
const { pickLatestBuild } = await import('../src/app-release.mjs');
const { parseBody, MAX_BODY_BYTES } = await import('../src/http.mjs');
let base;
let server;
const users = () => db()._store.users;
const active = (table, channel) => db()._store[table].find(r => r.channel === channel && r.is_current);
const elf = (size = 128, fill = 0) => {
  const out = Buffer.alloc(size, fill);
  out.set([0x7f, 0x45, 0x4c, 0x46, 2, 1]); out[18] = 183; out[19] = 0;
  return out;
};
const sha = (bytes) => crypto.createHash('sha256').update(bytes).digest('hex');
function client() {
  const jar = new Map();
  return {
    async request(route, { method = 'GET', body, redirect = 'manual', raw = false, headers: extraHeaders = {} } = {}) {
      const headers = { Cookie: [...jar].map(([k, v]) => `${k}=${v}`).join('; '), 'sec-fetch-site': 'same-origin', ...extraHeaders };
      if (body instanceof URLSearchParams) headers['Content-Type'] = 'application/x-www-form-urlencoded';
      else if (body !== undefined && !raw) { headers['Content-Type'] = 'application/json'; body = JSON.stringify(body); }
      const response = await fetch(new URL(route, base), { method, headers, body, redirect });
      for (const cookie of response.headers.getSetCookie()) {
        const [pair] = cookie.split(';'); const pos = pair.indexOf('=');
        const k = pair.slice(0, pos), v = pair.slice(pos + 1);
        if (v) jar.set(k, v); else jar.delete(k);
      }
      const type = response.headers.get('content-type') || '';
      const data = type.includes('application/json') ? await response.json()
        : type.includes('application/zip') ? Buffer.from(await response.arrayBuffer()) : await response.text();
      return { status: response.status, data, headers: response.headers, location: response.headers.get('location') };
    },
    async post(route, body) { return this.request(route, { method: 'POST', body }); },
    async login(username, password) {
      const r = await this.post('/login', new URLSearchParams({ username, password }));
      assert.equal(r.location, '/dashboard', 'test user can sign in');
    },
  };
}
const anoy = client(), admin = client(), anon = client();

before(async () => {
  server = http.createServer((req, res) => {
    const fn = (req.url || '').startsWith('/_offline/storage/') ? db().storage.handle.bind(db().storage) : handle;
    Promise.resolve(fn(req, res)).catch(e => { console.error(e); res.statusCode = 500; res.end('unhandled'); });
  });
  server.keepAliveTimeout = 60_000;
  server.headersTimeout = 65_000;
  server.listen(0, '0.0.0.0');
  await once(server, 'listening');
  base = `http://127.0.0.1:${server.address().port}`;
  await anoy.login('Anoy', ownerPassword);
  await db().from('users').insert({ username: 'TestAdmin', fullname: 'Test Admin', level: 2, saldo: 0, status: 1, password: hashPassword('OfflineTest97') });
  await admin.login('TestAdmin', 'OfflineTest97');
});
after(async () => { server?.closeAllConnections(); if (server?.listening) await new Promise(resolve => server.close(resolve)); });

test('request bodies settle with useful errors for malformed JSON and oversized streams', async () => {
  const malformed = new PassThrough();
  malformed.headers = { 'content-type': 'application/json' };
  const malformedResult = parseBody(malformed);
  malformed.end('{"unterminated":');
  await assert.rejects(malformedResult, error => error.statusCode === 400 && /Invalid JSON/.test(error.message));

  const oversized = new PassThrough();
  oversized.headers = { 'content-type': 'text/plain' };
  const oversizedResult = parseBody(oversized);
  // Deliberately do not end the stream: the parser must reject at the byte
  // limit rather than waiting for an end event that may never arrive.
  oversized.write('x'.repeat(MAX_BODY_BYTES + 1));
  await assert.rejects(oversizedResult, error => error.statusCode === 413 && /too large/.test(error.message));
  oversized.end();

  const valid = new PassThrough();
  valid.headers = { 'content-type': 'application/json' };
  const validResult = parseBody(valid);
  valid.end('{"ok":true}');
  assert.deepEqual(await validResult, { ok: true });

  assert.deepEqual(await parseBody({ body: null, headers: {} }), {});
  await assert.rejects(parseBody({ body: null, headers: { 'content-length': String(MAX_BODY_BYTES + 1) } }),
    error => error.statusCode === 413);
  await assert.rejects(parseBody({ body: [], headers: { 'content-type': 'application/json' } }),
    error => error.statusCode === 400);
  await assert.rejects(parseBody({ body: new Date(0), headers: {} }),
    error => error.statusCode === 400);
  await assert.rejects(parseBody({ body: Buffer.alloc(MAX_BODY_BYTES + 1), headers: {} }),
    error => error.statusCode === 413);
  const upperCaseType = new PassThrough();
  upperCaseType.headers = { 'content-type': 'Application/JSON' };
  const upperCaseResult = parseBody(upperCaseType);
  upperCaseType.end('{"ok":true}');
  assert.deepEqual(await upperCaseResult, { ok: true });
});

test('public channels default safely for old loaders and reject unknown/prototype/duplicate values', async () => {
  assert.equal(publicChannel(new URLSearchParams()), 'anoy');
  for (const bad of ['third', 'kenny', '__proto__', 'toString', 'constructor', 'ANOY']) {
    for (const route of ['/api/lib/version', '/api/lib/manifest', '/api/lib/download', '/lib.so', '/version.txt', '/api/app/update']) {
      assert.equal((await anon.request(`${route}?channel=${bad}`)).status, 400, `${route} rejects ${bad}`);
    }
  }
  assert.equal((await anon.request('/api/lib/version?channel=anoy&channel=kenny')).status, 400);
  assert.equal((await anon.request('/api/lib/version')).data.trim(), '1.0');
  assert.equal((await anon.request('/api/lib/version?channel=kenny')).status, 400, 'discontinued channel is refused like any unknown channel');
  assert.equal((await anon.request('/api/lib/manifest?channel=kenny')).status, 400);
});

test('panel offers only Admin/Reseller; no second Owner can ever be provisioned', async () => {
  const html = (await anoy.request('/admin/create-referral')).data;
  const select = html.match(/<select[^>]+name="accLevel"[^>]*>(.*?)<\/select>/s)?.[1];
  assert.ok(select && !/value="1"/.test(select));
  assert.doesNotMatch(html, /Anoy can invite|Choose Owner|Owner referrals expire|syncOwnerFields/);
  for (const actor of [anoy, admin]) await actor.post('/admin/create-referral', { accLevel: 1 });
  assert.equal(db()._store.referral_code.filter(c => Number(c.level) === 1).length, 0, 'no panel actor can forge Owner creation');
  assert.equal(users().filter(u => u.level === 1).length, 1, 'exactly one Owner exists');
  // A forged level-1 referral is fail-closed at both the app and store layers.
  const forged = {
    id_reff: 424242, code: 'f'.repeat(32), referral: 'FORGED1', level: 1, owner_channel: 'kenny',
    set_saldo: 0, used_by: '', created_by: 'Anoy', acc_expiration: null,
    invite_expires_at: new Date(Date.now() + 86400000).toISOString(), revoked_at: null,
  };
  db()._store.referral_code.push(forged);
  assert.equal((await registerFromReferral(forged, {
    username: 'SecondOwner', fullname: 'Second Owner', email: 'second@example.com',
    password: hashPassword('OpaqueSignal93'), user_ip: '127.0.0.1',
  })).ok, false);
  await anon.post('/register', signup('SecondOwner', forged.referral));
  assert.ok(!users().some(u => u.username === 'SecondOwner'));
  assert.equal(users().filter(u => u.level === 1).length, 1, 'no second Owner can be registered');
  const ins = await db().from('users').insert({ username: 'BossTwo', fullname: 'Boss Two', level: 1, owner_channel: 'kenny', saldo: 0, status: 1, password: 'x' });
  assert.ok(ins.error, 'store refuses a kenny owner row');
  const ins2 = await db().from('users').insert({ username: 'BossThree', fullname: 'Boss Three', level: 1, owner_channel: 'anoy', saldo: 0, status: 1, password: 'x' });
  assert.ok(ins2.error, 'store refuses a second anoy owner row (slot occupied)');
  db()._store.referral_code.splice(db()._store.referral_code.indexOf(forged), 1);
});

function signup(username, referral) {
  return new URLSearchParams({ username, referral, email: `${username}@example.com`, fullname: 'Fixture User', password: 'OpaqueSignal93', password2: 'OpaqueSignal93' });
}


test('the sole Owner cannot be taken over, deleted or used to promote another user', async () => {
  const main = users().find(u => u.owner_channel === 'anoy');
  const snapshot = { username: main.username, level: main.level, owner_channel: main.owner_channel, status: main.status };
  for (const actor of [anoy, admin]) {
    await actor.post(`/admin/user/${main.id_users}`, { user_id: main.id_users, username: 'Takeover', password: 'ChangedPass93', level: 3, status: 2 });
    await actor.request(`/admin/user/delete/${main.id_users}`);
  }
  assert.deepEqual({ username: main.username, level: main.level, owner_channel: main.owner_channel, status: main.status }, snapshot,
    'owner identity survives edit/delete attacks from every actor');
  const target = users().find(u => u.level === 2);
  await anoy.post(`/admin/user/${target.id_users}`, { user_id: target.id_users, username: target.username, fullname: 'Test Admin', level: 1, saldo: 0, status: 1, uplink: 'Anoy' });
  assert.equal(target.level, 2);
  assert.equal((await admin.request('/app-update')).location, '/dashboard');
  assert.equal((await admin.request('/app-update/latest-build')).status, 403);
  assert.equal((await anon.post('/lib', { action: 'prepare_upload', file_size: 128 })).location, '/login');
});

test('both .so and ZIP normalize any main filename to libbgmi.so, preserving valid sibling dependencies', () => {
  const raw = elf();
  assert.deepEqual(Buffer.from(unzipSync(normalizeLibrary(raw))['libbgmi.so']), raw);
  const zipped = zipSync({ 'folder/custom name.so': raw, 'readme.txt': Buffer.from('not a library') });
  assert.deepEqual(Object.keys(unzipSync(normalizeLibrary(zipped))), ['libbgmi.so']);
  const siblings = unzipSync(normalizeLibrary(zipSync({ 'dir/libbgmi.so': raw, 'dir/libdep.so': elf(129), 'elsewhere/ignore.so': elf(130) })));
  assert.deepEqual(Object.keys(siblings).sort(), ['libbgmi.so', 'libdep.so']);
  assert.deepEqual(normalizeLibrary(raw), normalizeLibrary(raw), 'normalization is deterministic');
  assert.throws(() => normalizeLibrary(elf(MAX_LIBRARY_BYTES + 1)), /20 MB/);
  assert.throws(() => normalizeLibrary(Buffer.from('this is not a library')), /arm64/);
  const wrongAbi = elf(); wrongAbi[18] = 62;
  assert.throws(() => normalizeLibrary(wrongAbi), /arm64/);
  assert.throws(() => normalizeLibrary(zipSync({ 'one.so': raw, 'two.so': raw })), /identifiable/);
  assert.throws(() => normalizeLibrary(zipSync({ '../escape.so': raw })), /unsafe/);
  assert.throws(() => normalizeLibrary(zipSync({ 'C:/escape.so': raw })), /unsafe/);
  assert.throws(() => normalizeLibrary(zipSync(Object.fromEntries(Array.from({ length: 129 }, (_, i) => [`${i}.txt`, new Uint8Array()])))), /128 entry/);
  assert.throws(() => normalizeLibrary(zipSync({ 'too-big.so': elf(MAX_LIBRARY_BYTES + 1) })), /expanded/);
  // A forged size must not bypass the ACTUAL inflation cap.
  const lie = Buffer.from(zipSync({ 'bomb.so': elf(MAX_LIBRARY_BYTES + 1) }));
  const cd = lie.indexOf(Buffer.from([0x50, 0x4b, 0x01, 0x02]));
  lie.writeUInt32LE(64, 22); lie.writeUInt32LE(64, cd + 24);
  assert.throws(() => normalizeLibrary(lie), /invalid|damaged/);
  const badCrc = Buffer.from(zipSync({ 'ok.so': raw }, { level: 0 })); badCrc[40] ^= 1;
  assert.throws(() => normalizeLibrary(badCrc), /invalid|damaged/);
});

test('two 7.57 MiB game libraries fit one bundle; the expanded limit is 20 MiB total, not per file', () => {
  const size = Math.floor(7.57 * 1024 * 1024);
  const bgmi = elf(size, 0x41), lite = elf(size, 0x42);
  const normalized = unzipSync(normalizeLibrary(zipSync({ 'libbgmi.so': bgmi, 'libbgmilite.so': lite })));
  assert.ok(bgmi.length + lite.length > 10 * 1024 * 1024);
  assert.deepEqual(Buffer.from(normalized['libbgmi.so']), bgmi);
  assert.deepEqual(Buffer.from(normalized['libbgmilite.so']), lite);
  const half = MAX_LIBRARY_BYTES / 2;
  assert.doesNotThrow(() => normalizeLibrary(zipSync({ 'libbgmi.so': elf(half), 'libbgmilite.so': elf(half) })));
  assert.throws(() => normalizeLibrary(zipSync({ 'libbgmi.so': elf(half), 'libbgmilite.so': elf(half + 1) })), /20 MB expanded/);
});

test('an incompressible 20 MiB input fits private Storage after normalized ZIP overhead', () => {
  const raw = crypto.randomBytes(MAX_LIBRARY_BYTES); raw.set(elf(64));
  const normalized = normalizeLibrary(raw);
  assert.ok(normalized.length > MAX_LIBRARY_BYTES, 'ZIP framing/deflate overhead must not break exact-limit uploads');
  assert.ok(normalized.length <= LIBRARY_STORAGE_BYTES);
  assert.deepEqual(Buffer.from(unzipSync(normalized)['libbgmi.so']), raw);
});

async function prepare(actor, bytes, name = 'any-name.so') {
  const r = await actor.post('/lib', { action: 'prepare_upload', file_name: name, file_size: bytes.length });
  assert.equal(r.status, 200);
  assert.ok(r.data.upload_url && r.data.upload_path);
  const upload = await anon.request(r.data.upload_url, { method: 'PUT', body: bytes, raw: true });
  assert.equal(upload.status, 200, 'direct signed upload accepts binary, not a base64 panel request');
  return r.data;
}
async function manifest(channel) { return (await anon.request(`/api/lib/manifest?channel=${channel}`)).data; }

test('20 MiB direct upload succeeds and a non-owner cannot adopt, overwrite or delete its pending file', async () => {
  const raw = elf(MAX_LIBRARY_BYTES);
  const ticket = await prepare(anoy, raw, 'my-own-library.so');
  assert.match(ticket.upload_path, /^anoy\/pending\//);
  assert.equal((await anon.request(ticket.upload_url)).status, 403, 'write ticket is not a read grant');
  assert.equal((await anon.request(ticket.upload_url, { method: 'PUT', body: raw, raw: true })).status, 409, 'signed source is not upsertable');
  assert.equal((await admin.post('/lib', { action: 'upload', upload_path: ticket.upload_path, version: '9.9' })).status, 302);
  assert.equal((await admin.post('/lib', { action: 'cancel_upload', upload_path: ticket.upload_path })).status, 302);
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(ticket.upload_path)).data, 'denied cross-owner request does not delete the source');
  const published = await anoy.post('/lib', { action: 'upload', upload_path: ticket.upload_path, version: '1.1', game_version: '4.7.0' });
  assert.equal(published.status, 200); assert.equal(published.data.file_name, 'libbgmi.so');
  const current = await manifest('anoy');
  assert.equal(current.version, '1.1'); assert.equal(current.channel, 'anoy');
  assert.equal(current.sha256, sha(normalizeLibrary(raw)));
  const redirect = await anon.request('/api/lib/download');
  assert.equal(redirect.status, 302); assert.equal(redirect.headers.get('cache-control'), 'no-store');
  const file = await anon.request(redirect.location);
  assert.equal(file.status, 200); assert.equal(sha(file.data), current.sha256);
  assert.deepEqual(Buffer.from(unzipSync(file.data)['libbgmi.so']), raw);
  assert.equal((await anon.request('/api/lib/manifest?channel=kenny')).status, 400, 'discontinued channel never falls back to Anoy library');
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(ticket.upload_path)).error, 'source is cleaned after publication');
  const cancel = await prepare(anoy, elf());
  assert.equal((await anoy.post('/lib', { action: 'cancel_upload', upload_path: cancel.upload_path })).status, 200);
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(cancel.upload_path)).error);
  assert.equal((await anoy.post('/lib', { action: 'cancel_upload', upload_path: active('client_release', 'anoy').storage_path })).status, 403, 'cancel cannot delete a live release');
  assert.equal((await anoy.post('/lib', { action: 'prepare_upload', file_size: MAX_LIBRARY_BYTES + 1 })).status, 400);
  assert.equal((await anoy.post('/lib', { action: 'upload', version: '2', content_base64: 'a'.repeat(4_194_305) })).status, 413, 'legacy base64 cannot bypass direct-upload limits');
});

test('a ZIP larger than the old upload cap publishes to Anoy; invalid uploads keep the live release intact', async () => {
  const raw = crypto.randomBytes(4 * 1024 * 1024); raw.set(elf(64));
  const archive = Buffer.from(zipSync({ 'wrapped/random-name.so': raw }));
  assert.ok(archive.length > 3 * 1024 * 1024);
  const ticket = await prepare(anoy, archive, 'something.zip');
  assert.equal((await anoy.post('/lib?channel=kenny', { action: 'upload', upload_path: ticket.upload_path, version: '7.1' })).status, 403);
  assert.equal((await admin.post('/lib', { action: 'upload', upload_path: ticket.upload_path, version: '7.1' })).status, 302);
  const published = await anoy.post('/lib', { action: 'upload', upload_path: ticket.upload_path, version: '7.1', notes: 'Anoy bundle', game_version: '4.7.0' });
  assert.equal(published.status, 200);
  assert.equal(published.data.channel, 'anoy');
  const health = await anon.request('/api/health');
  assert.equal(health.status, 200);
  assert.equal(health.data.checks.lib_channel.ok, true, 'health accepts the current Anoy release');
  assert.match(health.data.checks.lib_channel.detail, /anoy: 7\.1/);
  assert.doesNotMatch(health.data.checks.lib_channel.detail, /kenny/, 'health reports only the Anoy channel');
  assert.match(health.data.checks.schema.detail, /14\/14/);
  const current = await manifest('anoy');
  assert.equal(current.version, '7.1'); assert.equal(current.file_name, 'libbgmi.so');
  assert.equal((await anon.request('/api/lib/manifest?channel=kenny')).status, 400);
  const bad = await prepare(anoy, Buffer.alloc(64));
  const r = await anoy.post('/lib', { action: 'upload', upload_path: bad.upload_path, version: '100' });
  assert.equal(r.status, 400);
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(bad.upload_path)).error);
  assert.deepEqual(await manifest('anoy'), current, 'invalid upload keeps the live release intact');
});

test('non-owners and discontinued-channel selectors cannot write releases', async () => {
  const before = { ...active('client_release', 'anoy') };
  for (const actor of [admin]) {
    for (const action of ['prepare_upload', 'cancel_upload', 'upload', 'link', 'reset', 'game']) {
      for (const field of ['channel', 'owner_channel']) {
        assert.equal((await actor.post('/lib', { [field]: 'anoy', action, version: '99', file_size: 64, game_version: '99.9', external_url: 'https://example.com/a.so' })).status, 302, 'non-owner writes redirect away without effect');
      }
    }
    for (const action of ['publish', 'remove', 'withdraw']) {
      assert.equal((await actor.post('/app-update', { action, channel: 'anoy', version_code: 99 })).status, 302);
    }
  }
  for (const action of ['prepare_upload', 'cancel_upload', 'upload', 'link', 'reset', 'game']) {
    for (const field of ['channel', 'owner_channel']) {
      assert.equal((await anoy.post('/lib', { [field]: 'kenny', action, version: '99', file_size: 64, game_version: '99.9', external_url: 'https://example.com/a.so' })).status, 403);
    }
  }
  for (const action of ['publish', 'remove', 'withdraw']) {
    assert.equal((await anoy.post('/app-update', { action, channel: 'kenny', version_code: 99 })).status, 403);
  }
  assert.deepEqual(active('client_release', 'anoy'), before);
  const version = before.version;
  await anoy.post('/lib', { action: 'game', game_version: '4.8.0' });
  assert.equal((await manifest('anoy')).game_version, '4.8.0');
  assert.equal((await manifest('anoy')).version, version);
  assert.equal((await anoy.post('/lib', { action: 'reset' })).status, 200);
});

test('APK publications and latest-build assets use the Anoy identity; old clients stay on Anoy', async () => {
  const publish = async (actor, name, code) => actor.post('/app-update', { action: 'publish', version_name: name, version_code: code, apk_url: 'https://github.com/o/r/releases/download/v1/app.apk', changelog: `Update ${name}`, mandatory: true });
  assert.equal((await publish(anoy, '2.4.0', 18)).status, 200);
  const first = (await anon.request('/api/app/update?code=17')).data;
  assert.equal(first.channel, 'anoy'); assert.equal(first.version_code, 18); assert.equal(first.update_available, true);
  assert.equal((await anon.request('/api/app/update?channel=kenny&code=1')).status, 400, 'discontinued channel has no APK update surface');
  assert.match((await anoy.request('/app-update/latest-build')).data.apk_url, /\/Anoy-XLOX-loader\.apk$/);
  assert.equal((await anoy.request('/app-update/latest-build?channel=kenny')).status, 403);
  assert.equal((await admin.request('/app-update/latest-build')).status, 403);
  const releases = [{ tag_name: 'loaders-v2.4.0-18', assets: [
    { name: 'Anoy-XLOX-loader.apk', browser_download_url: 'https://github.com/o/r/Anoy.apk' },
    { name: 'KennyPvt-loader.apk', browser_download_url: 'https://github.com/o/r/Kenny.apk' },
  ] }];
  assert.match(pickLatestBuild(releases, 'anoy').apk_url, /Anoy/);
  assert.equal(pickLatestBuild([{ tag_name: 'anoy-v2.3.8-17', assets: releases[0].assets.slice(0, 1) }], 'kenny'), null);
});

test('keys, unlimited-owner billing and general settings remain shared', async () => {
  const r = await anoy.post('/keys/generate', new URLSearchParams({ game: 'PUBG', duration: '24', max_devices: '1', count: '1', request_id: 'anoy-shared-keys-test' }));
  assert.equal(r.status, 302);
  const key = db()._store.keys_code.find(k => k.registrator === 'Anoy');
  assert.ok(key); assert.equal(key.price_paid, 0);
  const keys = (await anoy.request('/keys/api')).data;
  assert.ok(JSON.stringify(keys).includes(key.user_key), 'owner sees generated keys');
  const connected = await anon.post('/connect', new URLSearchParams({ game: 'PUBG', user_key: key.user_key, serial: 'shared-device-123456' }));
  assert.equal(connected.data.status, true, 'shared /connect accepts the owner key');
  await anoy.post('/server', new URLSearchParams({ floating_form: '1', _ftext: 'Shared status remains shared', _ftextr: 'Safe' }));
  assert.match((await anoy.request('/server')).data, /Shared status remains shared/);
  assert.equal(users().filter(u => u.level === 1).length, 1);
});

test('library manifest carries game_version only; no per-game status surface', async () => {
  for (const channel of ['anoy']) {
    const m = await manifest(channel);
    assert.ok(!('games' in m), 'manifest has no per-game status payload');
    assert.ok(Object.hasOwn(m, 'game_version'), 'supported game version still rides the manifest');
  }
  // The Server page no longer renders per-game availability controls.
  const pageHtml = (await anoy.request('/server')).data;
  assert.doesNotMatch(pageHtml, /name="gamestatus_form"/);
  assert.doesNotMatch(pageHtml, /name="status_bgmi"/);
  assert.doesNotMatch(pageHtml, /Game availability/);
});

// Parsing real rendered inline JS catches browser syntax errors that plain
// Handlebars compilation cannot detect. No DOM/network execution is needed.
test('release-page browser scripts parse after rendering; file uploads never use base64', async () => {
  for (const route of ['/lib', '/app-update', '/admin/create-referral']) {
    const { data } = await anoy.request(route);
    for (const match of data.matchAll(/<script(?:\s[^>]*)?>([\s\S]*?)<\/script>/g)) new Script(match[1], { filename: route });
    if (route === '/lib') {
      assert.ok(data.includes('prepare_upload') && data.includes("xhr.open('PUT'"));
      assert.doesNotMatch(data, /readAsDataURL|FileReader/);
    }
  }
});

test('a failed normalized-object write cleans private output/source and never changes either live release', async () => {
  const before = await Promise.all(['anoy'].map(manifest));
  const ticket = await prepare(anoy, elf(512));
  const storage = db().storage;
  const from = storage.from;
  let output;
  storage.from = bucket => {
    const api = from.call(storage, bucket);
    return { ...api, async upload(path, bytes, options) {
      output = path;
      // Emulate Storage accepting a PUT, then losing its success response.
      await api.upload(path, bytes, options);
      return { data: null, error: { message: 'Simulated Storage transport failure' } };
    } };
  };
  try {
    const response = await anoy.post('/lib', { action: 'upload', version: 'fail', upload_path: ticket.upload_path });
    assert.equal(response.status, 500);
    assert.match(response.data.error, /previous release is still active/);
  } finally { storage.from = from; }
  const api = storage.from(LIBRARY_BUCKET);
  assert.ok((await api.download(ticket.upload_path)).error, 'failed source removed');
  assert.ok((await api.download(output)).error, 'never-published private output removed even after an ambiguous Storage PUT');
  assert.deepEqual(await Promise.all(['anoy'].map(manifest)), before);
});

test('simultaneous publications leave exactly one current release with no mixed content', async () => {
  const requests = await Promise.all([1, 2].map(async n => {
    const bytes = elf(128 + n, 11);
    const ticket = await prepare(anoy, bytes);
    return { ticket, bytes, version: `parallel-${n}` };
  }));
  const responses = await Promise.all(requests.map(({ ticket, version }) => anoy.post('/lib', {
    action: 'upload', upload_path: ticket.upload_path, version,
  })));
  assert.ok(responses.every(response => response.status === 200));
  assert.equal(db()._store.client_release.filter(row => row.channel === 'anoy' && row.is_current).length, 1);
  const current = await manifest('anoy');
  assert.ok(requests.some(item => sha(normalizeLibrary(item.bytes)) === current.sha256));
  const redirect = await anon.request('/api/lib/download?channel=anoy');
  const download = await anon.request(redirect.location);
  assert.equal(sha(download.data), current.sha256, 'a concurrent winner never points at a deleted object');
  const appPosts = await Promise.all([1, 2].map(() => anoy.post('/app-update', {
    action: 'publish', version_name: '2.4.1', version_code: 19, apk_url: 'https://example.com/update.apk', changelog: 'Concurrent publish',
  })));
  assert.equal(appPosts.filter(response => response.status === 200).length, 1, 'the same code wins exactly once');
  assert.equal(appPosts.filter(response => response.status === 409 || response.status === 400).length, 1, 'duplicate concurrent code loses cleanly');
  assert.equal(db()._store.app_release.filter(row => row.channel === 'anoy' && row.is_current).length, 1);
});

test('health probes only small identifiers and reports an unavailable table explicitly', async () => {
  const database = db(), from = database.from;
  const selected = [];
  database.from = table => {
    const query = from.call(database, table);
    const select = query.select;
    query.select = function (columns, ...rest) {
      selected.push([table, columns]);
      return select.call(this, columns, ...rest);
    };
    return query;
  };
  try {
    const healthy = await anon.request('/api/health');
    assert.equal(healthy.status, 200);
    assert.equal(new Set(selected.map(([table]) => table)).size, 14);
    assert.ok(!selected.some(([table]) => table === 'api_keys'), 'retired API keys are never queried');
    assert.ok(selected.every(([, columns]) => !columns.includes('*')), 'health never reads stored library/password/key contents');
    database.from = table => table === 'auth_attempt'
      ? { select: () => ({ limit: async () => ({ data: null, error: { message: 'Simulated unavailable table' } }) }) }
      : from.call(database, table);
    const unavailable = await anon.request('/api/health');
    assert.equal(unavailable.status, 500);
    assert.equal(unavailable.data.ok, false);
    assert.match(unavailable.data.checks.schema.detail, /13\/14.*auth_attempt/);
  } finally { database.from = from; }
});

async function newReferral(actor, level = 3) {
  const before = new Set(db()._store.referral_code.map(c => c.id_reff));
  const response = await actor.post('/admin/create-referral', new URLSearchParams({ accLevel: String(level), accExpire: '30', set_saldo: '0' }));
  assert.equal(response.location, '/admin/create-referral');
  const code = db()._store.referral_code.find(c => !before.has(c.id_reff));
  assert.ok(code, 'normal-role referral was created');
  return code;
}

test('Admin and Reseller referrals each create exactly one user, even with concurrent signup', async () => {
  for (const [role, prefix, actor] of [[2, 'AdminOnce', anoy], [3, 'ResellerOnce', admin]]) {
    const code = await newReferral(actor, role);
    const replies = await Promise.all([client().post('/register', signup(prefix + 'Alpha', code.referral.toLowerCase())), client().post('/register', signup(prefix + 'Bravo', code.referral))]);
    assert.equal(replies.filter(r => r.location === '/login').length, 1);
    assert.equal(replies.filter(r => r.location === '/register').length, 1);
    const created = users().filter(u => u.username.startsWith(prefix));
    assert.equal(created.length, 1);
    assert.equal(created[0].level, role);
    assert.equal(code.used_by, created[0].username);
    assert.equal(created[0].owner_channel, null);
    assert.equal((await client().post('/register', signup(prefix + 'Replay', code.referral))).location, '/register');
    assert.equal(users().filter(u => u.username.startsWith(prefix)).length, 1);
  }
  const before = db()._store.referral_code.length;
  await admin.post('/admin/create-referral', { accLevel: 2, accExpire: 30, set_saldo: 0 });
  assert.equal(db()._store.referral_code.length, before, 'Admin cannot issue an Admin referral');
  assert.equal(users().filter(u => u.level === 1).length, 1);
});

test('referral deletion is POST-only, same-origin, scoped and hides the unusable code', async () => {
  const code = await newReferral(anoy);
  const route = `/admin/referral/${code.id_reff}/delete`;
  assert.equal((await anoy.request(route)).status, 405);
  assert.ok(!code.revoked_at);
  await anoy.request(route, { method: 'POST', body: {}, headers: { 'sec-fetch-site': 'cross-site' } });
  assert.ok(!code.revoked_at, 'cross-site deletion was refused');
  await admin.post(route, {});
  assert.ok(!code.revoked_at, 'Admin cannot delete another creator\'s referral');
  await anoy.post(route, {});
  assert.ok(code.revoked_at);
  assert.ok(!(await anoy.request('/admin/create-referral')).data.includes(code.referral));
  assert.equal((await client().post('/register', signup('DeletedReferral', code.referral))).location, '/register');
  assert.ok(!users().some(u => u.username === 'DeletedReferral'));
  const firstRevocation = code.revoked_at;
  await anoy.post(route, {});
  assert.equal(code.revoked_at, firstRevocation, 'repeated deletion is harmless');
  const own = await newReferral(admin);
  await admin.post(`/admin/referral/${own.id_reff}/delete`, {});
  assert.ok(own.revoked_at, 'Admin can delete their own referral');
});

test('deleting used referrals preserves accounts and never restores a one-use code', async () => {
  const code = await newReferral(anoy);
  assert.equal((await client().post('/register', signup('KeepAccount', code.referral))).location, '/login');
  const account = users().find(u => u.username === 'KeepAccount');
  const id = account.id_users;
  await anoy.post(`/admin/referral/${code.id_reff}/delete`, {});
  assert.ok(users().some(u => u.id_users === id));
  const reseller = client();
  await reseller.login('KeepAccount', 'OpaqueSignal93');
  assert.equal((await reseller.post(`/admin/referral/${code.id_reff}/delete`, {})).location, '/dashboard');
  assert.equal((await client().post('/register', signup('KeepAccountReplay', code.referral))).location, '/register');
  assert.ok((await db().from('referral_code').update({ used_by: '' }).eq('id_reff', code.id_reff)).error);
  assert.ok((await db().from('referral_code').update({ revoked_at: null }).eq('id_reff', code.id_reff)).error);
  assert.ok((await db().from('referral_code').delete().eq('id_reff', code.id_reff)).error);
  assert.ok((await db().from('referral_code').insert({ ...code, id_reff: undefined })).error, 'duplicate consumed/deleted code cannot be reissued');
  await db().from('users').delete().eq('id_users', id);
  assert.equal((await client().post('/register', signup('AfterAccountGone', code.referral))).location, '/register');
});

test('racing deletion and signup cannot create a second account or revive a referral', async () => {
  const code = await newReferral(anoy);
  await Promise.all([client().post('/register', signup('DeleteRaceWinner', code.referral)), anoy.post(`/admin/referral/${code.id_reff}/delete`, {})]);
  assert.ok(code.revoked_at);
  assert.ok(users().filter(u => u.username === 'DeleteRaceWinner').length <= 1);
  assert.equal((await client().post('/register', signup('DeleteRaceReplay', code.referral))).location, '/register');
  assert.ok(!users().some(u => u.username === 'DeleteRaceReplay'));
});

test('a failed account insert does not consume an unused referral', async () => {
  const code = await newReferral(anoy);
  const details = { username: 'Anoy', fullname: 'Fixture User', email: 'fixture@example.com', password: hashPassword('OfflineOnly93'), user_ip: '127.0.0.1' };
  assert.equal((await registerFromReferral(code, details)).ok, false);
  assert.equal(code.used_by, '');
  assert.equal((await client().post('/register', signup('InsertRetry', code.referral))).location, '/login');
  assert.equal(code.used_by, 'InsertRetry');
});

test('the sole Owner account remains permanent', async () => {
  for (const row of users().filter(u => u.level === 1)) {
    assert.equal(row.expiration_date, null);
    assert.ok((await db().from('users').update({ expiration_date: new Date(Date.now() + 7 * 86400_000).toISOString() }).eq('id_users', row.id_users)).error);
  }
  assert.equal(users().filter(u => u.level === 1).length, 1);
});

test('Real Owner authority comes only from the fixed identity, not a display name, flag or level field in a form', () => {
  const main = users().find(user => user.owner_channel === 'anoy');
  assert.equal(assertWriteChannel(main, {}), 'anoy');
  assert.equal(assertWriteChannel(main, { channel: 'kenny' }), null, 'discontinued channel is not selectable');
  assert.equal(assertWriteChannel(main, { channel: 'anoy' }), 'anoy');
  for (const impostor of [{ ...main, level: 2 }, { ...main, owner_channel: null }, { ...main, status: 0 },
    { ...main, owner_channel: 'kenny' }, { ...main, level: 2, username: 'Anoy', fullname: 'Real Owner', isRealOwner: true }]) {
    assert.equal(assertWriteChannel(impostor, { channel: 'anoy' }), null);
  }
  for (const body of [{ channel: null }, { channel: '' }, { channel: [] }, { channel: {} },
    { channel: 'third' }, { channel: '__proto__' }, { channel: 'kenny', owner_channel: 'anoy' }]) {
    assert.equal(assertWriteChannel(main, body), null);
  }
  assert.equal(assertWriteChannel(main, { channel: 'kenny' }, new URLSearchParams('channel=anoy')), null);
  assert.equal(assertWriteChannel(main, {}, new URLSearchParams('channel=anoy&channel=anoy')), null);
});

test('release pages expose only the Anoy channel and refuse discontinued or duplicate selectors', async () => {
  for (const route of ['/lib', '/app-update']) {
    const own = await anoy.request(route);
    assert.equal(own.status, 200);
    assert.match(own.data, /data-release-channel="anoy"/);
    assert.doesNotMatch(own.data, /data-release-channel="kenny"|aria-label="Manage release channel"/);
    for (const match of own.data.matchAll(/<script(?:\s[^>]*)?>([\s\S]*?)<\/script>/g)) new Script(match[1]);
    assert.equal((await anoy.request(route + '?channel=kenny')).status, 403);
    assert.equal((await anoy.request(route + '?channel=third')).status, 403);
    assert.equal((await anoy.request(route + '?channel=anoy&channel=anoy')).status, 403);
    assert.notEqual((await admin.request(route)).status, 200, 'non-owner cannot open release pages');
  }
  assert.equal((await anoy.post('/lib?channel=anoy', { action: 'reset', channel: 'kenny' })).status, 403);
  assert.equal((await anoy.post('/app-update?channel=anoy', { action: 'remove', channel: 'kenny' })).status, 403);
  assert.equal((await anoy.request('/app-update/latest-build?channel=kenny')).status, 403);
});

test('the Owner manages the Anoy library and APK; discontinued-channel writes are refused', async () => {
  const raw = elf(299, 7);
  assert.equal((await anoy.post('/lib', { action: 'prepare_upload', channel: 'kenny', file_size: raw.length })).status, 403);
  const ticket = await anoy.post('/lib', { action: 'prepare_upload', file_size: raw.length });
  assert.equal(ticket.status, 200);
  assert.match(ticket.data.upload_path, /^anoy\/pending\//);
  assert.equal((await anon.request(ticket.data.upload_url, { method: 'PUT', body: raw, raw: true })).status, 200);
  assert.equal((await anoy.post('/lib', { action: 'upload', channel: 'kenny', version: 'owner-test', upload_path: ticket.data.upload_path })).status, 403);
  const published = await anoy.post('/lib', { action: 'upload', version: 'owner-test', upload_path: ticket.data.upload_path });
  assert.equal(published.status, 200);
  assert.equal(published.data.channel, 'anoy');
  assert.equal(active('client_release', 'anoy').uploaded_by, 'Anoy');
  assert.equal((await manifest('anoy')).sha256, sha(normalizeLibrary(raw)));
  assert.equal((await anoy.post('/lib', { action: 'game', channel: 'kenny', game_version: '4.9.0' })).status, 403);
  assert.equal((await anoy.post('/lib', { action: 'game', game_version: '4.9.0' })).status, 200);
  assert.equal((await anoy.post('/lib', { action: 'reset', owner_channel: 'kenny' })).status, 403);
  assert.equal((await anoy.post('/lib', { action: 'reset' })).status, 200);
  assert.equal((await manifest('anoy')).game_version, '4.9.0');
  const code = (active('app_release', 'anoy')?.version_code || 0) + 1;
  assert.equal((await anoy.post('/app-update', { action: 'publish', channel: 'kenny', version_name: '2.5.0', version_code: code,
    apk_url: 'https://github.com/o/r/releases/download/v1/KennyPvt-loader.apk', changelog: 'Refused publication' })).status, 403);
  const apk = await anoy.post('/app-update', { action: 'publish', version_name: '2.5.0', version_code: code,
    apk_url: 'https://github.com/o/r/releases/download/v1/Anoy-XLOX-loader.apk', changelog: 'Owner publication' });
  assert.equal(apk.status, 200);
  assert.equal(active('app_release', 'anoy').published_by, 'Anoy');
  assert.equal(active('app_release', 'anoy').version_code, code);
  assert.equal((await anoy.post('/app-update', { action: 'remove', channel: 'kenny' })).status, 403);
});

const matureQueued = (channel = null) => {
  for (const row of db()._store.library_storage_cleanup) if (!channel || row.channel === channel) row.delete_after = new Date(Date.now() - 1).toISOString();
};

const publishFixture = (actor, version, channel) => actor.post('/lib', {
  action: 'upload', ...(channel ? { channel } : {}), version, content_base64: elf(384, 13).toString('base64'),
});

test('a successful library replacement removes only retired bytes and keeps history metadata and both current libraries', async () => {
  const first = await publishFixture(anoy, 'retention-first');
  assert.equal(first.status, 200);
  const old = { ...active('client_release', 'anoy') };
  const secondPublish = await publishFixture(anoy, 'retention-second');
  assert.equal(secondPublish.status, 200);
  assert.equal(secondPublish.data.cleanup_pending, true);
  const api = db().storage.from(LIBRARY_BUCKET);
  assert.ok((await api.download(old.storage_path)).data, 'just-retired bytes remain during signed-download grace');
  matureQueued('anoy');
  const cleaned = await cleanLibraryStorage({ channel: 'anoy' });
  assert.equal(cleaned.ok, true); assert.ok(cleaned.deleted >= 1);
  assert.ok((await api.download(old.storage_path)).error, 'retired object physically removed via Storage API after grace');
  const audit = db()._store.client_release.find(row => row.id === old.id);
  assert.equal(audit.is_current, false);
  assert.equal(audit.version, old.version);
  assert.equal(audit.content_base64, null);
  for (const row of [active('client_release', 'anoy')]) {
    const downloaded = await api.download(row.storage_path);
    assert.ok(downloaded.data);
    assert.equal(sha(Buffer.from(await downloaded.data.arrayBuffer())), row.sha256);
  }
});

test('a failed stored-object readback never retires the current library or starts old-file cleanup', async () => {
  const before = await Promise.all(['anoy'].map(manifest));
  const queueBefore = JSON.stringify(db()._store.library_storage_cleanup);
  const storage = db().storage, from = storage.from;
  let output;
  storage.from = bucket => {
    const api = from.call(storage, bucket);
    return { ...api, async upload(path, ...args) { output = path; return api.upload(path, ...args); },
      async download(path) { return path === output ? { data: new Blob([Buffer.from('corrupt fixture')]), error: null } : api.download(path); } };
  };
  try {
    const response = await publishFixture(anoy, 'readback-failure');
    assert.equal(response.status, 500);
    assert.match(response.data.error, /previous release is still active/);
  } finally { storage.from = from; }
  assert.deepEqual(await Promise.all(['anoy'].map(manifest)), before);
  assert.equal(JSON.stringify(db()._store.library_storage_cleanup), queueBefore);
  assert.ok((await storage.from(LIBRARY_BUCKET).download(output)).error);
});

test('a resolved Storage deletion error leaves publication successful and retries cleanup on the next authorized page visit', async () => {
  const old = { ...active('client_release', 'anoy') };
  // Leave one due obsolete file to exercise a post-publication provider error.
  await publishFixture(anoy, 'before-cleanup-retry');
  matureQueued('anoy');
  db().storage._failNext('remove', 'fixture error with https://private.invalid/?secret=do-not-log');
  const published = await publishFixture(anoy, 'cleanup-retry');
  assert.equal(published.status, 200);
  assert.equal(published.data.ok, true);
  assert.equal(published.data.cleanup_pending, true);
  assert.equal((await manifest('anoy')).version, 'cleanup-retry');
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(old.storage_path)).data, 'failed deletion did not claim success');
  assert.ok(db()._store.library_storage_cleanup.some(row => row.storage_path === old.storage_path && !row.deleted_at));
  assert.notEqual((await admin.request('/lib?channel=anoy')).status, 200, 'non-owner page visit cannot run cleanup');
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(old.storage_path)).data, 'unauthorized page request cannot run another channel cleanup');
  matureQueued('anoy');
  assert.equal((await anoy.request('/lib')).status, 200);
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(old.storage_path)).error, 'next authenticated visit retries deletion');
  assert.ok((await db().storage.from(LIBRARY_BUCKET).download(active('client_release', 'anoy').storage_path)).data);
});

test('cleanup never deletes fresh pending uploads, fresh outputs, current files, unrelated files or other buckets', async () => {
  const store = db().storage;
  const api = store.from(LIBRARY_BUCKET);
  const fresh = `anoy/pending/${crypto.randomUUID()}`;
  const freshOutput = `anoy/releases/${crypto.randomUUID()}/libbgmi.zip`;
  const expired = `anoy/pending/${crypto.randomUUID()}`;
  const orphan = `anoy/releases/${crypto.randomUUID()}/libbgmi.zip`;
  const discontinued = `kenny/pending/${crypto.randomUUID()}`;
  const other = 'unrelated/archive.zip';
  const paths = [fresh, freshOutput, expired, orphan, discontinued, other];
  for (const path of paths) await api.upload(path, elf());
  for (const path of [expired, orphan, discontinued, other]) store._setCreatedAt(LIBRARY_BUCKET, path, '2000-01-01T00:00:00Z');
  await store.from('another-bucket').upload(expired, elf());
  store._setCreatedAt('another-bucket', expired, '2000-01-01T00:00:00Z');
  const initial = store._inventory().length;
  const queue = JSON.stringify(db()._store.library_storage_cleanup);
  const plan = await libraryStoragePlan();
  assert.equal(plan.applied, false);
  assert.equal(store._inventory().length, initial);
  assert.equal(JSON.stringify(db()._store.library_storage_cleanup), queue);
  await libraryStoragePlan({ channel: 'anoy', apply: true });
  matureQueued('anoy');
  const cleaned = await cleanLibraryStorage({ channel: 'anoy' });
  assert.equal(cleaned.ok, true);
  for (const path of [expired, orphan]) assert.ok((await api.download(path)).error);
  for (const path of [fresh, freshOutput, discontinued, other, active('client_release', 'anoy').storage_path]) {
    assert.ok((await api.download(path)).data, 'protected file remains');
  }
  assert.ok((await store.from('another-bucket').download(expired)).data);
  await assert.rejects(() => libraryStoragePlan({ channel: 'kenny', apply: true }), /Unknown release channel/);
  assert.ok((await api.download(discontinued)).data, 'discontinued-channel objects are never queued by the Anoy planner');
});

test('a cleanup acknowledgement failure can be retried idempotently without deleting the active release', async () => {
  const old = { ...active('client_release', 'anoy') };
  await publishFixture(anoy, 'before-ack-retry');
  matureQueued('anoy');
  const database = db(), from = database.from;
  let fail = true;
  database.from = table => {
    const query = from.call(database, table);
    if (table === 'library_storage_cleanup' && fail) {
      const update = query.update;
      query.update = function (patch) {
        fail = false;
        update.call(this, patch);
        this.execute = () => ({ data: null, error: { message: 'fixture acknowledgement failed' } });
        return this;
      };
    }
    return query;
  };
  try {
    const published = await publishFixture(anoy, 'ack-retry');
    assert.equal(published.status, 200);
    assert.equal(published.data.cleanup_pending, true);
  } finally { database.from = from; }
  assert.ok((await database.storage.from(LIBRARY_BUCKET).download(old.storage_path)).error);
  assert.equal((await cleanLibraryStorage({ channel: 'anoy' })).ok, true);
  assert.ok((await database.storage.from(LIBRARY_BUCKET).download(active('client_release', 'anoy').storage_path)).data);
});

test('external-library verification accepts real arm64/ZIP content but rejects broken/HTML/oversized links before retirement', async () => {
  const verify = (url, fetchImpl, options = {}) => verifyLibraryLink(url, { fetchImpl, ...options });
  assert.equal((await verify('https://cdn.example/lib.so', async () => new Response(elf(128)))).ok, true);
  assert.equal((await verify('https://cdn.example/lib.zip', async () => new Response(normalizeLibrary(elf(128))))).ok, true);
  for (const response of [new Response('<html>download page</html>'), new Response('not found', { status: 404 }),
    new Response(elf(128), { headers: { 'content-length': String(MAX_LIBRARY_BYTES + 1) } }),
    new Response(new Uint8Array(MAX_LIBRARY_BYTES + 1))]) {
    assert.equal((await verify('https://cdn.example/library', async () => response)).ok, false);
  }
  assert.equal((await verify('https://cdn.example/library', async () => new Response(null, { status: 302, headers: { location: 'http://unsafe.example/lib.so' } }))).ok, false);
  assert.equal((await verify('https://cdn.example/library', async () => new Response(null, { status: 302, headers: { location: '/loop' } }))).ok, false);
  for (const url of ['https://panel.example/api/lib/download', 'https://127.0.0.1/lib', 'https://10.0.0.1/lib', 'https://localhost/lib', 'https://a.vercel.app/lib']) {
    assert.equal((await verify(url, () => { throw new Error('Must not fetch this host'); }, { selfHosts: ['panel.example'] })).ok, false);
  }
  const timeout = await verify('https://cdn.example/lib', (_url, { signal }) => new Promise((_, reject) => {
    signal.addEventListener('abort', () => reject(new Error('fixture timeout')), { once: true });
  }), { timeoutMs: 5 });
  assert.equal(timeout.ok, false);
  const before = await Promise.all(['anoy'].map(manifest));
  const queued = JSON.stringify(db()._store.library_storage_cleanup);
  const failed = await anoy.post('/lib', { action: 'link', version: 'bad-link', external_url: 'https://cdn.example/bad-library.so' });
  assert.equal(failed.status, 400);
  assert.deepEqual(await Promise.all(['anoy'].map(manifest)), before);
  assert.equal(JSON.stringify(db()._store.library_storage_cleanup), queued);
});


test('HTTPS-linked libraries use the same 20 MiB input and combined expanded boundary', async () => {
  const raw = elf(MAX_LIBRARY_BYTES);
  const linked = await verifyLibraryLink('https://cdn.example/full.so', {
    fetchImpl: async () => new Response(raw, { headers: { 'content-length': String(raw.length) } }),
  });
  assert.equal(linked.ok, true);
  const each = Math.floor(7.57 * 1024 * 1024);
  const dual = Buffer.from(zipSync({ 'libbgmi.so': elf(each), 'libbgmilite.so': elf(each) }));
  assert.equal((await verifyLibraryLink('https://cdn.example/both.zip', { fetchImpl: async () => new Response(dual) })).ok, true);
  const tooLarge = Buffer.from(zipSync({ 'libbgmi.so': elf(MAX_LIBRARY_BYTES / 2), 'libbgmilite.so': elf(MAX_LIBRARY_BYTES / 2 + 1) }));
  const denied = await verifyLibraryLink('https://cdn.example/expanded.zip', { fetchImpl: async () => new Response(tooLarge) });
  assert.equal(denied.ok, false); assert.match(denied.error, /20 MB/);
});

test('a real binary ZIP with two 7.57 MiB libraries publishes/downloads intact without changing the other channel', async () => {
  const size = Math.floor(7.57 * 1024 * 1024);
  const bgmi = crypto.randomBytes(size), lite = crypto.randomBytes(size);
  bgmi.set(elf(64)); lite.set(elf(64));
  const archive = Buffer.from(zipSync({ 'libbgmi.so': bgmi, 'libbgmilite.so': lite }));
  assert.ok(archive.length > 10 * 1024 * 1024 && archive.length < MAX_LIBRARY_BYTES);
  assert.equal((await anon.request('/api/lib/manifest?channel=kenny')).status, 400);
  const ticket = await prepare(anoy, archive, 'bgmi-and-lite.zip');
  assert.equal(ticket.max_bytes, 20 * 1024 * 1024);
  const published = await anoy.post('/lib', { action: 'upload', upload_path: ticket.upload_path, version: '20mb-both-games' });
  assert.equal(published.status, 200);
  const current = await manifest('anoy');
  const redirect = await anon.request('/api/lib/download?channel=anoy');
  const download = await anon.request(redirect.location);
  assert.equal(sha(download.data), current.sha256);
  const files = unzipSync(download.data);
  assert.deepEqual(Buffer.from(files['libbgmi.so']), bgmi);
  assert.deepEqual(Buffer.from(files['libbgmilite.so']), lite);
  assert.equal((await anon.request('/api/lib/manifest?channel=kenny')).status, 400, 'discontinued channel stays refused after a 20 MiB publication');
  const html = (await anoy.request('/lib')).data;
  assert.match(html, /up to 20 MB uploaded and 20 MB total unpacked/);
  assert.match(html, /var MAX = Number\('20'\)/);
});
