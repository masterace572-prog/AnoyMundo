// Shared HTTPS/SSRF URL checks for outbound link verification and redirects.
// Pure string/IP checks only; never performs DNS lookups or network requests.

function isDisallowedIpv4(a, b, c) {
  if (a === 0 || a === 10 || a === 127) return true;
  if (a === 100 && b >= 64 && b <= 127) return true; // CGNAT / internal cloud
  if (a === 169 && b === 254) return true; // link-local / cloud metadata
  if (a === 172 && b >= 16 && b <= 31) return true;
  if (a === 192 && b === 168) return true;
  if (a === 192 && b === 0 && (c === 0 || c === 2)) return true;
  if (a === 198 && (b === 18 || b === 19)) return true;
  if (a === 198 && b === 51 && c === 100) return true;
  if (a === 203 && b === 0 && c === 113) return true;
  if (a >= 224) return true; // multicast & reserved
  return false;
}

function parseIpv4(host) {
  const m = /^(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})$/.exec(host);
  if (!m) return null;
  const parts = m.slice(1).map(Number);
  return parts.every((n) => n >= 0 && n <= 255) ? parts : null;
}

function isDisallowedIpv6(rawHost) {
  const host = rawHost.startsWith('[') && rawHost.endsWith(']')
    ? rawHost.slice(1, -1).toLowerCase() : rawHost.toLowerCase();
  if (!host.includes(':')) return false;
  if (host === '::' || host === '::1') return true;
  // IPv4-mapped IPv6 in dotted form (::ffff:127.0.0.1) or hex form (::ffff:7f00:1)
  const mappedDotted = /^::ffff:(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})$/.exec(host);
  if (mappedDotted) {
    const v4 = parseIpv4(mappedDotted[1]);
    return !v4 || isDisallowedIpv4(v4[0], v4[1], v4[2]);
  }
  const mappedHex = /^::ffff:([0-9a-f]{1,4}):([0-9a-f]{1,4})$/.exec(host);
  if (mappedHex) {
    const hi = Number.parseInt(mappedHex[1], 16);
    const lo = Number.parseInt(mappedHex[2], 16);
    return isDisallowedIpv4((hi >> 8) & 0xff, hi & 0xff, (lo >> 8) & 0xff);
  }
  if (/^(fc|fd|fe8|fe9|fea|feb|ff)/i.test(host)) return true; // ULA, link-local, multicast
  if (/^(0:)+:?(0|1)?$/.test(host)) return true;
  // Node expands ::ffff:127.0.0.1 into 0:0:0:0:0:ffff:7f00:1 in some builds; handle full prefix.
  const fullMapped = /^(?:0{1,4}:){5}ffff:([0-9a-f]{1,4}):([0-9a-f]{1,4})$/.exec(host);
  if (fullMapped) {
    const hi = Number.parseInt(fullMapped[1], 16);
    const lo = Number.parseInt(fullMapped[2], 16);
    return isDisallowedIpv4((hi >> 8) & 0xff, hi & 0xff, (lo >> 8) & 0xff);
  }
  const fullMappedDotted = /^(?:0{1,4}:){5}ffff:(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})$/.exec(host);
  if (fullMappedDotted) {
    const v4 = parseIpv4(fullMappedDotted[1]);
    return !v4 || isDisallowedIpv4(v4[0], v4[1], v4[2]);
  }
  return false;
}

export function normalizeHost(hostname) {
  return String(hostname || '').trim().toLowerCase().replace(/\.+$/, '');
}

export function isPanelHost(hostname, selfHosts = []) {
  const h = normalizeHost(hostname);
  const normalizedSelf = (Array.isArray(selfHosts) ? selfHosts : []).map(normalizeHost).filter(Boolean);
  return normalizedSelf.includes(h) || h === 'vercel.app' || h.endsWith('.vercel.app');
}

export function isPrivateOrLocalHost(hostname) {
  const h = normalizeHost(hostname);
  if (!h) return true;
  if (h === 'localhost' || h.endsWith('.localhost') || h.endsWith('.local')
      || h.endsWith('.internal') || h.endsWith('.home.arpa')) return true;
  const v4 = parseIpv4(h);
  if (v4) return isDisallowedIpv4(v4[0], v4[1], v4[2]);
  if (h.includes(':') || (h.startsWith('[') && h.endsWith(']'))) {
    return isDisallowedIpv6(h);
  }
  return false;
}

/**
 * Classifies whether a parsed URL is safe to fetch server-side.
 * Returns null if allowed, or one of: 'protocol' | 'credentials' | 'panel' | 'private'.
 */
export function unsafeOutboundUrlReason(url, selfHosts = []) {
  if (!url || url.protocol !== 'https:') return 'protocol';
  if (url.username || url.password) return 'credentials';
  if (isPanelHost(url.hostname, selfHosts)) return 'panel';
  if (isPrivateOrLocalHost(url.hostname)) return 'private';
  return null;
}
