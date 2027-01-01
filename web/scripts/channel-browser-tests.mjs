import { ownerPassword } from './offline-fixtures.mjs';
// Called by ui-screenshots.mjs on the OFFLINE demo server only. Tests the
// actual browser flow for referral deletion, uploads and release pages.
// Anoy is the only channel/owner; discontinued-channel access fails closed.
import assert from 'node:assert/strict';
import crypto from 'node:crypto';
import path from 'node:path';
import { zipSync } from 'fflate';

export async function channelBrowserTests(browser, base, out) {
  const ownerCtx = await browser.newContext({ viewport: { width: 1440, height: 900 }, colorScheme: 'dark' });
  const phoneCtx = await browser.newContext({ viewport: { width: 390, height: 844 }, colorScheme: 'dark' });
  const owner = await ownerCtx.newPage(), phone = await phoneCtx.newPage();
  const errors = [];
  for (const page of [owner, phone]) page.on('pageerror', error => errors.push(error.message));
  const login = async (page, username, password) => {
    await page.goto(`${base}/login`);
    await page.fill('#username', username); await page.fill('#password', password);
    await Promise.all([page.waitForURL('**/dashboard'), page.click('button[type=submit]')]);
  };
  const shot = (page, name) => page.screenshot({ path: path.join(out, `channels_${name}.png`), fullPage: true });
  const elf = (length) => {
    const bytes = Buffer.alloc(length);
    bytes.set([0x7f, 0x45, 0x4c, 0x46, 2, 1]); bytes[18] = 183;
    return bytes;
  };
  const publish = async (page, name, bytes, version) => {
    await page.goto(`${base}/lib`);
    await page.fill('#lib-version', version);
    await page.setInputFiles('#lib-file', { name, mimeType: 'application/octet-stream', buffer: bytes });
    const published = page.waitForResponse(response => {
      if (!response.url().endsWith('/lib') || response.request().method() !== 'POST') return false;
      try { return response.request().postDataJSON().action === 'upload'; } catch { return false; }
    }, { timeout: 30000 });
    await page.click('#lib-submit');
    const response = await published;
    assert.equal(response.status(), 200);
    const data = await response.json();
    assert.equal(data.ok, true); assert.equal(data.file_name, 'libbgmi.so');
    // Use a selector rather than waitForFunction's in-page eval: the panel
    // intentionally disallows unsafe-eval in its Content Security Policy.
    await page.locator('.hero-value').filter({ hasText: version }).waitFor({ state: 'visible' });
    return data;
  };
  try {
    await login(owner, 'Anoy', ownerPassword);
    await owner.goto(`${base}/admin/create-referral`);
    assert.deepEqual(await owner.locator('#accLevel option').evaluateAll(options => options.map(o => o.value).sort()), ['2', '3']);
    assert.doesNotMatch(await owner.locator('body').textContent(), /Anoy can invite|Choose Owner|Owner referrals expire/);
    await shot(owner, 'referral_form');
    await owner.selectOption('#accLevel', '3');
    await owner.fill('#set_saldo', '0');
    await Promise.all([owner.waitForNavigation(), owner.locator('form[action="/admin/create-referral"] button[type=submit]').click()]);
    const message = await owner.locator('[data-flash=success]').textContent();
    const deletedCode = /Referral code created: ([A-Z2-9]{7})/.exec(message)?.[1];
    assert.ok(deletedCode);
    await owner.getByRole('button', { name: `Delete referral ${deletedCode}`, exact: true }).click();
    await owner.locator('.modal-backdrop.show').waitFor();
    await shot(owner, 'referral_delete_confirm');
    await Promise.all([owner.waitForNavigation(), owner.locator('.modal .btn-danger').click()]);
    assert.equal(await owner.getByRole('button', { name: `Delete referral ${deletedCode}`, exact: true }).count(), 0);
    await phone.goto(`${base}/register`);
    for (const [field, value] of Object.entries({ username: 'DeletedInvite', fullname: 'Fixture User', email: 'deleted@example.com',
      password: 'OpaqueSignal93', password2: 'OpaqueSignal93', referral: deletedCode })) {
      await phone.fill(`[name=${field}]`, value);
    }
    await Promise.all([phone.waitForNavigation(), phone.click('button[type=submit]')]);
    assert.ok(new URL(phone.url()).pathname === '/register', 'deleted referral cannot register');

    // Phone viewport as the same single Owner: release pages are Anoy-only.
    await login(phone, 'Anoy', ownerPassword);
    await phone.goto(`${base}/admin/create-referral`);
    assert.equal(await phone.locator('#accLevel option[value="1"]').count(), 0);
    assert.ok(await phone.evaluate(() => document.documentElement.scrollWidth - window.innerWidth) <= 1, 'referral controls fit a phone');
    await shot(phone, 'phone_referrals');
    await phone.goto(`${base}/lib`);
    assert.equal(await phone.locator('[data-release-channel]').getAttribute('data-release-channel'), 'anoy');
    assert.match(await phone.locator('.page-sub').textContent(), /Anoy (?:library|APK updates)/);
    await shot(phone, 'phone_lib_empty');
    const refused = await phone.goto(`${base}/lib?channel=kenny`);
    assert.equal(refused?.status(), 403, 'discontinued channel page is refused');
    assert.equal((await phoneCtx.request.post(`${base}/lib`, { data: { action: 'reset', channel: 'kenny' } })).status(), 403);
    assert.equal((await phoneCtx.request.post(`${base}/app-update`, { data: { action: 'remove', channel: 'kenny' } })).status(), 403);

    // Browser uploads 20 MiB to a signed binary PUT, not a >4.5 MB panel JSON.
    await publish(owner, 'anything-i-like.so', elf(20 * 1024 * 1024), '1.8');
    await shot(owner, 'anoy_20mb_published');
    const randomElf = crypto.randomBytes(4 * 1024 * 1024); randomElf.set(elf(64));
    await publish(phone, 'my-release.zip', Buffer.from(zipSync({ 'nested/renamed.so': randomElf })), '0.1');
    await shot(phone, 'phone_zip_published');

    const a = await (await ownerCtx.request.get(`${base}/api/lib/manifest`)).json();
    assert.equal(a.channel, 'anoy'); assert.equal(a.version, '0.1');
    assert.equal((await ownerCtx.request.get(`${base}/api/lib/manifest?channel=kenny`)).status(), 400);
    await owner.goto(`${base}/lib`);
    assert.equal(await owner.locator('[data-release-channel]').getAttribute('data-release-channel'), 'anoy');
    assert.equal(await owner.locator('[aria-label="Manage release channel"]').count(), 0, 'single channel has no switcher');
    await owner.goto(`${base}/app-update`);
    const latestResponse = owner.waitForResponse(response => new URL(response.url()).pathname === '/app-update/latest-build');
    await owner.click('#app-latest');
    const latestUrl = new URL((await latestResponse).url());
    assert.ok(latestUrl.searchParams.get('channel') === null || latestUrl.searchParams.get('channel') === 'anoy');
    await owner.locator('#app-latest:not([disabled])').waitFor({ state: 'visible' });
    assert.match(await owner.inputValue('#app-apk-url'), /Anoy-XLOX-loader\.apk/);
    await owner.fill('#app-changelog', 'Offline browser authority check');
    const appPublished = owner.waitForResponse(response => new URL(response.url()).pathname === '/app-update' && response.request().method() === 'POST');
    await owner.click('#app-submit');
    const publishedApp = await appPublished;
    assert.equal(publishedApp.status(), 200); assert.equal((await publishedApp.json()).channel, 'anoy');
    await owner.locator('#app-remove').waitFor({ state: 'visible' });
    const removedResponse = owner.waitForResponse(response => new URL(response.url()).pathname === '/app-update' && response.request().method() === 'POST');
    await owner.click('#app-remove');
    await owner.locator('.modal-backdrop.show').waitFor();
    await owner.locator('.modal .btn-danger').click();
    assert.equal((await removedResponse).status(), 200);
    await owner.locator('#app-remove').waitFor({ state: 'detached' });
    assert.equal((await (await ownerCtx.request.get(`${base}/api/app/update`)).json()).available, false);
    await phone.goto(`${base}/app-update`);
    assert.match(await phone.locator('.page-sub').textContent(), /Anoy (?:library|APK updates)/);
    await shot(phone, 'phone_apk_channel');
    const overflow = await phone.evaluate(() => document.documentElement.scrollWidth - window.innerWidth);
    assert.ok(overflow <= 1, 'release UI fits a phone');
    assert.deepEqual(errors, [], 'no browser script errors in referral/upload flow');
    console.log('PASS browser: clean referral UI, confirmed deletion, 20 MiB .so + ZIP uploads, Anoy-only release pages and APK controls');
  } finally { await ownerCtx.close(); await phoneCtx.close(); }
}
