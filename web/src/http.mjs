import { setFlash } from './auth.mjs';

export const MAX_BODY_BYTES = 6_000_000;

const UNSAFE_KEYS = new Set(['__proto__', 'constructor', 'prototype']);

function sanitizePlainObject(obj) {
  const clean = {};
  for (const key of Object.keys(obj)) {
    if (UNSAFE_KEYS.has(key)) continue;
    clean[key] = obj[key];
  }
  return clean;
}

/** Request URL helpers that behave identically on Vercel and the local server. */
export function requestUrl(req) {
  const rawHost = String(req.headers?.host || 'localhost').split(',')[0].trim();
  const safeHost = /^[A-Za-z0-9._:\-[\]]+$/.test(rawHost) ? rawHost : 'localhost';
  try {
    return new URL(req.url || '/', `http://${safeHost}`);
  } catch {
    throw requestError(400, 'Invalid request URL.');
  }
}

export function pathOf(req) {
  const raw = requestUrl(req).pathname;
  return raw.length > 1 ? raw.replace(/\/+$/, '') : '/';
}

function requestError(statusCode, message) {
  const error = new Error(message);
  error.statusCode = statusCode;
  error.expose = true;
  return error;
}

function checkDeclaredLength(req) {
  const value = Number(req.headers?.['content-length']);
  if (Number.isFinite(value) && value > MAX_BODY_BYTES) {
    throw requestError(413, 'Request body is too large. Please try again.');
  }
}

/**
 * Reads the request body. Vercel already parses JSON / urlencoded bodies into
 * req.body; the local dev server gives us a raw stream instead.
 * Duplicate keys keep the LAST value, matching PHP's $_POST behaviour.
 *
 * A stream must always settle. In particular, destroying a request on an
 * oversized body used to leave parseBody pending forever (and could prevent
 * the server from sending a useful 413 response).
 */
export async function parseBody(req) {
  const existing = req.body;
  checkDeclaredLength(req);
  if (existing !== undefined && existing !== null && typeof existing === 'object' && !Buffer.isBuffer(existing)) {
    let prototype;
    try { prototype = Object.getPrototypeOf(existing); }
    catch { throw requestError(400, 'Unsupported request body.'); }
    if (Array.isArray(existing) || (prototype !== Object.prototype && prototype !== null)) {
      throw requestError(400, 'Request body must be a plain object.');
    }
    return sanitizePlainObject(existing);
  }
  // Vercel uses null for an empty/already-consumed body. Do not wait for a
  // second end event on a stream that the platform has already consumed.
  if (existing === null) return {};
  if (existing !== undefined && typeof existing !== 'string' && !Buffer.isBuffer(existing)) {
    throw requestError(400, 'Unsupported request body.');
  }

  let raw;
  if (typeof existing === 'string') raw = existing;
  else if (Buffer.isBuffer(existing)) {
    if (existing.length > MAX_BODY_BYTES) {
      throw requestError(413, 'Request body is too large. Please try again.');
    }
    raw = existing.toString('utf8');
  } else {
    raw = await new Promise((resolve, reject) => {
      const chunks = [];
      let size = 0;
      let settled = false;
      const cleanup = () => {
        if (typeof req.off === 'function') req.off('data', onData);
      };
      const succeed = () => {
        if (settled) return;
        settled = true;
        cleanup();
        resolve(Buffer.concat(chunks).toString('utf8'));
      };
      const fail = (error) => {
        if (settled) return;
        settled = true;
        cleanup();
        reject(error);
      };
      const onData = (chunk) => {
        if (settled) return;
        let buffer;
        try { buffer = Buffer.isBuffer(chunk) ? chunk : Buffer.from(chunk); }
        catch { fail(requestError(400, 'Unsupported request body chunk.')); return; }
        size += buffer.length;
        if (size > MAX_BODY_BYTES) {
          fail(requestError(413, 'Request body is too large. Please try again.'));
          // Drain the rest without retaining it, allowing the server to send
          // the response and keeping the connection usable.
          if (typeof req.resume === 'function') req.resume();
          return;
        }
        chunks.push(buffer);
      };
      req.on('data', onData);
      req.on('end', succeed);
      req.on('error', (error) => fail(error));
      req.on('aborted', () => fail(requestError(400, 'The request body was interrupted.')));
      req.on('close', () => {
        if (!settled) fail(requestError(400, 'The request body was interrupted.'));
      });
    });
  }
  if (Buffer.byteLength(raw, 'utf8') > MAX_BODY_BYTES) {
    throw requestError(413, 'Request body is too large. Please try again.');
  }
  if (!raw) return {};
  const contentType = String(req.headers?.['content-type'] || '').toLowerCase();
  if (contentType.includes('application/json')) {
    let parsed;
    try { parsed = JSON.parse(raw); }
    catch { throw requestError(400, 'Invalid JSON request body.'); }
    if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
      throw requestError(400, 'JSON request body must be an object.');
    }
    return sanitizePlainObject(parsed);
  }
  const out = {};
  for (const [key, value] of new URLSearchParams(raw)) {
    if (UNSAFE_KEYS.has(key)) continue;
    out[key] = value;
  }
  return out;
}

export function redirect(res, url, flash) {
  if (flash) setFlash(res, flash);
  res.statusCode = 302;
  res.setHeader('Location', url);
  res.setHeader('Cache-Control', 'no-store');
  res.end();
}

export function back(req, fallback = '/dashboard') {
  const ref = req.headers?.referer;
  if (!ref) return fallback;
  try {
    const u = new URL(ref);
    if (u.protocol !== 'http:' && u.protocol !== 'https:') return fallback;
    const current = requestUrl(req);
    if (u.host.toLowerCase() !== current.host.toLowerCase()) return fallback;
    const target = u.pathname + u.search;
    if (!target.startsWith('/') || target.startsWith('//') || target.startsWith('/\\') || /[\r\n]/.test(target)) {
      return fallback;
    }
    return target;
  } catch {
    return fallback;
  }
}

export function methodNotAllowed(res) {
  res.statusCode = 405;
  res.setHeader('Allow', 'GET, POST');
  res.end('Method Not Allowed');
}
