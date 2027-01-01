import crypto from 'node:crypto';
import { LIBRARY_BUCKET } from './library-package.mjs';
import { isManagedLibraryPath } from './library-storage-core.mjs';
import { validHttpsUrl } from './app-release.mjs';
import { config } from './config.mjs';
import { db, getSettings, getKeyForGame, deviceList } from './db.mjs';
import { envStatus } from './config.mjs';
import { sendJson, sendText, sqlDateTime } from './render.mjs';

const md5 = (value) => crypto.createHash('md5').update(String(value)).digest('hex');

/**
 * Port of app/Controllers/Connect.php::index_post().
 * Keeps the exact JSON contract the Android client expects.
 */
export async function handleConnect(req, res, body) {
  try {
    return await connect(req, res, body);
  } catch (error) {
    console.error('[anoymundo] /connect failed:', error?.message || 'unexpected error');
    return sendJson(res, { status: false, reason: 'SERVER UNAVAILABLE' }, 503);
  }
}

async function connect(req, res, body) {
  const game = String(body.game || '').trim();
  const userKey = String(body.user_key || '').trim();
  const serial = String(body.serial || '').trim();

  if (!game || !serial || !userKey) {
    return sendJson(res, { status: false, reason: 'INVALID PARAMETER' });
  }
  if (!/^[A-Za-z0-9_-]{1,32}$/.test(game) || !/^[A-Za-z0-9_-]{1,128}$/.test(serial) ||
      !/^[A-Za-z0-9_-]{1,64}$/.test(userKey)) {
    return sendJson(res, { status: false, reason: 'Bad Parameter' });
  }

  const settings = await getSettings();

  // Maintenance mode: the original returned status=true with a message.
  if (settings.onoff.status === 'on') {
    return sendJson(res, { status: true, reason: settings.onoff.myinput || 'Server is Under Maintenance' });
  }

  const now = new Date();
  let key = await getKeyForGame(userKey, game);
  if (!key) return sendJson(res, { status: false, reason: 'USER OR GAME NOT REGISTERED' });
  if (Number(key.status) !== 1) return sendJson(res, { status: false, reason: 'USER BLOCKED' });

  let expiry = key.expired_date ? new Date(key.expired_date) : null;
  if (!expiry || Number.isNaN(expiry.getTime())) {
    const candidate = new Date(now.getTime() + Number(key.duration || 1) * 3600_000).toISOString();
    const { data: activated, error: activateError } = await db().from('keys_code')
      .update({ expired_date: candidate, updated_at: now.toISOString() })
      .eq('id_keys', key.id_keys)
      .is('expired_date', null)
      .select('expired_date');
    if (activateError) {
      console.error('[anoymundo] /connect expiry activation failed:', activateError.message);
      return sendJson(res, { status: false, reason: 'SERVER UNAVAILABLE' }, 503);
    }
    if (activated?.length) {
      expiry = new Date(activated[0].expired_date || candidate);
    } else {
      const fresh = await getKeyForGame(userKey, game);
      if (!fresh) return sendJson(res, { status: false, reason: 'USER OR GAME NOT REGISTERED' });
      key = fresh;
      expiry = fresh.expired_date ? new Date(fresh.expired_date) : new Date(candidate);
    }
  }
  if (expiry.getTime() <= now.getTime()) {
    return sendJson(res, { status: false, reason: 'EXPIRED KEY' });
  }

  // Optimistic concurrency prevents concurrent sign-ins from bypassing max_devices
  // without requiring a schema change or DB migration.
  let maxDevices = Number(key.max_devices || 1);
  let bound = false;
  for (let attempt = 0; attempt < 3; attempt++) {
    if (Number(key.status) !== 1) return sendJson(res, { status: false, reason: 'USER BLOCKED' });
    maxDevices = Number(key.max_devices || 1);
    const devices = deviceList(key.devices);
    if (devices.includes(serial)) {
      bound = true;
      break;
    }
    if (devices.length >= maxDevices) {
      return sendJson(res, { status: false, reason: 'MAX DEVICE REACHED' });
    }
    devices.push(serial);
    let update = db().from('keys_code')
      .update({ devices: devices.join(','), updated_at: new Date().toISOString() })
      .eq('id_keys', key.id_keys);
    update = key.devices == null ? update.is('devices', null) : update.eq('devices', key.devices);
    const { data: saved, error: bindError } = await update.select('id_keys,devices');
    if (bindError) {
      console.error('[anoymundo] /connect device bind failed:', bindError.message);
      return sendJson(res, { status: false, reason: 'SERVER UNAVAILABLE' }, 503);
    }
    if (saved?.length) {
      bound = true;
      break;
    }
    const fresh = await getKeyForGame(userKey, game);
    if (!fresh) return sendJson(res, { status: false, reason: 'USER OR GAME NOT REGISTERED' });
    key = fresh;
    const freshExpiry = key.expired_date ? new Date(key.expired_date) : expiry;
    if (freshExpiry.getTime() <= Date.now()) {
      return sendJson(res, { status: false, reason: 'EXPIRED KEY' });
    }
    expiry = freshExpiry;
  }
  if (!bound) {
    return sendJson(res, { status: false, reason: 'SERVER UNAVAILABLE' }, 503);
  }

  // The token is derived from the key exactly as the loader sent it, so the
  // loader's own md5 check matches even for a legacy mixed-case spelling.
  const real = `${game}-${userKey}-${serial}-${config.staticWords}`;
  const feature = settings.feature || {};
  const expiryText = expiry.toISOString();
  return sendJson(res, {
    status: true,
    data: {
      real,
      token: md5(real),
      modname: settings.modname.modname,
      mod_status: settings.ftext._status,
      credit: settings.ftext._ftext,
      ESP: feature.esp || 'off',
      Item: feature.item || 'off',
      AIM: feature.aim || 'off',
      SilentAim: feature.silentaim || 'off',
      BulletTrack: feature.bullettrack || 'off',
      Floating: feature.floating || 'off',
      Memory: feature.memory || 'off',
      Setting: feature.setting || 'off',
      expired_date: expiryText,
      EXP: expiryText,
      exdate: expiryText,
      device: maxDevices,
      rng: Math.floor(Date.now() / 1000),
    },
  });
}

export function handleConnectInfo(res) {
  return sendJson(res, {
    web_info: {
      _client: config.brand,
      license: config.license,
      version: config.version,
    },
    web__dev: {
      author: `@${config.telegramHandle}`,
      telegram: `https://t.me/${config.telegramHandle}`,
    },
  });
}

/** GET /api/health - used by Vercel / the deployment checklist. */
export async function handleHealth(res, deep = false) {
  const started = Date.now();
  const env = envStatus();
  const memory = process.env.DB_DRIVER === 'memory';
  const envOk = memory || env.ok;
  const checks = {
    env: {
      ok: envOk,
      detail: memory ? 'ok · offline memory driver' : env.ok ? 'ok' : `missing: ${env.missing.join(', ')}`,
    },
  };
  let ok = envOk;
  let client = null;
  try {
    client = db();
  } catch {
    ok = false;
    checks.database = { ok: false, detail: 'database unavailable' };
    checks.lib_channel = { ok: false, detail: 'database unavailable' };
    checks.schema = { ok: false, detail: 'unavailable (database not configured)' };
    return sendJson(res, { ok, ms: Date.now() - started, driver: process.env.DB_DRIVER === 'memory' ? 'memory' : 'supabase', checks }, 500);
  }
  const [database, libChannel] = await Promise.all([
    client.from('onoff').select('id').eq('id', 1).maybeSingle().then((r) => r).catch((e) => ({ error: e })),
    client.from('client_release').select('channel,version,file_name').eq('is_current', true).limit(2)
      .then((r) => r).catch((e) => ({ error: e })),
  ]);
  if (database.error) {
    ok = false;
    console.error('[anoymundo] /api/health database check failed:', database.error?.message || 'error');
    checks.database = { ok: false, detail: 'database unreachable' };
  } else {
    checks.database = { ok: true, detail: `connected · ${sqlDateTime()} IST` };
  }
  if (libChannel.error) {
    ok = false;
    console.error('[anoymundo] /api/health lib_channel check failed:', libChannel.error?.message || 'error');
    checks.lib_channel = { ok: false, detail: 'release table unavailable' };
  } else {
    checks.lib_channel = {
      ok: true,
      detail: libChannel.data?.length ? libChannel.data.map(row => `${row.channel}: ${row.version} (${row.file_name})`).join('; ') : 'no releases uploaded',
    };
  }
  try {
    const expected = {
      users: 'id_users', keys_code: 'id_keys', history: 'id_history', referral_code: 'id_reff',
      feature: 'id', modname: 'id', onoff: 'id', _ftext: 'id', credit: 'id', lib: 'id',
      client_release: 'id', app_release: 'id', auth_attempt: 'id', key_orders: 'request_id',
    };
    // Check presence with ONE lightweight column/row. A HEAD count selecting
    // '*' can still make PostgREST process every historical base64 release.
    const results = await Promise.all(Object.entries(expected).map(async ([table, column]) => {
      try {
        const { error } = await client.from(table).select(column).limit(1);
        return error ? table : null;
      } catch { return table; }
    }));
    const missing = results.filter(Boolean);
    const total = results.length, present = total - missing.length;
    checks.schema = { ok: !missing.length, detail: `${present}/${total} expected tables present` + (missing.length ? ` (unavailable: ${missing.join(', ')})` : '') };
    if (missing.length) ok = false;
  } catch (e) {
    console.error('[anoymundo] /api/health schema check failed:', e?.message || 'error');
    checks.schema = { ok: false, detail: 'schema check failed' };
    ok = false;
  }
  // Optional deep probe (?rpc=1): prove the billing RPC is reachable from the
  // serverless function through PostgREST. The deliberately invalid price makes
  // the function reject the order and remove its own idempotency row, so this
  // has no lasting effect on keys or balances.
  if (deep && !memory) {
    try {
      const { data, error } = await client.rpc('create_keys_atomic', {
        p_request_id: `health-${Date.now()}-${Math.random().toString(36).slice(2, 9)}`,
        p_user_id: 0, p_game: 'PUBG', p_duration: 1, p_max_devices: 1,
        p_unit_price: 0, p_total_price: 0, p_keys: ['health-probe'],
      });
      let result = data;
      try { if (typeof result === 'string') result = JSON.parse(result); } catch { /* keep raw */ }
      const rpcOk = !error && result?.ok === false && typeof result.code === 'string';
      if (error) console.error('[anoymundo] /api/health rpc check failed:', error?.message || 'error');
      checks.billing_rpc = {
        ok: rpcOk,
        detail: error ? 'billing RPC unavailable' : (result?.code || 'unexpected response'),
      };
      if (!rpcOk) ok = false;
    } catch (e) {
      console.error('[anoymundo] /api/health rpc check failed:', e?.message || 'error');
      checks.billing_rpc = { ok: false, detail: 'billing RPC unavailable' };
      ok = false;
    }
  }
  return sendJson(res, { ok, ms: Date.now() - started, driver: process.env.DB_DRIVER === 'memory' ? 'memory' : 'supabase', checks }, ok ? 200 : 500);
}

/** Plain-text version string read by the Android loader (Downtwo.java). */
export async function handleLibVersion(res, channel = 'anoy') {
  try {
    const { data, error } = await db().from('client_release').select('version').eq('channel', channel).eq('is_current', true).maybeSingle();
    if (error) throw new Error(error.message);
    const value = data?.version || (channel === 'anoy' ? process.env.FALLBACK_LIB_VERSION || '1.0' : '0.0');
    return sendText(res, `${value}\n`);
  } catch (e) {
    // Never invent a version on a database error: a made-up number would
    // force every loader into a pointless (and failing) update.
    console.error('[anoymundo] /api/lib/version failed:', e?.message || 'error');
    return sendText(res, 'unavailable\n', 503);
  }
}

/**
 * JSON description of the current loader library, read by the app's
 * mandatory update check before sign-in:
 *   { ok, version, available, size, sha256, source, notes, game_version, updated_at }
 * `available` is false when nothing downloadable has been published yet.
 * `game_version` (v2.3.5) is the newest BGMI version the library works with;
 * empty means the app shows no BGMI warning.
 */
export async function handleLibManifest(res, channel = 'anoy') {
  try {
    const { data, error } = await db().from('client_release')
      .select('version,file_name,file_size,sha256,external_url,storage_path,notes,game_version,created_at')
      .eq('channel', channel).eq('is_current', true).maybeSingle();
    if (error) throw new Error(error.message);
    // An uploaded file always stores its size and sha256; a pushed link clears
    // both. Reading those avoids transferring the file itself.
    const hasFile = !!(data && Number(data.file_size) > 0 && data.sha256);
    const hasLink = !!(data && data.external_url);
    return sendJson(res, {
      ok: true, channel, library_name: 'libbgmi.so',
      version: data?.version || (channel === 'anoy' ? process.env.FALLBACK_LIB_VERSION || '1.0' : '0.0'),
      available: hasFile || hasLink,
      size: hasFile ? Number(data.file_size || 0) : 0,
      sha256: hasFile ? String(data.sha256 || '') : '',
      source: hasFile ? 'file' : hasLink ? 'link' : 'none',
      file_name: data?.file_name || '',
      notes: data?.notes || '',
      game_version: data?.game_version || '',
      updated_at: data?.created_at || null,
    });
  } catch (e) {
    console.error('[anoymundo] /api/lib/manifest failed:', e?.message || 'error');
    return sendJson(res, { ok: false, error: 'Update service temporarily unavailable.' }, 503);
  }
}

/** Binary release download. Also serves the legacy /Onlinelib/lib.so path. */
export async function handleLibDownload(req, res, channel = 'anoy') {
  try {
    const { data, error } = await db().from('client_release')
      .select('version,file_name,content_base64,storage_path,external_url,file_size,sha256')
      .eq('channel', channel).eq('is_current', true).maybeSingle();
    if (error) throw new Error(error.message);
    if (!data) return sendText(res, 'No release has been uploaded yet.', 404);
    // A stored file always wins. Only a release published as a pure link (the
    // /lib "Push a link" action clears content_base64) redirects, so an old
    // external URL can never shadow a freshly uploaded file.
    res.setHeader('X-Release-Version', String(data.version || '').replace(/[\r\n]/g, ''));
    if (data.storage_path) {
      if (!isManagedLibraryPath(data.storage_path)) {
        throw new Error('Stored library path failed validation.');
      }
      const { data: signed, error: signError } = await db().storage.from(LIBRARY_BUCKET).createSignedUrl(data.storage_path, 60, { download: 'libbgmi.zip' });
      if (signError || !signed?.signedUrl) throw new Error('Cannot sign the library download.');
      res.statusCode = 302;
      res.setHeader('Location', signed.signedUrl);
      res.setHeader('Cache-Control', 'no-store');
      if (data.sha256) res.setHeader('X-Content-SHA256', String(data.sha256).replace(/[\r\n]/g, ''));
      return res.end();
    }
    if (!data.content_base64 && data.external_url) {
      if (!validHttpsUrl(data.external_url)) {
        return sendText(res, 'The current release download link is invalid.', 502);
      }
      res.statusCode = 302;
      res.setHeader('Location', data.external_url);
      res.setHeader('Cache-Control', 'no-store');
      return res.end();
    }
    if (!data.content_base64) return sendText(res, 'The current release has no file attached.', 404);
    const buffer = Buffer.from(data.content_base64, 'base64');
    const safeName = String(data.file_name || 'release.zip').replace(/[^A-Za-z0-9._-]/g, '_') || 'release.zip';
    res.statusCode = 200;
    res.setHeader('Content-Type', 'application/zip');
    res.setHeader('Content-Disposition', `attachment; filename="${safeName}"`);
    res.setHeader('Content-Length', buffer.length);
    res.setHeader('Cache-Control', 'no-store');
    // Lets the loader verify the file arrived complete and unmodified.
    if (data.sha256) res.setHeader('X-Content-SHA256', String(data.sha256).replace(/[\r\n]/g, ''));
    if (String(req.method || 'GET').toUpperCase() === 'HEAD') return res.end();
    return res.end(buffer);
  } catch (e) {
    console.error('[anoymundo] /api/lib/download failed:', e?.message || 'error');
    return sendText(res, 'Download temporarily unavailable. Please try again.', 503);
  }
}

export function handleLibInfo(res, channel = 'anoy') {
  return db().from('client_release')
    .select('id,version,file_name,file_size,sha256,external_url,notes,is_current,created_at')
    .eq('channel', channel).order('id', { ascending: false }).limit(20)
    .then(({ data, error }) => {
      if (error) {
        console.error('[anoymundo] /api/lib/info failed:', error.message);
        return sendJson(res, { ok: false, error: 'Release info temporarily unavailable.' }, 500);
      }
      const releases = (data || []).map((row) => ({
        id: row.id,
        version: row.version,
        file_name: row.file_name,
        file_size: Number(row.file_size || 0),
        sha256: row.sha256 || '',
        source: Number(row.file_size) > 0 && row.sha256 ? 'file' : row.external_url ? 'link' : 'none',
        notes: row.notes || '',
        is_current: !!row.is_current,
        created_at: row.created_at,
      }));
      return sendJson(res, { releases }, 200);
    })
    .catch((error) => {
      console.error('[anoymundo] /api/lib/info failed:', error?.message || 'error');
      return sendJson(res, { ok: false, error: 'Release info temporarily unavailable.' }, 500);
    });
}
