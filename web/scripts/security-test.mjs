// Offline security and error-handling regression tests for the panel.
import assert from 'node:assert/strict';
import crypto from 'node:crypto';
import { test } from 'node:test';

process.env.DB_DRIVER = 'memory';
process.env.NODE_ENV = 'test';
process.env.AUTH_SECRET = crypto.randomBytes(32).toString('hex');

const { isPrivateOrLocalHost, unsafeOutboundUrlReason } = await import('../src/url-guard.mjs');
const { verifyApkLink, pickLatestBuild } = await import('../src/app-release.mjs');
const { verifyLibraryLink } = await import('../src/library-link.mjs');
const { parseBody, back, requestUrl } = await import('../src/http.mjs');
const { createSessionToken, readSessionToken, readFlash, setSession, currentUser, hashPassword } = await import('../src/auth.mjs');
const { handleConnect, handleLibDownload, handleLibInfo } = await import('../src/licensing.mjs');
const { db } = await import('../src/db.mjs');
const { handle } = await import('../src/app.mjs');
const { buildSelect } = await import('../src/render.mjs');
const { registerFromReferral, revokeReferral, referralResult } = await import('../src/referrals.mjs');

function mockRes() {
  const headers = new Map();
  let ended = false;
  let body = '';
  const res = {
    statusCode: 200,
    headersSent: false,
    writableEnded: false,
    destroyed: false,
    setHeader(k, v) { headers.set(String(k).toLowerCase(), v); },
    getHeader(k) { return headers.get(String(k).toLowerCase()); },
    once() {},
    end(chunk = '') {
      if (chunk) body += Buffer.isBuffer(chunk) ? chunk.toString('utf8') : String(chunk);
      ended = true;
      res.headersSent = true;
      res.writableEnded = true;
    },
    get body() { return body; },
    get ended() { return ended; },
    get headers() { return headers; },
  };
  return res;
}

test('url-guard blocks loopback, private, link-local, CGNAT, and IPv4-mapped IPv6 hosts', () => {
  for (const host of [
    'localhost', 'localhost.', 'sub.localhost', 'printer.local', 'db.internal', 'router.home.arpa',
    '0.0.0.0', '127.0.0.1', '127.5.5.5', '10.0.0.1', '100.64.0.1', '169.254.169.254',
    '172.16.0.1', '172.31.255.255', '192.168.1.1', '198.18.0.1', '224.0.0.1',
    '[::]', '[::1]', '[fc00::1]', '[fd12::1]', '[fe80::1]', '[::ffff:127.0.0.1]',
    '[::ffff:7f00:1]', '[::ffff:169.254.169.254]',
  ]) {
    assert.equal(isPrivateOrLocalHost(host), true, `expected ${host} to be blocked`);
  }
  for (const host of ['github.com', 'release-assets.githubusercontent.com', '1.1.1.1', '8.8.8.8', '172.32.0.1', '100.63.255.255']) {
    assert.equal(isPrivateOrLocalHost(host), false, `expected ${host} to be allowed`);
  }
  assert.equal(unsafeOutboundUrlReason(new URL('http://github.com/a.apk')), 'protocol');
  assert.equal(unsafeOutboundUrlReason(new URL('https://u:p@github.com/a.apk')), 'credentials');
  assert.equal(unsafeOutboundUrlReason(new URL('https://anoy.vercel.app/a.apk')), 'panel');
  assert.equal(unsafeOutboundUrlReason(new URL('https://169.254.169.254/latest/meta-data')), 'private');
  assert.equal(unsafeOutboundUrlReason(new URL('https://github.com/o/r/releases/download/v1/app.apk')), null);
});

test('verifyApkLink and verifyLibraryLink refuse private/IPv6 targets and redirects before fetching', async () => {
  const boom = () => { throw new Error('Must not call fetch'); };
  for (const url of ['https://127.0.0.1/a.apk', 'https://169.254.169.254/a.apk', 'https://[::1]/a.apk', 'https://[::ffff:127.0.0.1]/a.apk', 'https://localhost./a.apk']) {
    assert.equal((await verifyApkLink(url, { fetchImpl: boom })).ok, false);
    assert.equal((await verifyLibraryLink(url, { fetchImpl: boom })).ok, false);
  }
  let calls = 0;
  const redirectToMetadata = async () => {
    calls += 1;
    return new Response(null, { status: 302, headers: { location: 'https://169.254.169.254/latest/meta-data' } });
  };
  const apkRes = await verifyApkLink('https://github.com/o/r/releases/download/v1/a.apk', { fetchImpl: redirectToMetadata });
  assert.equal(apkRes.ok, false);
  assert.match(apkRes.error, /private or local/);
  assert.equal(calls, 1);

  calls = 0;
  const libHtml = await verifyLibraryLink('https://cdn.example/file.zip', {
    fetchImpl: async () => new Response('<html>hi</html>', { status: 200, headers: { 'content-type': 'text/html' } }),
  });
  assert.equal(libHtml.ok, false);
  assert.match(libHtml.error, /web page/);

  const latest = pickLatestBuild([
    { tag_name: 'loaders-v4.5.1-71', assets: [{ name: 'Anoy-XLOX-loader.apk', browser_download_url: 'http://insecure.example/a.apk' }] },
  ]);
  assert.equal(latest, null);
});

test('http helpers strip prototype-pollution keys, handle bad Host headers, and block open redirects', async () => {
  const cleanJson = await parseBody({
    headers: { 'content-type': 'application/json' },
    body: '{"safe":"ok","__proto__":{"polluted":"yes"},"constructor":{"x":1},"prototype":{"y":2}}',
  });
  assert.equal(cleanJson.safe, 'ok');
  assert.equal(Object.hasOwn(cleanJson, '__proto__'), false);
  assert.equal(Object.hasOwn(cleanJson, 'constructor'), false);
  assert.equal(Object.hasOwn(cleanJson, 'prototype'), false);
  assert.equal(({}).polluted, undefined);

  const cleanForm = await parseBody({
    headers: { 'content-type': 'application/x-www-form-urlencoded' },
    body: 'safe=ok&__proto__=bad&constructor=bad&prototype=bad',
  });
  assert.equal(cleanForm.safe, 'ok');
  assert.equal(Object.hasOwn(cleanForm, '__proto__'), false);

  const badHost = requestUrl({ url: '/login', headers: { host: 'bad host/evil' } });
  assert.equal(badHost.hostname, 'localhost');

  assert.equal(back({ url: '/keys', headers: { host: 'panel.example', referer: 'https://panel.example//evil.com/path' } }, '/dashboard'), '/dashboard');
  assert.equal(back({ url: '/keys', headers: { host: 'panel.example', referer: 'https://panel.example/keys?page=2' } }, '/dashboard'), '/keys?page=2');
  assert.equal(back({ url: '/keys', headers: { host: 'panel.example', referer: 'javascript:alert(1)' } }, '/dashboard'), '/dashboard');
});

test('auth tokens reject extra segments, invalid payloads, non-object flash, and bind pv via HMAC with legacy fallback', async () => {
  const valid = createSessionToken({ uid: 1, un: 'Anoy', exp: Date.now() + 60_000, iat: Date.now() });
  assert.ok(readSessionToken(valid));
  assert.equal(readSessionToken(`${valid}.extra`), null);
  assert.equal(readSessionToken(createSessionToken({ uid: '1', un: 'Anoy', exp: Date.now() + 60_000 })), null);
  assert.equal(readSessionToken(createSessionToken({ uid: 1, un: 'Anoy', exp: 'not-a-time' })), null);

  const res = mockRes();
  const pwHash = hashPassword('StrongPass99');
  const user = { id_users: 77, username: 'SecCheck', password: pwHash, level: 3, status: 1, owner_channel: null };
  setSession(res, user, false);
  const cookie = res.getHeader('set-cookie')[0];
  const token = decodeURIComponent(cookie.split(';')[0].split('=')[1]);
  const payload = readSessionToken(token);
  assert.ok(payload.pv && !String(payload.pv).startsWith('$2'), 'new pv must not expose bcrypt prefix');

  const flashRes = mockRes();
  const arrayFlash = Buffer.from('["oops"]').toString('base64url');
  assert.deepEqual(readFlash({ headers: { cookie: `am_flash=${arrayFlash}` } }, flashRes), {});

  // Legacy 12-char bcrypt-prefix session stays accepted until natural expiry.
  await db().from('users').insert({ ...user, fullname: 'Sec Check', saldo: 0 });
  const legacyToken = createSessionToken({ uid: user.id_users, un: user.username, exp: Date.now() + 60_000, iat: Date.now(), pv: pwHash.slice(0, 12) });
  const legacyUser = await currentUser({ headers: { cookie: `am_session=${encodeURIComponent(legacyToken)}` } });
  assert.equal(legacyUser?.username, user.username);
  // Changing password hash invalidates the session.
  const wrongPvToken = createSessionToken({ uid: user.id_users, un: user.username, exp: Date.now() + 60_000, iat: Date.now(), pv: '$2a$08$WRONG' });
  assert.equal(await currentUser({ headers: { cookie: `am_session=${encodeURIComponent(wrongPvToken)}` } }), null);
});

test('sameOriginMutation blocks Origin: null without Referer and security headers are set', async () => {
  const res = mockRes();
  await handle({
    method: 'POST', url: '/keys/ban',
    headers: { host: 'panel.example', origin: 'null', 'content-type': 'application/x-www-form-urlencoded' },
    body: { userkey: 'ANOY-2H-LYK0Y', ban: '1' },
  }, res);
  assert.equal(res.statusCode, 403);
  assert.match(res.body, /cross_site_blocked/);

  const loginRes = mockRes();
  await handle({ method: 'GET', url: '/login', headers: { host: 'panel.example' } }, loginRes);
  assert.equal(loginRes.statusCode, 200);
  assert.equal(loginRes.getHeader('x-content-type-options'), 'nosniff');
  assert.equal(loginRes.getHeader('x-permitted-cross-domain-policies'), 'none');
  assert.equal(loginRes.getHeader('x-dns-prefetch-control'), 'off');
  assert.match(loginRes.getHeader('permissions-policy') || '', /camera=\(\)/);
});

test('render helpers escape select class names safely', () => {
  const html = buildSelect('x', 'x', { 1: 'One' }, '1', 'input" onclick="alert(1)');
  assert.doesNotMatch(html, /onclick="/);
  assert.match(html, /&quot;/);
});

test('/connect fails closed when device bind DB update errors and prevents concurrent max_devices bypass', async () => {
  const keyName = 'SEC-RACE-TEST-01';
  await db().from('keys_code').insert({
    game: 'PUBG', user_key: keyName, duration: 24, max_devices: 1,
    devices: null, status: 1, registrator: 'Anoy', expired_date: null,
  });
  const [r1, r2] = [mockRes(), mockRes()];
  await Promise.all([
    handleConnect({}, r1, { game: 'PUBG', user_key: keyName, serial: 'DEV_ONE' }),
    handleConnect({}, r2, { game: 'PUBG', user_key: keyName, serial: 'DEV_TWO' }),
  ]);
  const j1 = JSON.parse(r1.body), j2 = JSON.parse(r2.body);
  assert.equal([j1.status, j2.status].filter(Boolean).length, 1, 'only one device may claim a 1-device key concurrently');
  assert.equal([j1.reason, j2.reason].filter(r => r === 'MAX DEVICE REACHED').length, 1);

  // Forced DB write failure must return 503 instead of granting access.
  const outageKey = 'SEC-OUTAGE-TEST-01';
  await db().from('keys_code').insert({
    game: 'PUBG', user_key: outageKey, duration: 24, max_devices: 1,
    devices: null, status: 1, registrator: 'Anoy', expired_date: null,
  });
  const database = db(), origFrom = database.from;
  database.from = (table) => {
    const q = origFrom.call(database, table);
    if (table === 'keys_code') {
      const origUpdate = q.update;
      q.update = function (patch) {
        origUpdate.call(this, patch);
        this.execute = () => ({ data: null, error: { message: 'simulated db outage' } });
        return this;
      };
    }
    return q;
  };
  try {
    const failRes = mockRes();
    await handleConnect({}, failRes, { game: 'PUBG', user_key: outageKey, serial: 'DEV_THREE' });
    assert.equal(failRes.statusCode, 503);
    assert.equal(JSON.parse(failRes.body).status, false);
  } finally { database.from = origFrom; }
});

test('/api/lib/info omits uploaded_by and external_url; /api/lib/download blocks non-https redirects', async () => {
  const rows = db()._store.client_release;
  const saved = rows.map((r) => ({ ...r }));
  try {
    rows.length = 0;
    rows.push({
      id: 99, channel: 'anoy', version: '9.9', file_name: 'libbgmi.so',
      file_size: 0, sha256: '', storage_path: null, content_base64: null,
      external_url: 'http://insecure.example/lib.so', notes: 'test',
      is_current: true, uploaded_by: 'SecretOwnerName', created_at: new Date().toISOString(),
    });
    const infoRes = mockRes();
    await handleLibInfo(infoRes, 'anoy');
    assert.equal(infoRes.statusCode, 200);
    const info = JSON.parse(infoRes.body);
    assert.equal(info.releases[0].source, 'link');
    assert.equal('uploaded_by' in info.releases[0], false);
    assert.equal('external_url' in info.releases[0], false);

    const dlRes = mockRes();
    await handleLibDownload({ method: 'GET' }, dlRes, 'anoy');
    assert.equal(dlRes.statusCode, 502);
    assert.equal(dlRes.getHeader('location'), undefined);
  } finally {
    rows.length = 0;
    rows.push(...saved);
  }
});

test('referralResult rejects malformed JSON and non-object payloads safely', () => {
  assert.throws(() => referralResult({ data: '{bad', error: null }), /Referral action failed/);
  assert.throws(() => referralResult({ data: '[]', error: null }), /Referral action failed/);
  assert.throws(() => referralResult({ data: null, error: null }), /Referral action failed/);
  assert.equal(typeof registerFromReferral, 'function');
  assert.equal(typeof revokeReferral, 'function');
});
