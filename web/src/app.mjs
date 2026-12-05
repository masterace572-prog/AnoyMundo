import crypto from 'node:crypto';
import { ownerChannel, CHANNELS, publicChannel, releasePageContext, isRealOwner, managedChannels } from './channels.mjs';
import { registerFromReferral, revokeReferral } from './referrals.mjs';
import { doLibUpload } from './library-release.mjs';
import { cleanLibraryStorage } from './library-storage.mjs';
import { config } from './config.mjs';
import {
  db, getUserByUsername, listUsers, getKeyById, getKeyByUserKey,
  getSettings, deviceList,
} from './db.mjs';
import {
  currentUser, authenticate, hashPassword, codeHash, verifyPassword,
  setSession, clearSession, getClientIp, displayName, passwordIssue,
  forgetSession, forgetAllSessions, levelName,
} from './auth.mjs';
import {
  renderPage, sendHtml, sendJson, sendText, buildSelect, sqlDateTime, parseIstDateTime,
  humanDate, longDate, shortDate, durationLabel, escapeHtml, relativeUntil,
  iconSvg,
} from './render.mjs';
import { requestUrl, pathOf, parseBody, redirect, back } from './http.mjs';
import { handleAppUpdateCheck, doAppReleasePost, appReleasePageData, validHttpsUrl, handleLatestBuild } from './app-release.mjs';
import {
  handleConnect, handleConnectInfo, handleHealth, handleLibVersion,
  handleLibDownload, handleLibInfo, handleLibManifest,
} from './licensing.mjs';
import {
  createKeysForUser, deleteKeysWithRefund, refundMessage, keyPrefix, isUnlimited, normalizeKey,
} from './key-service.mjs';

// ---------------------------------------------------------------------------
// small utilities
// ---------------------------------------------------------------------------
const str = (v) => String(v ?? '').trim();
const num = (v, fallback = 0) => (Number.isFinite(Number(v)) ? Number(v) : fallback);
const alnum = (v, min, max) => new RegExp(`^[A-Za-z0-9]{${min},${max}}$`).test(str(v));
const REFERRAL_ALPHABET = 'ABCDEFGHJKLMNPQRSTUVWXYZ23456789';
const randomCode = (n) => Array.from({ length: n }, () => REFERRAL_ALPHABET[crypto.randomInt(REFERRAL_ALPHABET.length)]).join('');
const inr = (v) => `₹${Number(v || 0).toLocaleString('en-IN')}`;
const nowIso = () => new Date().toISOString();

/** Server-Timing: app;dur=<ms> - time spent in this function (for speed checks). */
function serverTiming(req, res) {
  if (typeof res.end !== 'function' || typeof res.setHeader !== 'function') return;
  const started = performance.now();
  const ref = crypto.randomBytes(8).toString('hex');
  res.setHeader('X-Request-Id', ref);
  const end = res.end;
  res.end = function timedEnd(...args) {
    const elapsed = performance.now() - started;
    if (!res.headersSent) res.setHeader('Server-Timing', `app;dur=${elapsed.toFixed(1)}`);
    if (elapsed >= 1500 || res.statusCode >= 500) {
      // No query string, form fields, cookies, licence keys or credentials.
      console.warn(JSON.stringify({ event: 'request_timing', ref, method: req.method,
        status: res.statusCode, duration_ms: Math.round(elapsed) }));
    }
    return end.apply(this, args);
  };
}

function userCtx(user) {
  return { user, title: '' };
}

async function guard(req, res, { admin = false, owner = false } = {}) {
  const user = await currentUser(req);
  if (!user) {
    redirect(res, '/login', { msgWarning: 'Please sign in to continue.' });
    return null;
  }
  if (admin && !user.isAdmin) {
    redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
    return null;
  }
  if (owner && !user.isOwner) {
    redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
    return null;
  }
  return user;
}

function page(req, res, name, data = {}) {
  return sendHtml(res, renderPage(req, res, name, data));
}

/** Canonical public origin used by the in-panel API docs examples. */
function publicBase(req) {
  if (config.baseUrl) return String(config.baseUrl).replace(/\/+$/, '');
  const h = req.headers || {};
  const host = String(h['x-forwarded-host'] || h.host || 'localhost:3000').split(',')[0].trim();
  const local = /^(localhost|127\.0\.0\.1)(:|$)/.test(host);
  const proto = String(h['x-forwarded-proto'] || (local ? 'http' : 'https')).split(',')[0].trim();
  return `${proto}://${host}`;
}

function fail(req, res, url, message, errors = {}, old = {}) {
  return redirect(res, url, { msgDanger: message, errors, old });
}

async function logAttempt(username, ip, ok) {
  try {
    await db().from('auth_attempt').insert({
      username: String(username || '').slice(0, 66), ip: String(ip).slice(0, 100),
      ok: !!ok, created_at: nowIso(),
    });
  } catch { /* audit table is best-effort */ }
}

/** Simple brute-force guard. Fails open if the audit table is unavailable. */
async function tooManyAttempts(username, ip) {
  const since = new Date(Date.now() - 10 * 60_000).toISOString();
  try {
    const [byUser, byIp] = await Promise.all([
      db().from('auth_attempt').select('id', { count: 'exact', head: true })
        .eq('ok', false).eq('username', String(username).slice(0, 66)).gt('created_at', since),
      db().from('auth_attempt').select('id', { count: 'exact', head: true })
        .eq('ok', false).eq('ip', String(ip).slice(0, 100)).gt('created_at', since),
    ]);
    return (byUser.count || 0) >= 8 || (byIp.count || 0) >= 15;
  } catch { return false; }
}

// Date inputs show and accept IST (see render.mjs); stored as a UTC instant.
function parseDateInput(value) {
  if (!value) return null;
  return parseIstDateTime(str(value));
}

function buildDevices(text, max) {
  const list = str(text).split(/[\n,]+/).map((s) => s.replace(/[^A-Za-z0-9]/g, '')).filter(Boolean);
  return Array.from(new Set(list)).slice(0, Math.max(1, num(max, 1))).join(',');
}

// ---------------------------------------------------------------------------
// JSON list endpoint for the keys table (search + pagination)
// ---------------------------------------------------------------------------
function listParams(q) {
  const per = Math.min(100, Math.max(5, Math.trunc(num(q.get('per'), 25)) || 25));
  const pageNo = Math.max(1, Math.trunc(num(q.get('page'), 1)) || 1);
  // PostgREST `or()` syntax characters are stripped so a search can never
  // change the shape of the filter.
  const search = str(q.get('q') || '').replace(/[(),*\\%:."']/g, '').slice(0, 64);
  const status = ['used', 'unused', 'expired', 'blocked'].includes(q.get('status')) ? q.get('status') : '';
  return { per, page: pageNo, search, status };
}

async function keysList(res, user, q) {
  const { per, page: pageNo, search, status } = listParams(q);
  let query = db().from('keys_code').select('*', { count: 'exact' });
  if (!user.isOwner) query = query.eq('registrator', user.username);
  if (search) {
    query = query.or(`user_key.ilike.*${search}*,registrator.ilike.*${search}*,game.ilike.*${search}*`);
  }
  if (status === 'blocked') query = query.neq('status', 1);
  else if (status === 'unused') query = query.is('expired_date', null);
  else if (status === 'used') query = query.gt('expired_date', nowIso());
  else if (status === 'expired') query = query.lt('expired_date', nowIso());
  const start = (pageNo - 1) * per;
  query = query.order('id_keys', { ascending: false }).range(start, start + per - 1);
  const { data, count, error } = await query;
  if (error) {
    console.error('[anoymundo] keys list failed:', error.message);
    return sendJson(res, { ok: false, error: 'Could not load keys. Please try again.' }, 500);
  }
  const now = Date.now();
  const rows = (data || []).map((r) => {
    const expiry = r.expired_date ? new Date(r.expired_date).getTime() : null;
    let state = 'unused';
    if (Number(r.status) !== 1) state = 'blocked';
    else if (expiry && expiry <= now) state = 'expired';
    else if (expiry) state = 'active';
    return {
      id: r.id_keys,
      game: r.game,
      user_key: r.user_key,
      duration: durationLabel(r.duration),
      expires: r.expired_date ? humanDate(r.expired_date) : '',
      // "12 Dec, 14:30" (IST) for the phone list.
      expires_short: r.expired_date ? shortDate(r.expired_date) : '',
      // Epoch ms + relative label ("Ends in 6h") for the redesigned rows.
      expiry_ts: expiry,
      relative: r.expired_date ? relativeUntil(r.expired_date) : '',
      created: r.created_at ? humanDate(r.created_at) : '',
      max_devices: Number(r.max_devices || 1),
      devices: deviceList(r.devices).length,
      state,
      registrator: r.registrator,
    };
  });
  const total = count ?? rows.length;
  const payload = { ok: true, rows, total, page: pageNo, per, pages: Math.max(1, Math.ceil(total / per)) };
  // Tab counts (PRD §7.2): only when asked, so search keystrokes stay cheap.
  if (q.get('counts') === '1') {
    const nowIso2 = nowIso();
    const [all, used, unusedC, expiredC, blockedC] = await Promise.all([
      countKeys(user),
      countKeys(user, (qq) => qq.gt('expired_date', nowIso2)),
      countKeys(user, (qq) => qq.is('expired_date', null)),
      countKeys(user, (qq) => qq.lt('expired_date', nowIso2)),
      countKeys(user, (qq) => qq.neq('status', 1)),
    ]);
    payload.counts = { all, used, unused: unusedC, expired: expiredC, blocked: blockedC };
  }
  return sendJson(res, payload);
}

// ---------------------------------------------------------------------------
// Page data builders
// ---------------------------------------------------------------------------
async function countKeys(user, apply = (q) => q) {
  let query = db().from('keys_code').select('id_keys', { count: 'exact', head: true });
  if (!user.isOwner) query = query.eq('registrator', user.username);
  const { count, error } = await apply(query);
  if (error) throw new Error(error.message);
  return count || 0;
}

async function dashboardData(user) {
  const now = nowIso();
  const soon = new Date(Date.now() + 24 * 3600_000).toISOString();
  const usersQuery = user.isOwner
    ? db().from('users').select('id_users', { count: 'exact', head: true })
    : db().from('users').select('id_users', { count: 'exact', head: true }).eq('uplink', user.username);
  // Home "Ending soon": up to 3 working keys that run out in the next 24 h.
  let soonQuery = db().from('keys_code')
    .select('user_key, duration, devices, max_devices, expired_date')
    .eq('status', 1).gt('expired_date', now).lte('expired_date', soon)
    .order('expired_date', { ascending: true }).limit(3);
  if (!user.isOwner) soonQuery = soonQuery.eq('registrator', user.username);
  const [total, unused, active, expired, usersRes, soonRes] = await Promise.all([
    countKeys(user),
    countKeys(user, (q) => q.is('expired_date', null)),
    countKeys(user, (q) => q.gt('expired_date', now)),
    countKeys(user, (q) => q.lt('expired_date', now)),
    usersQuery,
    soonQuery,
  ]);
  const endingSoon = (soonRes.data || []).map((r) => ({
    user_key: r.user_key,
    duration: durationLabel(r.duration),
    devices: deviceList(r.devices).length,
    max_devices: Number(r.max_devices || 1),
    relative: relativeUntil(r.expired_date),
  }));
  const share = (n) => (total ? Math.round((Number(n) / total) * 100) : 0);
  return {
    stats: {
      keys: total,
      active,
      inactive: unused,
      expired,
      users: usersRes.count || 0,
      expiryFormatted: user.expiration_date ? longDate(user.expiration_date) : '',
      pctActive: share(active),
      pctExpired: share(expired),
      pctUnused: share(unused),
    },
    endingSoon,
  };
}

function keyFormData(key) {
  const devices = deviceList(key.devices);
  return {
    key: {
      ...key,
      deviceTotal: devices.length,
      deviceRows: Math.min(8, Math.max(2, devices.length)),
      durationLabel: durationLabel(key.duration),
      expiresLabel: key.expired_date ? humanDate(key.expired_date) : '',
    },
    form: {
      game: key.game, user_key: key.user_key, duration: key.duration,
      max_devices: key.max_devices, registrator: key.registrator,
      expired_date: key.expired_date ? sqlDateTime(key.expired_date) : '',
      devices: devices.join('\n'),
    },
    selects: {
      status: buildSelect('status', 'status', { 1: 'Active', 0: 'Banned' }, Number(key.status) === 1 ? 1 : 0),
      game: buildSelect('game', 'game', config.games, key.game),
    },
  };
}

/**
 * Next library version (2.3.6): one decimal place, 0.1 steps - 1.8 -> 1.9 ->
 * 2.0 (never 1.10). An older two-digit value moves to the next tenth
 * (1.27 -> 1.3). Anything else keeps the old "last number + 1" rule.
 * Kept identical to bump() in views/lib.hbs.
 */
export function bumpVersion(value) {
  const v = String(value || '').trim();
  const d = v.match(/^(\d+)\.(\d+)$/);
  if (d) {
    const tenths = Number(d[1]) * 10 + Number(d[2][0]) + 1;
    return `${Math.floor(tenths / 10)}.${tenths % 10}`;
  }
  if (/^\d+$/.test(v)) return `${v}.1`;
  const m = v.match(/^(.*?)(\d+)$/);
  return m ? `${m[1]}${Number(m[2]) + 1}` : '0.1';
}

function serverData(settings) {
  const release = settings.release || null;
  return {
    onoff: settings.onoff,
    maintenanceEtaLabel: settings.onoff?.expected_end_at ? humanDate(settings.onoff.expected_end_at) : '',
    maintenanceEtaInput: settings.onoff?.expected_end_at ? sqlDateTime(settings.onoff.expected_end_at).replace(' ', 'T').slice(0,16) : '',
    ftext: settings.ftext,
    feature: settings.feature,
    server: settings.modname,
    credit: settings.credit,
    lib: settings.lib ? { ...settings.lib, currentTime: sqlDateTime() } : {},
    release,
    currentVersion: release?.version || '',
    suggestedVersion: release ? bumpVersion(release.version) : '0.1',
  };
}

// ---------------------------------------------------------------------------
// Action handlers
// ---------------------------------------------------------------------------
async function doLogin(req, res, body) {
  const username = str(body.username);
  const password = str(body.password);
  const remember = !!body.stay_log;
  const ip = getClientIp(req);
  const errors = {};
  if (await tooManyAttempts(username, ip)) {
    return fail(req, res, '/login', 'Too many sign-in attempts. Wait 10 minutes and try again.', { password: 'Temporarily locked.' }, { username });
  }
  if (!alnum(username, 3, 25)) errors.username = 'Enter a valid username (letters and numbers only).';
  if (password.length < 6 || password.length > 45) errors.password = 'Password must be 6-45 characters.';
  if (Object.keys(errors).length) {
    await logAttempt(username, ip, false);
    return fail(req, res, '/login', 'Please check the form.', errors, { username });
  }
  const auth = await authenticate(username, password);
  if (!auth.ok) {
    await logAttempt(username, ip, false);
    return fail(req, res, '/login', auth.reason, { password: auth.reason }, { username });
  }
  await logAttempt(username, ip, true);
  setSession(res, auth.user, remember);
  return redirect(res, '/dashboard', { msgSuccess: `Welcome back, ${displayName(auth.user)}.` });
}

async function doRegister(req, res, body) {
  const email = str(body.email);
  const username = str(body.username);
  const fullname = str(body.fullname);
  const password = str(body.password);
  const password2 = str(body.password2);
  const referral = str(body.referral);
  const old = { email, username, fullname, referral };
  const errors = {};
  if (email.length < 5 || email.length > 40 || !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) errors.email = 'Enter a valid email address.';
  if (!alnum(username, 4, 25)) errors.username = 'Username must be 4-25 alphanumeric characters.';
  else {
    const exists = await getUserByUsername(username);
    if (exists) errors.username = 'That username is taken.';
  }
  if (!/^[A-Za-z][A-Za-z ]{1,39}$/.test(fullname)) errors.fullname = 'Enter your name (letters and spaces, 2-40).';
  if (password.length < 6 || password.length > 45) errors.password = 'Password must be 6-45 characters.';
  else {
    const issue = passwordIssue(password, username);
    if (issue) errors.password = issue;
  }
  if (password !== password2) errors.password2 = 'Passwords do not match.';
  if (!alnum(referral, 4, 25)) errors.referral = 'Enter a valid referral code.';

  let code = null;
  if (!errors.referral) {
    let { data, error } = await db().from('referral_code').select('*').eq('code', codeHash(referral.toUpperCase())).maybeSingle();
    if (!error && !data && referral.toUpperCase() !== referral) {
      ({ data, error } = await db().from('referral_code').select('*').eq('code', codeHash(referral)).maybeSingle());
    }
    if (error || !data || data.revoked_at) errors.referral = 'That referral code is not valid.';
    else if (data.used_by) errors.referral = 'This referral code has already been used.';
    else if (data.acc_expiration && new Date(data.acc_expiration).getTime() <= Date.now()) errors.referral = 'This referral code has expired.';
    else if (Number(data.level) === 1 && (data.owner_channel !== 'kenny' || !data.invite_expires_at || new Date(data.invite_expires_at).getTime() <= Date.now())) {
      errors.referral = 'This owner referral has expired or is invalid.';
    } else if (![1, 2, 3].includes(Number(data.level)) || Number(data.set_saldo) < 0 || Number(data.set_saldo) > 99999) {
      errors.referral = 'This referral code is not valid. Ask your admin for a new one.';
    } else code = data;
  }
  if (Object.keys(errors).length) return fail(req, res, '/register', 'Please check the form.', errors, old);

  const result = await registerFromReferral(code, {
    email, username, fullname, password: hashPassword(password), user_ip: getClientIp(req),
  });
  if (!result?.ok) return fail(req, res, '/register', result?.message || 'Could not create the account. Please try again.', { referral: result?.message || 'Unavailable.' }, old);
  return redirect(res, '/login', { msgSuccess: 'Account created. Please sign in.' });
}

async function doGenerate(req, res, body, user) {
  // The custom toggle posts custom=1 (custominput=custom from older pages).
  const custom = str(body.custom) === '1' || str(body.custominput) === 'custom';
  const customKey = custom ? str(body.custom_key ?? body.cuslicense) : '';
  const submittedId = str(body.request_id);
  const orderRef = /^[A-Za-z0-9_-]{8,80}$/.test(submittedId) ? submittedId : '';
  const rejectOrder = (message, errors, old, confirmed) => redirect(res, '/keys/generate', {
    msgDanger: message, errors, old, order_ref: orderRef,
    order_outcome: confirmed ? 'rejected' : 'unknown',
  });
  // A custom key is always exactly one key. The quantity control is hidden in
  // that mode, so never derive a count from a missing/disabled field.
  const count = custom ? 1 : Math.trunc(num(body.count, 1));
  const old = {
    game: str(body.game) || 'PUBG', max_devices: body.max_devices, duration: body.duration,
    count: String(count), custom: custom ? '1' : '', custom_key: customKey,
  };
  if (custom && !customKey) {
    return rejectOrder('Enter the custom key.', { custom_key: 'Required.' }, old, true);
  }
  // Panel custom keys are the whole key (HELLO), no USER-7D- prefix.
  const result = await createKeysForUser(user, {
    game: body.game, duration: body.duration, max_devices: body.max_devices,
    count, custom_key: customKey, full_custom: custom, request_id: body.request_id,
  });
  if (!result.ok) {
    const errors = result.errors || {};
    if (result.code === 'insufficient_balance') {
      return rejectOrder(
        `Not enough balance. This order needs ${inr(result.required || result.price)}; you have ${inr(result.available ?? 0)}.`,
        errors, old, true);
    }
    const first = Object.values(errors)[0];
    const message = result.code === 'invalid_request' && first ? first : result.message;
    const confirmedRejection = ['invalid_request', 'account_inactive', 'account_expired', 'key_exists'].includes(result.code);
    return rejectOrder(message, errors, old, confirmedRejection);
  }
  const n = result.licenses.length;
  const charged = result.unlimited ? 'No charge (unlimited balance).' : `Charged ${inr(result.price)}.`;
  return redirect(res, '/keys/generate', {
    msgSuccess: `Created ${n} key${n === 1 ? '' : 's'}. ${charged}`,
    order_ref: orderRef, order_outcome: 'confirmed',
    user_key: result.licenses.join('\n'), game: result.game,
    duration: String(result.duration), max_devices: String(result.max_devices),
    // The clock starts at the first sign-in (unchanged); this is a preview in IST.
    created_label: humanDate(new Date()),
    expires_if_now: humanDate(new Date(Date.now() + Number(result.duration || 0) * 3600_000)),
  });
}

async function doKeyEdit(req, res, body, user) {
  const id = num(body.id_keys, 0);
  const key = id ? await getKeyById(id) : null;
  if (!key) return fail(req, res, '/keys', 'The user key no longer exists.');
  if (!user.isOwner && key.registrator !== user.username) return fail(req, res, '/keys', 'Restricted to this user key.');
  const errors = {};
  let patch = {};
  if (user.isOwner) {
    const game = str(body.game);
    const userKey = normalizeKey(body.user_key);
    const duration = num(body.duration, 0);
    const maxDevices = num(body.max_devices, 0);
    const status = num(body.status, 1);
    const registrator = str(body.registrator) || key.registrator;
    if (!config.games[game]) errors.game = 'Invalid game.';
    if (!/^[A-Z0-9_-]{4,64}$/.test(userKey)) errors.user_key = 'Use 4-64 characters: A-Z, 0-9, - or _.';
    else if (userKey !== key.user_key && (await getKeyByUserKey(userKey))) errors.user_key = 'That key already exists.';
    if (!Number.isInteger(duration) || duration < 1 || duration > 100000) errors.duration = 'Invalid duration.';
    if (!Number.isInteger(maxDevices) || maxDevices < 1 || maxDevices > 100) errors.max_devices = 'Devices must be 1-100.';
    if (![0, 1].includes(status)) errors.status = 'Invalid status.';
    const expiredDate = str(body.expired_date) ? parseDateInput(body.expired_date) : null;
    if (str(body.expired_date) && !expiredDate) errors.expired_date = 'Invalid expired date.';
    if (Object.keys(errors).length) return fail(req, res, back(req, '/keys'), 'Please fix the highlighted fields.', errors);
    patch = {
      game, user_key: userKey, duration, max_devices: maxDevices, status, registrator,
      expired_date: expiredDate, devices: buildDevices(body.devices, maxDevices) || null,
      updated_at: nowIso(),
    };
  } else {
    const status = num(body.status, 1);
    if (![0, 1].includes(status)) errors.status = 'Invalid status.';
    if (Object.keys(errors).length) return fail(req, res, back(req, '/keys'), 'Please fix the highlighted fields.', errors);
    patch = { status, updated_at: nowIso() };
  }
  const { error } = await db().from('keys_code').update(patch).eq('id_keys', id);
  if (error) {
    console.error('[anoymundo] key update failed:', error.message);
    return fail(req, res, back(req, '/keys'), 'Could not save this key. Nothing was changed.');
  }
  return redirect(res, back(req, '/keys'), { msgSuccess: 'Key updated.' });
}

async function doSettings(req, res, body, user, targetUrl) {
  if (body.password_form) {
    const current = str(body.current);
    const password = str(body.password);
    const password2 = str(body.password2);
    const errors = {};
    if (!verifyPassword(current, user.password)) errors.current = 'Wrong current password.';
    if (current === password) errors.password = 'Nothing to change.';
    if (password.length < 6 || password.length > 45) errors.password = 'Password must be 6-45 characters.';
    else {
      const issue = passwordIssue(password, user.username);
      if (issue) errors.password = issue;
    }
    if (password !== password2) errors.password2 = 'Passwords do not match.';
    if (Object.keys(errors).length) return fail(req, res, targetUrl, 'Please check the form.', errors);
    const { error } = await db().from('users')
      .update({ password: hashPassword(password), updated_at: nowIso() }).eq('id_users', user.id_users);
    if (error) return fail(req, res, targetUrl, 'Could not save the new password. Please try again.');
    // Refresh this session so the new password does not immediately sign the
    // user out; every *other* session for this account is now invalid.
    const { data: refreshed } = await db().from('users').select('*')
      .eq('id_users', user.id_users).maybeSingle();
    if (refreshed) setSession(res, refreshed, !!user.session?.remember);
    return redirect(res, targetUrl, { msgSuccess: 'Password updated. Other sessions are now signed out.' });
  }
  if (body.fullname_form) {
    const fullname = str(body.fullname);
    const errors = {};
    if (fullname === user.fullname) errors.fullname = 'Nothing to change.';
    if (!/^[A-Za-z ]{4,155}$/.test(fullname)) errors.fullname = 'Only alphabetical characters and spaces (4-155).';
    if (Object.keys(errors).length) return fail(req, res, targetUrl, 'Please check the form.', errors);
    const { error } = await db().from('users').update({ fullname, updated_at: nowIso() }).eq('id_users', user.id_users);
    if (error) return fail(req, res, targetUrl, 'Could not save your details. Please try again.');
    return redirect(res, targetUrl, { msgSuccess: 'Profile updated.' });
  }
  return redirect(res, targetUrl, { msgWarning: 'Unknown action.' });
}

async function doServer(req, res, body, user) {
  const targetUrl = '/server';
  const write = async (table, patch, label) => {
    const { error } = await db().from(table).update(patch).eq('id', 1);
    if (error) {
      console.error(`[anoymundo] ${table} update failed:`, error.message);
      return redirect(res, targetUrl, { msgDanger: 'Could not save this change. Please try again.' });
    }
    return redirect(res, targetUrl, { msgSuccess: label });
  };

  if (body.modname_form && user.isAdmin) {
    const modname = str(body.modname).slice(0, 100);
    if (!modname) return fail(req, res, targetUrl, 'Mod name cannot be empty.');
    if (!/^[A-Za-z0-9 ._-]{1,100}$/.test(modname)) return fail(req, res, targetUrl, 'Use letters, numbers, spaces, . _ or -.');
    return write('modname', { modname }, 'Mod name updated.');
  }
  if (body.status_form && user.isAdmin) {
    const status = body.radios === 'on' ? 'on' : 'off';
    const myinput = str(body.myInput).slice(0, 500);
    const patch = { status, myinput };
    if (Object.prototype.hasOwnProperty.call(body, 'maintenance_eta')) {
      const raw = str(body.maintenance_eta);
      const eta = raw ? parseIstDateTime(raw) : null;
      if (raw && !eta) return fail(req, res, targetUrl, 'Enter a valid expected completion time.');
      patch.expected_end_at = eta;
    }
    const { data, error } = await db().from('onoff').update(patch).eq('id',1).select('id').maybeSingle();
    if (error || !data) return redirect(res, targetUrl, { msgDanger: 'Maintenance change was not confirmed. Check current settings before retrying.' });
    return redirect(res, targetUrl, { msgSuccess: 'Maintenance settings updated.' });
  }
  // The hidden marker is always posted. A checkbox that is OFF is simply
  // absent from the body, so testing for `_ftextr` alone used to make it
  // impossible to switch the mod status back. That is the bug fixed here.
  if (body.floating_form && user.isAdmin) {
    const myinput = str(body._ftext).slice(0, 100);
    if (!myinput) return fail(req, res, targetUrl, 'Floating text cannot be empty.');
    const status = body._ftextr === 'Safe' ? 'Safe' : 'Anti-Cheat is High..!!';
    return write('_ftext', { _ftext: myinput, _status: status }, `Mod status set to ${status === 'Safe' ? 'Safe' : 'High risk'}.`);
  }
  if (body.password_form || body.fullname_form) return doSettings(req, res, body, user, targetUrl);
  return redirect(res, targetUrl, { msgWarning: 'Unknown action. Nothing was changed.' });
}

async function doReferral(req, res, body, user) {
  const targetUrl = '/admin/create-referral';
  if (!user.isAdmin) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
  const setSaldo = Math.trunc(num(body.set_saldo, -1));
  const days = num(body.accExpire, 0);
  const level = Number(body.accLevel);
  const errors = {};
  if (!Number.isSafeInteger(setSaldo) || setSaldo < 0 || setSaldo > 99999) errors.set_saldo = 'Enter a balance between 0 and 99999.';
  if (!config.accExpire[days]) errors.accExpire = 'Choose how long the account lasts.';
  if (![2, 3].includes(level)) errors.accLevel = 'Choose Admin or Reseller.';
  // Only the Owner can hand out Admin accounts.
  if (!errors.accLevel && level === 2 && !user.isOwner) errors.accLevel = 'Only the Owner can create Admin accounts.';
  if (Object.keys(errors).length) return fail(req, res, targetUrl, 'Please fix the highlighted fields.', errors);

  // Balance given away with a code comes out of the creator's own balance
  // (the Owner's balance is unlimited). Debit first, conditionally, so two
  // tabs cannot spend the same balance twice.
  let debited = false;
  if (!isUnlimited(user) && setSaldo > 0) {
    const { data: fresh } = await db().from('users').select('saldo').eq('id_users', user.id_users).maybeSingle();
    const before = Number(fresh?.saldo || 0);
    if (before < setSaldo) {
      return fail(req, res, targetUrl, `Not enough balance. You have ${inr(before)}.`, { set_saldo: 'More than your balance.' });
    }
    const { data: rows, error } = await db().from('users')
      .update({ saldo: before - setSaldo, updated_at: nowIso() })
      .eq('id_users', user.id_users).eq('saldo', before).select('id_users');
    if (error || !rows?.length) return fail(req, res, targetUrl, 'Your balance just changed. Please try again.');
    debited = true;
  }

  const code = randomCode(7);
  const { error } = await db().from('referral_code').insert({
    code: codeHash(code), referral: code, level: Math.max(2, Math.min(3, level)),
    set_saldo: Math.max(0, setSaldo), used_by: '', created_by: user.username,
    acc_expiration: new Date(Date.now() + days * 86400_000).toISOString(),
    created_at: nowIso(), updated_at: nowIso(),
  });
  if (error) {
    console.error('[anoymundo] referral insert failed');
    if (debited) {
      const { data: now } = await db().from('users').select('saldo').eq('id_users', user.id_users).maybeSingle();
      await db().from('users').update({ saldo: Number(now?.saldo || 0) + setSaldo, updated_at: nowIso() }).eq('id_users', user.id_users);
    }
    return fail(req, res, targetUrl, 'Could not create the referral code. Nothing was charged.');
  }
  return redirect(res, targetUrl, { msgSuccess: `Referral code created: ${code}` });
}

async function doUserEdit(req, res, body, user) {
  const id = num(body.user_id, 0);
  const targetUrl = `/admin/user/${id}`;
  const target = id ? await db().from('users').select('*').eq('id_users', id).maybeSingle() : null;
  if (!target?.data) return fail(req, res, '/admin/manage-users', 'User no longer exists.');
  // The Owner row is never editable from the user manager, and no account can
  // be promoted to Owner. There are exactly two fixed Owner slots, enforced again in SQL.
  if (String(target.data.username) === config.ownerUsername || Number(target.data.level) === 1) {
    return fail(req, res, '/admin/manage-users', 'The Owner account cannot be changed here.');
  }
  const username = str(body.username);
  const fullname = str(body.fullname);
  const level = num(body.level, 0);
  const status = num(body.status, 0);
  const saldo = num(body.saldo, 0);
  const uplink = str(body.uplink);
  const expiration = parseDateInput(body.expiration);
  const errors = {};
  if (!alnum(username, 4, 25)) errors.username = 'Use 4-25 letters or numbers.';
  else if (username.toLowerCase() !== String(target.data.username).toLowerCase() && (await getUserByUsername(username))) errors.username = 'That username is taken.';
  if (fullname && !/^[A-Za-z ]{4,155}$/.test(fullname)) errors.fullname = 'Only alphabetical characters and spaces.';
  if (level === 1 || !config.accLevel[level]) errors.level = 'Choose Admin or Reseller.';
  if (![1, 2, 3].includes(status)) errors.status = 'Invalid status.';
  if (!Number.isSafeInteger(saldo) || saldo < 0 || saldo > 999999999) errors.saldo = 'Invalid balance.';
  const uplinkUser = await getUserByUsername(uplink);
  if (!uplinkUser) errors.uplink = 'Uplink not registered anymore.';
  if (str(body.expiration) && !expiration) errors.expiration = 'Invalid expiration date.';
  if (Object.keys(errors).length) return fail(req, res, targetUrl, 'Please fix the highlighted fields.', errors);
  const { error } = await db().from('users').update({
    username, fullname, level, status, saldo: Math.max(0, saldo), uplink,
    expiration_date: expiration, updated_at: nowIso(),
  }).eq('id_users', id);
  if (error) {
    console.error('[anoymundo] user update failed:', error.message);
    return fail(req, res, targetUrl, 'Could not save this user. Nothing was changed.');
  }
  // Keys belong to a username; keep them attached when the user is renamed.
  if (username !== target.data.username) {
    await db().from('keys_code').update({ registrator: username }).eq('registrator', target.data.username);
    await db().from('users').update({ uplink: username }).eq('uplink', target.data.username);
  }
  return redirect(res, targetUrl, { msgSuccess: `Saved ${username}.` });
}

// ---------------------------------------------------------------------------
// One consistent, in-panel error surface. A Vercel timeout, a database hiccup
// or any unexpected exception must never show a raw stack trace, never strand
// the user outside the panel, and never claim an action succeeded.
// ---------------------------------------------------------------------------
/**
 * Legacy GET endpoints that change data. Modern browsers tell us the request
 * context (Sec-Fetch-Site); Origin/Referer covers older ones. CLI/API callers
 * send neither header and keep working. A cross-site page can no longer delete
 * or reset keys just by getting a signed-in user to load an image or a link.
 */
const MUTATING_GET = new Set([
  '/keys/reset', '/keys/resetall', '/keys/deleteexp', '/keys/deleteunused',
]);

function isMutatingGet(lp) {
  return MUTATING_GET.has(lp) || lp.startsWith('/admin/user/delete/');
}

function sameOriginMutation(req) {
  const h = req.headers || {};
  const fetchSite = String(h['sec-fetch-site'] || '').toLowerCase();
  if (fetchSite === 'same-origin') return true; // set by the browser, cannot be forged by a page
  if (fetchSite && fetchSite !== 'none') return false;
  // Origin is "null" for some privacy modes; fall back to the Referer then.
  const origin = String(h.origin || '');
  const source = origin && origin !== 'null' ? origin : String(h.referer || '');
  if (!source) return true; // non-browser clients
  let sourceHost;
  try { sourceHost = new URL(source).host; } catch { return false; }
  const allowed = new Set();
  for (const raw of [h['x-forwarded-host'], h.host, config.baseUrl]) {
    if (!raw) continue;
    try { allowed.add(new URL(/^https?:/.test(String(raw)) ? String(raw) : `https://${raw}`).host); }
    catch { /* ignore malformed host */ }
  }
  return allowed.has(sourceHost);
}

/** Standalone page for errors / 404, same look as the rest of the panel. */
function plainPage(title, message, detail = '', status = 200) {
  return `<!doctype html><html lang="en"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1, viewport-fit=cover">
<meta name="theme-color" content="#000000"><meta name="color-scheme" content="dark">
<link rel="icon" href="/favicon.svg" type="image/svg+xml">
<title>${escapeHtml(title)} · ${escapeHtml(config.brand)}</title>
<link rel="stylesheet" href="/assets/css/ui.css"></head>
<body class="auth"><main class="auth-shell"><div class="auth-panel center fade-in" data-status="${status}">
<div class="auth-card">
<div class="tile tile-lg ${status >= 500 ? 'red' : status >= 400 ? 'orange' : ''}">${iconSvg(status >= 500 ? 'triangle-alert' : status === 404 ? 'search' : 'info')}</div>
<h1 class="auth-title">${escapeHtml(title)}</h1>
<p class="lead">${escapeHtml(message)}</p>
${detail ? `<p class="hint mono">${escapeHtml(detail)}</p>` : ''}
<a href="/dashboard" class="btn btn-primary btn-block" style="margin-top:18px">${iconSvg('layout-dashboard')}Back to Home</a>
</div>
</div></main></body></html>`;
}

function errorPage(title, message, ref) {
  return plainPage(title, message, `Reference ${ref}`, 500);
}

function isJsonRoute(p, method, req) {
  const lp = p.toLowerCase();
  const accept = String(req.headers?.accept || '');
  const contentType = String(req.headers?.['content-type'] || '');
  return lp.startsWith('/api/') || lp === '/connect' || lp === '/health' || lp === '/keys/order-status' ||
    ((lp === '/lib' || lp === '/app-update') && method === 'POST') || lp === '/app-update/latest-build' ||
    lp.startsWith('/keys/reset') || lp === '/keys/ban' || lp === '/keys/api' ||
    contentType.includes('application/json') || accept.includes('application/json');
}

function handleFailure(req, res, p, method, error) {
  const ref = String(res.getHeader?.('X-Request-Id') || crypto.randomBytes(8).toString('hex'));
  console.error(`[anoymundo] ${ref} request failed on ${p}:`, error?.stack || error);
  if (res.headersSent) return res.end();
  const write = method !== 'GET' && method !== 'HEAD' || isMutatingGet(p.toLowerCase());
  const generic = write
    ? 'The operation was not confirmed. Check the current state before retrying.'
    : 'Could not load this information. Please try again.';
  if (isJsonRoute(p, method, req)) {
    return sendJson(res, { ok: false, status: false, error: generic, ref }, 500);
  }
  if (method === 'POST') {
    const target = (p === '/login' || p === '/register') ? p : back(req, '/dashboard');
    return redirect(res, target, { msgDanger: `${generic} (Ref ${ref})` });
  }
  return sendHtml(res, errorPage('Something went wrong', generic, ref), 500);
}


// ---------------------------------------------------------------------------
// Main dispatch
// ---------------------------------------------------------------------------
export async function handle(req, res) {
  // Declared outside the try so the failure handler can always use them.
  let p = '/';
  const method = String(req.method || 'GET').toUpperCase();
  serverTiming(req, res);
  // A request that can change data drops the cached signed-in users first and
  // again when done, so it and the page after it read fresh rows (auth.mjs).
  // /connect only touches licence keys, never users, so it keeps the cache.
  const mutating = method !== 'GET' && method !== 'HEAD'
    && !/^\/(api\/)?connect\/?$/i.test(String(req.url || '').split('?')[0]);
  if (mutating) {
    forgetAllSessions();
    res.once?.('finish', forgetAllSessions);
  }
  try {
    const url = requestUrl(req);
    const q = url.searchParams;
    p = pathOf(req);
    const lp = p.toLowerCase();
    const body = method === 'POST' || method === 'PUT' || method === 'PATCH' ? await parseBody(req) : {};

    // State-changing requests from a browser must originate from the panel
    // itself (session cookies are SameSite=Lax; this is the second layer).
    const machineRoute = lp === '/connect' || lp === '/api/connect' || lp.startsWith('/api/');
    if (!machineRoute && (method === 'POST' || (method === 'GET' && isMutatingGet(lp))) && !sameOriginMutation(req)) {
      if (method === 'POST' && (lp === '/login' || lp === '/register')) {
        return redirect(res, lp, { msgDanger: 'Please submit the form from this site.' });
      }
      return sendJson(res, {
        ok: false, status: false, code: 'cross_site_blocked',
        error: 'This action must be started from the panel. Nothing was changed.',
      }, 403);
    }

    // --------------------------- public endpoints ---------------------------
    if (lp === '/api/health' || lp === '/health') return await handleHealth(res, q.get('rpc') === '1');
    const libraryRoute = lp.startsWith('/api/lib/') || ['/version.txt', '/api/version', '/lib/version.txt',
      '/xlox.zip', '/lib.zip', '/onlinelib/lib.so', '/lib.so', '/download/lib.so'].includes(lp);
    if ((libraryRoute || lp === '/api/app/update') && !publicChannel(q)) {
      return sendJson(res, { ok: false, error: 'Unknown release channel.' }, 400);
    }
    if (lp === '/api/lib/version' || lp === '/version.txt' || lp === '/api/version' || lp === '/lib/version.txt') {
      return await handleLibVersion(res, publicChannel(q));
    }
    if (lp === '/api/lib/download' || lp === '/xlox.zip' || lp === '/lib.zip' ||
        lp === '/onlinelib/lib.so' || lp === '/lib.so' || lp === '/download/lib.so') {
      return await handleLibDownload(req, res, publicChannel(q));
    }
    if (lp === '/api/lib/info') return await handleLibInfo(res, publicChannel(q));
    if (lp === '/api/lib/manifest') return await handleLibManifest(res, publicChannel(q));
    // The Android app's own update (APK), checked on the splash screen.
    if (lp === '/api/service-status') {
      if (method !== 'GET') return sendJson(res, { ok: false, error: 'Method not allowed.' }, 405);
      const { data, error } = await db().from('onoff').select('status,myinput,expected_end_at').eq('id',1).maybeSingle();
      if (error || !data || !['on','off'].includes(data.status)) {
        return sendJson(res, { ok: false, error: 'Service status unavailable.' }, 503);
      }
      return sendJson(res, { ok: true, maintenance: data.status === 'on',
        message: data.status === 'on' ? (data.myinput || 'Server is under maintenance.') : '',
        expected_end_at: data.status === 'on' ? (data.expected_end_at || null) : null,
        expected_end_label: data.status === 'on' && data.expected_end_at ? humanDate(data.expected_end_at) : '' });
    }
    if (lp === '/api/app/update') return await handleAppUpdateCheck(res, q);
    if (lp === '/favicon.ico') { res.statusCode = 301; res.setHeader('Location', '/favicon.svg'); return res.end(); }
    if (lp === '/connect' || lp === '/api/connect') {
      if (method === 'POST') return await handleConnect(req, res, body);
      // Some loaders (and deployment checks) use a query-string GET instead
      // of a form POST. Same validation, same JSON contract.
      if (q.has('game') && q.has('user_key') && q.has('serial')) {
        return await handleConnect(req, res, {
          game: q.get('game'), user_key: q.get('user_key'), serial: q.get('serial'),
        });
      }
      return await handleConnectInfo(res);
    }

    // ------------------------------ auth pages ------------------------------
    if (p === '/' || lp === '/login') {
      const existing = await currentUser(req);
      if (existing) return redirect(res, '/dashboard');
      if (method === 'POST') return await doLogin(req, res, body);
      return page(req, res, 'login', { title: 'Login', clientIp: getClientIp(req) });
    }
    if (lp === '/register') {
      const existing = await currentUser(req);
      if (existing) return redirect(res, '/dashboard');
      if (method === 'POST') return await doRegister(req, res, body);
      return page(req, res, 'register', { title: 'Register', clientIp: getClientIp(req) });
    }
    if (lp === '/logout') {
      forgetSession(req);
      clearSession(res);
      return redirect(res, '/login', { msgSuccess: 'You have been signed out.' });
    }

    // Everything below requires a valid session.
    const user = await guard(req, res);
    if (!user) return;

    // ------------------------------ dashboard ------------------------------
    if (lp === '/dashboard' || lp === '/dbg') {
      const { stats, endingSoon } = await dashboardData(user);
      return page(req, res, 'dashboard', { user, title: 'Home', stats, endingSoon, unlimited: isUnlimited(user) });
    }

    // -------------------------------- manage -------------------------------
    // One screen listing the admin areas, role-gated exactly like the old
    // drawer links (PRD §6/§7.4). Resellers have no manage items.
    if (lp === '/manage') {
      if (!user.isAdmin) return redirect(res, '/dashboard');
      const usersQuery = user.isOwner
        ? db().from('users').select('id_users', { count: 'exact', head: true })
        : db().from('users').select('id_users', { count: 'exact', head: true }).eq('uplink', user.username);
      const usersRes = await usersQuery;
      // Real Owner manages both release channels; delegate Owners manage their own.
      const manageChannels = isRealOwner(user) ? managedChannels(user) : [ownerChannel(user) || 'anoy'];
      return page(req, res, 'manage', { user, title: 'Manage', manageUsers: usersRes.count || 0, manageChannels });
    }

    // --------------------------------- keys ---------------------------------
    if (lp === '/keys') {
      return page(req, res, 'keys_list', { user, title: 'Keys', keyTotal: await countKeys(user) });
    }
    if (lp === '/keys/api') return await keysList(res, user, q);
    if (lp === '/keys/order-status') {
      if (method !== 'GET') return sendJson(res, { ok: false, error: 'Method not allowed.' }, 405);
      const requestId = str(q.get('request_id'));
      if (!/^[A-Za-z0-9_-]{8,80}$/.test(requestId)) return sendJson(res, { ok: false, error: 'Invalid request reference.' }, 400);
      // Only the account that submitted the order can see its outcome.
      // No raw licence keys, prices, or balances are returned.
      let query = db().from('key_orders').select('result').eq('request_id', requestId).eq('user_id', user.id_users).maybeSingle();
      if (typeof query.abortSignal === 'function') query = query.abortSignal(AbortSignal.timeout(8000));
      const { data, error } = await query;
      if (error) return sendJson(res, { ok: false, error: 'Order status unavailable.' }, 503);
      const result = data?.result;
      const state = result?.ok === true ? 'confirmed' : result?.ok === false ? 'rejected' : 'unknown';
      return sendJson(res, { ok: true, state });
    }
    if (lp === '/keys/generate') {
      if (method === 'POST') return await doGenerate(req, res, body, user);
      const unlimited = isUnlimited(user);
      return page(req, res, 'keys_generate', {
        user, title: 'Generate keys', unlimited,
        balanceLow: !unlimited && Number(user.saldo) <= 0,
        form: { max_devices: 1, duration: 24, game: 'PUBG', count: 1 },
        prefixJson: JSON.stringify(Object.fromEntries(Object.keys(config.prices)
          .map((h) => [h, keyPrefix(user.username, h)]))),
        customMin: config.customKeyMin,
        customMax: config.customKeyMax,
        // Duration tiles (PRD §7.3): compact token ("1d"), unit group for the
        // Hours | Days toggle, and the price per device.
        durations: Object.entries(config.durations).map(([h, label]) => ({
          hours: String(h), label, token: config.durationTokens[h] || '',
          short: String(config.durationTokens[h] || label).toLowerCase(),
          unit: Number(h) < 24 ? 'h' : 'd',
          price: inr(config.prices[h]),
        })),
        selects: {
          game: buildSelect('game', 'game', config.games, 'PUBG'),
          duration: buildSelect('duration', 'duration', Object.fromEntries(Object.entries(config.durations)
            .map(([h, label]) => [h, `${label} · ${inr(config.prices[h])} per device`])), 24),
        },
      });
    }
    if (lp === '/keys/edit' && method === 'POST') return await doKeyEdit(req, res, body, user);
    if (lp === '/keys/reset' || lp === '/keys/resetall') {
      const userKey = str(body.userkey ?? q.get('userkey'));
      const key = userKey ? await getKeyByUserKey(userKey) : null;
      // "Not found" and "not yours" look the same so keys cannot be probed.
      if (!key || (!user.isOwner && key.registrator !== user.username)) {
        return sendJson(res, { ok: false, registered: false, keys: userKey, error: 'That key no longer exists.' }, 404);
      }
      const max = Number(key.max_devices || 1);
      if (lp === '/keys/reset') {
        const { error } = await db().from('keys_code').update({ devices: null, updated_at: nowIso() }).eq('id_keys', key.id_keys);
        if (error) return sendJson(res, { ok: false, registered: true, error: 'Could not reset devices. Please try again.' }, 500);
        return sendJson(res, { ok: true, registered: true, keys: key.user_key, reset: true, devices_total: 0, devices_max: max });
      }
      const refund = await deleteKeysWithRefund([key.id_keys], user);
      if (!refund.ok) return sendJson(res, { ok: false, registered: true, keys: key.user_key, deleted: false, error: refund.message }, 500);
      return sendJson(res, {
        ok: true, registered: true, keys: key.user_key, deleted: refund.deleted > 0,
        refunded: refund.refunded, refund_total: refund.refund_total,
        devices_total: 0, devices_max: max,
      });
    }
    // Ban / unban (POST only). Same ownership rule as reset/delete. A banned
    // key is refused at sign in ("USER BLOCKED"); the app signs it out.
    if (lp === '/keys/ban' && method === 'POST') {
      const userKey = str(body.userkey);
      const key = userKey ? await getKeyByUserKey(userKey) : null;
      if (!key || (!user.isOwner && key.registrator !== user.username)) {
        return sendJson(res, { ok: false, error: 'That key no longer exists.' }, 404);
      }
      const ban = str(body.ban) !== '0';
      const { error } = await db().from('keys_code')
        .update({ status: ban ? 0 : 1, updated_at: nowIso() }).eq('id_keys', key.id_keys);
      if (error) return sendJson(res, { ok: false, error: 'Could not save. Please try again.' }, 500);
      return sendJson(res, { ok: true, keys: key.user_key, banned: ban });
    }
    if (lp === '/keys/deleteexp' || lp === '/keys/deleteunused') {
      let query = db().from('keys_code').select('id_keys,expired_date,registrator').limit(500);
      if (!user.isOwner) query = query.eq('registrator', user.username);
      query = lp === '/keys/deleteexp' ? query.lt('expired_date', nowIso()) : query.is('expired_date', null);
      const { data, error } = await query;
      if (error) return redirect(res, '/keys', { msgDanger: 'Could not read keys. Nothing was deleted.' });
      const ids = (data || []).map((row) => row.id_keys);
      const result = await deleteKeysWithRefund(ids, user);
      return redirect(res, '/keys', result.ok ? { msgSuccess: refundMessage(result) } : { msgDanger: refundMessage(result) });
    }
    if (lp === '/keys/download') {
      let query = db().from('keys_code').select('user_key').order('id_keys', { ascending: false }).limit(10000);
      if (!user.isOwner) query = query.eq('registrator', user.username);
      const { data, error } = await query;
      if (error) return redirect(res, '/keys', { msgDanger: 'Could not export keys. Please try again.' });
      const text = (data || []).map((r) => r.user_key).join('\n');
      res.setHeader('Content-Disposition', 'attachment; filename="keys.txt"');
      return sendText(res, text);
    }
    const keyEditMatch = p.match(/^\/keys\/(\d+)$/i);
    if (keyEditMatch) {
      const key = await getKeyById(Number(keyEditMatch[1]));
      if (!key || (!user.isOwner && key.registrator !== user.username)) {
        return redirect(res, '/keys', { msgDanger: 'That key no longer exists.' });
      }
      return page(req, res, 'keys_edit', { user, title: 'Edit key', ...keyFormData(key) });
    }

    // ------------------------------- settings ------------------------------
    if (lp === '/settings') {
      if (method === 'POST') return await doSettings(req, res, body, user, '/settings');
      return page(req, res, 'settings', { user, title: 'Settings', unlimited: isUnlimited(user), form: { fullname: user.fullname || '' } });
    }

    // ---------------------------- server settings --------------------------
    if (lp === '/server') {
      if (!user.isAdmin) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      if (method === 'POST') return await doServer(req, res, body, user);
      const settings = await getSettings();
      return page(req, res, 'server', { user, title: 'Server', ...serverData(settings) });
    }

    // --------------------------------- admin --------------------------------
    if (lp === '/admin/create-referral') {
      if (!user.isAdmin) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      if (method === 'POST') return await doReferral(req, res, body, user);
      let codesQuery = db().from('referral_code').select('*', { count: 'exact' }).is('revoked_at', null).order('id_reff', { ascending: false }).limit(25);
      if (!user.isOwner) codesQuery = codesQuery.eq('created_by', user.username);
      const { data: codes, count, error } = await codesQuery;
      if (error) throw new Error(error.message);
      const levels = user.isOwner ? { 3: 'Reseller', 2: 'Admin' } : { 3: 'Reseller' };
      return page(req, res, 'admin_referral', {
        user, title: 'Referral codes', unlimited: isUnlimited(user),
        codes: (codes || []).map((c) => ({
          ...c,
          canDelete: user.isOwner ? Number(c.level) !== 1 || c.created_by === user.username : Number(c.level) === 3 && c.created_by === user.username,
          levelName: ({ 1: 'Owner', 2: 'Admin', 3: 'Reseller' })[Number(c.level)] || '—',
          expiresLabel: (c.invite_expires_at || c.acc_expiration) ? humanDate(c.invite_expires_at || c.acc_expiration) : '—',
          saldoLabel: Number(c.level) === 1 ? 'Unlimited' : inr(c.set_saldo),
        })),
        totalCodes: count ?? (codes || []).length,
        selects: {
          accExpire: buildSelect('accExpire', 'accExpire', config.accExpire, 30),
          accLevel: buildSelect('accLevel', 'accLevel', levels, 3),
        },
      });
    }
    const referralDeleteMatch = p.match(/^\/admin\/referral\/(\d+)\/delete$/i);
    if (referralDeleteMatch) {
      if (!user.isAdmin) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      if (method !== 'POST') {
        res.setHeader('Allow', 'POST');
        return sendJson(res, { ok: false, error: 'Use the delete button.' }, 405);
      }
      const result = await revokeReferral(user, Number(referralDeleteMatch[1]));
      return redirect(res, '/admin/create-referral', result.ok
        ? { msgSuccess: 'Referral deleted.' } : { msgDanger: result.message || 'Could not delete the referral.' });
    }
    if (lp === '/admin/manage-users') {
      if (!user.isOwner) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      const userList = (await listUsers()).map((u) => ({
        ...u,
        levelName: levelName(u.level, u),
        statusName: ({ 1: 'Active', 2: 'Banned', 3: 'Expired' })[Number(u.status)] || 'Unknown',
        saldoLabel: Number(u.level) === 1 ? 'Unlimited' : inr(u.saldo),
        expiresLabel: u.expiration_date ? humanDate(u.expiration_date) : 'Never',
        isOwnerRow: Number(u.level) === 1,
      }));
      return page(req, res, 'admin_users', { user, title: 'Users', userList });
    }
    const userDeleteMatch = p.match(/^\/admin\/user\/delete\/(\d+)$/i);
    if (userDeleteMatch) {
      if (!user.isOwner) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      const targetId = Number(userDeleteMatch[1]);
      if (targetId === user.id_users) return redirect(res, '/admin/manage-users', { msgDanger: 'You cannot delete yourself.' });
      const { data: target } = await db().from('users').select('id_users,username,level').eq('id_users', targetId).maybeSingle();
      if (!target) return redirect(res, '/admin/manage-users', { msgDanger: 'User no longer exists.' });
      if (Number(target.level) === 1 || target.username === config.ownerUsername) {
        return redirect(res, '/admin/manage-users', { msgDanger: 'The Owner account cannot be deleted.' });
      }
      const { data: theirKeys } = await db().from('keys_code').select('id_keys').eq('registrator', target.username).limit(500);
      const removed = await deleteKeysWithRefund((theirKeys || []).map((k) => k.id_keys), user);
      if (!removed.ok) return redirect(res, '/admin/manage-users', { msgDanger: 'Could not remove this user\'s keys. Nothing was deleted.' });
      const { error } = await db().from('users').delete().eq('id_users', targetId);
      if (error) return redirect(res, '/admin/manage-users', { msgDanger: 'Could not delete this user. Please try again.' });
      return redirect(res, '/admin/manage-users', { msgSuccess: 'User and their keys removed.' });
    }
    const userEditMatch = p.match(/^\/admin\/user\/(\d+)$/i);
    if (userEditMatch) {
      if (!user.isOwner) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      const id = Number(userEditMatch[1]);
      if (method === 'POST') return await doUserEdit(req, res, body, user);
      const { data: target } = await db().from('users').select('*').eq('id_users', id).maybeSingle();
      if (!target) return redirect(res, '/admin/manage-users', { msgDanger: 'User no longer exists.' });
      if (Number(target.level) === 1) return redirect(res, '/admin/manage-users', { msgWarning: 'The Owner account is managed from Settings.' });
      return page(req, res, 'admin_user_edit', {
        user, title: 'Edit user',
        target: { ...target, displayName: displayName(target) },
        form: {
          username: target.username, fullname: target.fullname, saldo: target.saldo,
          uplink: target.uplink, expiration: target.expiration_date ? sqlDateTime(target.expiration_date) : '',
        },
        selects: {
          level: buildSelect('level', 'level', { 2: 'Admin', 3: 'Reseller' }, target.level),
          status: buildSelect('status', 'status', { 1: 'Active', 2: 'Banned', 3: 'Expired' }, target.status),
        },
      });
    }

    // ---------------------------- library / release ------------------------
    if (lp === '/lib') {
      if (!user.isOwner) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      if (method === 'POST') return await doLibUpload(req, res, body, user, q);
      const context = releasePageContext(user, q, '/lib');
      if (!context) return sendJson(res, { ok: false, error: 'You cannot manage that release channel.' }, 403);
      // Retry a failed post-publication cleanup on an authenticated library visit.
      // No public GET or loader download can request deletion.
      const cleanup = method === 'GET' ? await cleanLibraryStorage({ channel: context.releaseChannel }) : null;
      const settings = await getSettings(context.releaseChannel);
      return page(req, res, 'lib', { user, title: 'Library', maxUploadMb: config.maxUploadMb,
        ...serverData(settings), ...context, cleanupPending: cleanup && (!cleanup.ok || !!cleanup.pending) });
    }

    // ------------------------- app (APK) update ----------------------------
    if (lp === '/app-update/latest-build') {
      if (!user.isOwner) return sendJson(res, { ok: false, error: 'Only an Owner can manage their own app update.' }, 403);
      const context = releasePageContext(user, q, '/app-update');
      if (!context) return sendJson(res, { ok: false, error: 'You cannot manage that release channel.' }, 403);
      return await handleLatestBuild(res, context.releaseChannel);
    }
    if (lp === '/app-update') {
      if (!user.isOwner) return redirect(res, '/dashboard', { msgWarning: 'You do not have access to that page.' });
      if (method === 'POST') return await doAppReleasePost(req, res, body, user, q);
      const context = releasePageContext(user, q, '/app-update');
      if (!context) return sendJson(res, { ok: false, error: 'You cannot manage that release channel.' }, 403);
      return page(req, res, 'app_update', { user, title: 'App update', ...context,
        ...(await appReleasePageData(context.releaseChannel)) });
    }

    // -------------------------------- 404 -----------------------------------
    return sendHtml(res, plainPage('Page not found', 'This page does not exist.', p, 404), 404);
  } catch (error) {
    return handleFailure(req, res, p, method, error);
  }
}

// Default export doubles as a Vercel Node entrypoint (req, res) => void.
export default handle;
