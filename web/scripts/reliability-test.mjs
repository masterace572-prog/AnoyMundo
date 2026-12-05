import { readFileSync } from 'node:fs';
import vm from 'node:vm';
import { test } from 'node:test';
import assert from 'node:assert/strict';
const source = readFileSync(new URL('../public/assets/js/app-ui.js', import.meta.url), 'utf8');
function client(fetcher, delay = 20) {
  const window = { addEventListener() {}, AbortController };
  const document = { body: null, readyState: 'loading', addEventListener() {} };
  vm.runInNewContext(source, { window, document, AbortController, URLSearchParams,
    fetch: fetcher, setTimeout: (fn, ms) => setTimeout(fn, Math.min(ms, delay)), clearTimeout });
  return window.AnoyUI;
}
const response = (body, status = 200) => ({ ok: status < 400, status, redirected: false, json: async () => body });
test('confirmed JSON mutation succeeds', async () => {
  const ui = client(async () => response({ ok: true, value: 1 }));
  assert.equal((await ui.post('/test', {})).value, 1);
});
test('unconfirmed or malformed mutation never reports success', async () => {
  for (const reply of [response({}), response(null), response({ ok: false }, 503), { ok: true, status: 200, json: async () => { throw new Error('not json'); } }]) {
    const ui = client(async () => reply);
    await assert.rejects(ui.post('/test', {}), /not confirmed/i);
  }
});
test('timeout bounds both response headers and body and aborts transport', async () => {
  for (const bodyStalls of [false, true]) {
    let signal;
    const never = new Promise(() => {});
    const ui = client((url, opts) => { signal = opts.signal; return bodyStalls ? Promise.resolve({ ok: true, status: 200, json: () => never }) : never; });
    await assert.rejects(ui.post('/test', {}), /not confirmed/i);
    assert.equal(signal.aborted, true);
  }
});
test('validation feedback remains specific', async () => {
  const ui = client(async () => response({ ok: false, error: 'Invalid field' }, 400));
  await assert.rejects(ui.post('/test', {}), /Invalid field/);
});

test('PostgREST read deadline respects caller cancellation and leaves writes unchanged', async () => {
  const { boundedReadFetch } = await import('../src/db.mjs');
  const controller = new AbortController();
  let readSignal;
  const fake = async (url, opts) => { readSignal = opts.signal; return 'ok'; };
  const url = 'https://example.invalid/rest/v1/users';
  assert.equal(await boundedReadFetch(url, { signal: controller.signal }, fake, 20), 'ok');
  controller.abort();
  assert.equal(readSignal.aborted, true);
  let writeSignal;
  await boundedReadFetch(url, { method: 'POST' }, async (_, opts) => { writeSignal = opts.signal; });
  assert.equal(writeSignal, undefined);
});
test('PostgREST read deadline actually aborts a stalled read', async () => {
  const { boundedReadFetch } = await import('../src/db.mjs');
  let signal;
  await boundedReadFetch('https://example.invalid/rest/v1/users', {}, async (_, opts) => { signal = opts.signal; }, 10);
  await new Promise(resolve => setTimeout(resolve, 30));
  assert.equal(signal.aborted, true);
});
