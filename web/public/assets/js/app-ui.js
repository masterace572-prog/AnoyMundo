/* Anoy panel — small progressive enhancement layer. No dependencies.
   Every feature is optional: without JavaScript the forms still post and the
   server still validates everything. All server text is inserted as text. */
(function () {
  'use strict';

  var $ = function (sel, root) { return (root || document).querySelector(sel); };
  var $$ = function (sel, root) { return Array.prototype.slice.call((root || document).querySelectorAll(sel)); };

  function el(tag, attrs, text) {
    var node = document.createElement(tag);
    Object.keys(attrs || {}).forEach(function (k) {
      if (k === 'className') node.className = attrs[k];
      else node.setAttribute(k, attrs[k]);
    });
    if (text != null) node.textContent = String(text);
    return node;
  }

  /* -------------------------------------------------------------- icons */
  // Icons come from a static, content-hashed SVG sprite (path in
  // <body data-icons>, cached for a year), drawn with DOM calls: the script
  // never builds SVG markup from strings.
  var SVG_NS = 'http://www.w3.org/2000/svg';
  var sprite = document.body ? document.body.getAttribute('data-icons') : '';
  if (sprite) { var warm = new Image(); warm.src = sprite; }
  function icon(name, cls) {
    if (!sprite || !/^[a-z0-9-]+$/.test(name)) return document.createTextNode('');
    var svg = document.createElementNS(SVG_NS, 'svg');
    var attrs = {
      'class': 'i' + (cls ? ' ' + cls : ''), viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor',
      'stroke-width': '1.75', 'stroke-linecap': 'round', 'stroke-linejoin': 'round',
      'aria-hidden': 'true', focusable: 'false',
    };
    Object.keys(attrs).forEach(function (k) { svg.setAttribute(k, attrs[k]); });
    var use = document.createElementNS(SVG_NS, 'use');
    use.setAttribute('href', sprite + '#' + name);
    use.setAttributeNS('http://www.w3.org/1999/xlink', 'xlink:href', sprite + '#' + name);
    svg.appendChild(use);
    return svg;
  }
  function iconButton(name, label, cls) {
    var b = el('button', { type: 'button', className: 'icon-btn' + (cls ? ' ' + cls : ''), 'aria-label': label, title: label });
    b.appendChild(icon(name));
    return b;
  }

  /* ------------------------------------------------------------- toasts */
  // opts.persistent: stays until removed by the caller (returns the node).
  function toast(message, isError, opts) {
    var host = $('.toasts');
    if (!host) { host = el('div', { className: 'toasts', 'aria-live': 'polite' }); document.body.appendChild(host); }
    var persistent = !!(opts && opts.persistent);
    var t = el('div', { className: 'toast' + (isError ? ' error' : '') + (persistent ? ' persistent' : '') });
    t.appendChild(icon(opts && opts.icon ? opts.icon : (isError ? 'circle-alert' : 'circle-check')));
    t.appendChild(el('span', {}, message));
    host.appendChild(t);
    if (persistent) return t;
    setTimeout(function () { t.style.opacity = '0'; t.style.transition = 'opacity .2s'; }, 2600);
    setTimeout(function () { if (t.parentNode) t.parentNode.removeChild(t); }, 2900);
    return t;
  }

  /* -------------------------------------------------------------- modal */
  function confirmDialog(title, detail, okLabel, danger) {
    return new Promise(function (resolve) {
      var back = el('div', { className: 'modal-backdrop', role: 'presentation' });
      var box = el('div', { className: 'modal', role: 'dialog', 'aria-modal': 'true', 'aria-labelledby': 'modal-title' });
      box.appendChild(el('h3', { id: 'modal-title' }, title));
      if (detail) box.appendChild(el('p', {}, detail));
      var actions = el('div', { className: 'actions' });
      var cancel = el('button', { type: 'button', className: 'btn btn-secondary' }, 'Cancel');
      var ok = el('button', { type: 'button', className: 'btn ' + (danger ? 'btn-danger' : 'btn-primary') }, okLabel || 'Continue');
      actions.appendChild(cancel); actions.appendChild(ok); box.appendChild(actions); back.appendChild(box);
      var last = document.activeElement;
      function close(result) {
        document.removeEventListener('keydown', onKey);
        back.classList.remove('show');
        setTimeout(function () { if (back.parentNode) back.parentNode.removeChild(back); if (last && last.focus) last.focus(); }, 150);
        resolve(result);
      }
      function onKey(e) { if (e.key === 'Escape') close(false); }
      cancel.addEventListener('click', function () { close(false); });
      ok.addEventListener('click', function () { close(true); });
      back.addEventListener('click', function (e) { if (e.target === back) close(false); });
      document.addEventListener('keydown', onKey);
      document.body.appendChild(back);
      requestAnimationFrame(function () { back.classList.add('show'); ok.focus(); });
    });
  }

  // Page scripts (e.g. the Library page) reuse the same dialog.
  window.anoyConfirm = confirmDialog;

  /* ---------------------------------------------------------- busy state */
  // Spinner + label; after 6 s the label becomes "Still working…" so a slow
  // server never looks frozen.
  var SLOW_MS = 6000;
  function setBusy(btn, label) {
    if (!btn || btn.dataset.busy === '1') return;
    btn.dataset.busy = '1';
    btn.dataset.idleHtml = btn.innerHTML;
    btn.disabled = true;
    btn.textContent = '';
    btn.appendChild(el('span', { className: 'spinner', 'aria-hidden': 'true' }));
    if (!btn.classList.contains('icon-btn')) {
      var text = el('span', { className: 'busy-text' }, label || 'Working…');
      btn.appendChild(text);
      btn._slow = setTimeout(function () { if (btn.dataset.busy === '1') text.textContent = 'Still working…'; }, SLOW_MS);
    }
  }
  function clearBusy(btn) {
    if (!btn || btn.dataset.busy !== '1') return;
    clearTimeout(btn._slow);
    btn.innerHTML = btn.dataset.idleHtml || btn.innerHTML;
    btn.disabled = false;
    btn.dataset.busy = '';
  }
  // Back/forward cache restores a page with the spinner still showing.
  window.addEventListener('pageshow', function () { $$('[data-busy="1"]').forEach(clearBusy); });

  /* ---------------------------------------------------------- JSON fetch */
  // Bound the entire request, not just receipt of the response headers.
  // The race also resolves the UI if an older browser cannot abort fetch.
  function requestJson(url, options, timeoutMs, controller) {
    var ctrl = controller || (window.AbortController ? new AbortController() : null);
    var timer;
    var deadline = new Promise(function (_, reject) {
      timer = setTimeout(function () {
        reject(new Error('Request timed out.'));
        if (ctrl) ctrl.abort();
      }, timeoutMs);
    });
    var work = Promise.resolve().then(function () {
      return fetch(url, Object.assign({}, options, ctrl ? { signal: ctrl.signal } : {}));
    }).then(function (res) {
      if (res.status === 401 || res.redirected) return { res: res, json: null };
      return res.json().then(function (json) {
        if (!json || typeof json !== 'object' || Array.isArray(json)) throw new Error('Invalid server response.');
        return { res: res, json: json };
      });
    });
    return Promise.race([work, deadline]).then(function (v) {
      clearTimeout(timer); return v;
    }, function (e) {
      clearTimeout(timer); throw e;
    });
  }

  function post(url, data) {
    var body = new URLSearchParams();
    Object.keys(data || {}).forEach(function (k) { body.append(k, data[k]); });
    return requestJson(url, {
      method: 'POST', body: body, credentials: 'same-origin',
      headers: { Accept: 'application/json' }
    }, 25000).then(function (reply) {
      var res = reply.res, json = reply.json;
      if (res.status === 401 || res.redirected) throw new Error('Session ended. Sign in and check the result.');
      if (!res.ok || json.ok === false) {
        if (res.status >= 500) throw new Error('The operation was not confirmed. Check the current state before retrying.');
        throw new Error(json.error || ('Request failed (' + res.status + ').'));
      }
      // Every JSON mutation must explicitly acknowledge success.
      if (json.ok !== true) throw new Error('The operation was not confirmed. Check the current state before retrying.');
      return json;
    }, function () {
      throw new Error('The operation was not confirmed. Check the current state before retrying.');
    });
  }

  function copyText(text) {
    if (navigator.clipboard && window.isSecureContext) return navigator.clipboard.writeText(text);
    return new Promise(function (resolve, reject) {
      var area = el('textarea', { readonly: '', style: 'position:fixed;opacity:0' });
      area.value = text; document.body.appendChild(area); area.select();
      try { document.execCommand('copy') ? resolve() : reject(new Error('copy failed')); }
      catch (e) { reject(e); } finally { document.body.removeChild(area); }
    });
  }

  // Brief "copied" feedback on the button itself, plus a toast.
  // opts.label: an icon button briefly widens to show check + "Copied", so the
  // confirmation is obvious on a phone (not only the toast).
  function copied(btn, message, opts) {
    toast(message || 'Copied');
    if (!btn || btn.dataset.copied === '1') return;
    btn.dataset.copied = '1';
    var before = btn.innerHTML;
    var isIcon = btn.classList.contains('icon-btn');
    var label = !isIcon || (opts && opts.label);
    btn.textContent = '';
    btn.appendChild(icon('check'));
    if (label) btn.appendChild(isIcon ? el('span', { className: 'copied-label' }, 'Copied') : document.createTextNode('Copied'));
    btn.classList.add('ok');
    if (isIcon && label) btn.classList.add('labelled');
    setTimeout(function () {
      btn.innerHTML = before; btn.classList.remove('ok', 'labelled'); btn.dataset.copied = '';
    }, (opts && opts.ms) || 1400);
  }

  function randomId() {
    if (window.crypto && crypto.getRandomValues) {
      var a = new Uint8Array(16); crypto.getRandomValues(a);
      return Array.prototype.map.call(a, function (b) { return ('0' + b.toString(16)).slice(-2); }).join('');
    }
    return String(Date.now()) + Math.random().toString(16).slice(2);
  }

  /* ----------------------------------------------------------- generic */
  function initGeneric() {
    document.addEventListener('click', function (e) {
      var t = e.target.closest ? e.target : null;
      if (!t) return;
      var signout = t.closest('[data-confirm-signout]');
      if (signout) {
        e.preventDefault();
        confirmDialog('Sign out?', 'End your current session.', 'Sign out', true)
          .then(function (ok) { if (ok) location.assign(signout.href); });
        return;
      }
      var dismiss = t.closest('[data-dismiss]');
      if (dismiss) { var a = dismiss.closest('.alert'); if (a) a.remove(); return; }
      var toggle = t.closest('[data-toggle-password]');
      if (toggle) {
        var input = document.getElementById(toggle.getAttribute('data-toggle-password'));
        if (input) {
          var show = input.type === 'password';
          input.type = show ? 'text' : 'password';
          toggle.classList.toggle('on', show);
          toggle.setAttribute('aria-pressed', show ? 'true' : 'false');
          toggle.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
          if (toggle.hasAttribute('title')) toggle.setAttribute('title', show ? 'Hide password' : 'Show password');
        }
        return;
      }
      var copy = t.closest('[data-copy-target]');
      if (copy) {
        var src = document.getElementById(copy.getAttribute('data-copy-target'));
        if (src) copyText(src.value || src.textContent).then(function () { copied(copy); }, function () {
          if (src.select) src.select();
          toast('Press Ctrl+C to copy', true);
        });
        return;
      }
      var copyT = t.closest('[data-copy-text]');
      if (copyT) {
        copyText(copyT.getAttribute('data-copy-text')).then(function () { copied(copyT); }, function () { toast('Copy failed', true); });
      }
    });

    // Forms that need a confirmation first.
    $$('form[data-confirm]').forEach(function (form) {
      form.addEventListener('submit', function (e) {
        if (form.dataset.confirmed === '1') return;
        e.preventDefault();
        var btn = form.querySelector('[type=submit]');
        var danger = btn && btn.classList.contains('btn-danger');
        danger = danger || (btn && btn.classList.contains('danger'));
        var okLabel = btn ? (btn.getAttribute('title') || btn.textContent.trim() || 'Continue') : 'Continue';
        confirmDialog(form.getAttribute('data-confirm'), form.getAttribute('data-confirm-detail'), okLabel, danger)
          .then(function (ok) {
            if (!ok) return;
            form.dataset.confirmed = '1';
            setBusy(btn, 'Working…');
            form.submit();
          });
      });
    });

    // A switch that needs a confirmation when it is turned on (Maintenance).
    $$('input[data-confirm-on]').forEach(function (input) {
      var form = input.form;
      if (!form) return;
      var wasOn = input.checked;
      form.addEventListener('submit', function (e) {
        if (wasOn || !input.checked || form.dataset.confirmed === '1') return;
        e.preventDefault();
        e.stopImmediatePropagation();
        confirmDialog(input.getAttribute('data-confirm-on'), input.getAttribute('data-confirm-on-detail'), 'Turn on', false)
          .then(function (ok) {
            if (!ok) return;
            form.dataset.confirmed = '1';
            var btn = form.querySelector('[type=submit]');
            setBusy(btn, btn && btn.getAttribute('data-busy-label'));
            form.submit();
          });
      });
    });

    // Server forms: the "Save changes" bar only appears once something changed.
    $$('form[data-dirty-form]').forEach(function (form) {
      var bar = form.querySelector('[data-save-bar]');
      if (!bar) return;
      function snapshot() {
        return $$('input, textarea, select', form).map(function (f) {
          return f.name + '=' + (f.type === 'checkbox' || f.type === 'radio' ? f.checked : f.value);
        }).join('&');
      }
      var start = snapshot();
      function sync() { bar.hidden = snapshot() === start; }
      // A form that came back with an error keeps its button visible.
      if (!form.querySelector('.invalid')) sync();
      form.addEventListener('input', sync);
      form.addEventListener('change', sync);
    });

    // Empty-state actions that jump to a field on the same page.
    document.addEventListener('click', function (e) {
      var a = e.target.closest && e.target.closest('[data-focus]');
      if (!a) return;
      var f = document.getElementById(a.getAttribute('data-focus'));
      if (!f) return;
      e.preventDefault();
      f.scrollIntoView({ block: 'center' });
      f.focus({ preventScroll: true });
    });

    // A toast handed over from the previous page (App update publish/remove).
    try {
      var handed = sessionStorage.getItem('anoy.toast');
      if (handed) { sessionStorage.removeItem('anoy.toast'); toast(handed); }
    } catch (e) { /* storage off */ }

    // One submit per click: spinner + disabled button, no double charges.
    $$('form[data-busy-form]').forEach(function (form) {
      form.addEventListener('submit', function (e) {
        if (form.dataset.submitting === '1') { e.preventDefault(); return; }
        if (e.defaultPrevented) return;
        form.dataset.submitting = '1';
        var submissionRun = String(Number(form.dataset.submissionRun || 0) + 1);
        form.dataset.submissionRun = submissionRun;
        var btn = e.submitter || form.querySelector('[type=submit]');
        setBusy(btn, btn && btn.getAttribute('data-busy-label'));
        setTimeout(function () {
          if (form.dataset.submitting !== '1' || form.dataset.submissionRun !== submissionRun) return;
          clearBusy(btn);
          // A lost response does not cancel a write. Keep the submission locked
          // on this page until the user checks the result / navigates away.
          if (btn) btn.disabled = true;
          if (form.id !== 'generate-form') toast('No confirmation received. Check the current state before submitting again.', true, { persistent: true });
        }, 30000);
      });
    });

    // Number steppers (- / +) next to numeric inputs.
    $$('[data-step]').forEach(function (b) {
      b.addEventListener('click', function () {
        var input = document.getElementById(b.getAttribute('data-target'));
        if (!input) return;
        var v = parseInt(input.value, 10); if (isNaN(v)) v = 0;
        var lo = Number(input.min || 1), hi = Number(input.max || 100);
        input.value = String(Math.min(hi, Math.max(lo, v + Number(b.getAttribute('data-step')))));
        input.dispatchEvent(new Event('input', { bubbles: true }));
      });
    });

    // Upper-case inputs keep the caret where it was.
    $$('input.upper').forEach(function (input) {
      input.addEventListener('input', function () {
        var pos = input.selectionStart;
        var up = input.value.toUpperCase();
        if (up !== input.value) { input.value = up; try { input.setSelectionRange(pos, pos); } catch (e) { /* type=email */ } }
      });
    });

    // Client-side table filter (users list).
    $$('[data-filter-table]').forEach(function (input) {
      var table = document.getElementById(input.getAttribute('data-filter-table'));
      if (!table) return;
      input.addEventListener('input', function () {
        var q = input.value.trim().toLowerCase();
        $$('tbody tr', table).forEach(function (row) {
          if (row.classList.contains('is-empty')) return;
          row.hidden = q && row.textContent.toLowerCase().indexOf(q) < 0;
        });
      });
    });

    // Success messages fade after a while; errors stay until dismissed.
    $$('.alert[data-flash="success"]').forEach(function (a) {
      setTimeout(function () { a.style.transition = 'opacity .3s'; a.style.opacity = '0'; setTimeout(function () { a.remove(); }, 320); }, 6000);
    });

    // Key detail page actions.
    $$('[data-key-action]').forEach(function (btn) {
      btn.addEventListener('click', function () { keyAction(btn.getAttribute('data-key-action'), btn.getAttribute('data-key'), btn); });
    });
  }

  function keyAction(action, key, btn, done) {
    var isDelete = action === 'delete';
    var title = isDelete ? 'Delete ' + key + '?' : 'Reset devices for ' + key + '?';
    var detail = isDelete
      ? 'The key stops working immediately. A never-used key is refunded. This cannot be undone.'
      : 'Every registered device is removed. The next device to sign in is registered again.';
    confirmDialog(title, detail, isDelete ? 'Delete' : 'Reset', isDelete).then(function (ok) {
      if (!ok) return;
      setBusy(btn, isDelete ? 'Deleting…' : 'Resetting…');
      post(isDelete ? '/keys/resetall' : '/keys/reset', { userkey: key }).then(function (res) {
        clearBusy(btn);
        if (isDelete) {
          toast(res.refunded ? 'Deleted and refunded ₹' + res.refund_total : 'Key deleted');
          var after = btn.getAttribute('data-after');
          if (after) setTimeout(function () { location.href = after; }, 600);
        } else toast('Devices reset');
        if (done) done();
      }, function (err) { clearBusy(btn); toast(err.message, true); });
    });
  }

  // Ban / unban one key (POST /keys/ban). Banning asks first.
  function banAction(r, btn, done) {
    var ban = r.state !== 'blocked';
    var ask = ban
      ? confirmDialog('Ban ' + r.user_key + '?', 'It stops working on every phone. You can unban it later.', 'Ban', true)
      : Promise.resolve(true);
    ask.then(function (ok) {
      if (!ok) return;
      setBusy(btn, ban ? 'Banning…' : 'Unbanning…');
      post('/keys/ban', { userkey: r.user_key, ban: ban ? '1' : '0' }).then(function () {
        clearBusy(btn);
        toast(ban ? 'Key banned' : 'Key unbanned');
        if (done) done();
      }, function (err) { clearBusy(btn); toast(err.message, true); });
    });
  }

  /* ---------------------------------------------------------- keys list */
  // Phone: 72 px rows (tap = edit, "⋯" = actions sheet). Desktop: the table
  // with the same actions. "Select" picks keys to copy or delete; each delete
  // is the normal per-key delete (POST /keys/resetall: ownership check and
  // refund on the server). The last answer for each query is kept for 60 s in
  // sessionStorage so the list paints instantly, then refreshes.
  var KEYS_CACHE = 'anoy.keys.';
  function clearKeysCache() {
    try {
      for (var i = sessionStorage.length - 1; i >= 0; i -= 1) {
        var k = sessionStorage.key(i);
        if (k && k.indexOf(KEYS_CACHE) === 0) sessionStorage.removeItem(k);
      }
    } catch (e) { /* storage off */ }
  }

  function sheet(title, items) {
    var back = el('div', { className: 'sheet-backdrop', role: 'presentation' });
    var box = el('div', { className: 'sheet', role: 'dialog', 'aria-modal': 'true', 'aria-label': title });
    box.appendChild(el('div', { className: 'sheet-title' }, title));
    var last = document.activeElement;
    function close() {
      document.removeEventListener('keydown', onKey);
      back.classList.remove('show'); box.classList.remove('show');
      setTimeout(function () { [back, box].forEach(function (n) { if (n.parentNode) n.parentNode.removeChild(n); }); if (last && last.focus) last.focus(); }, 260);
    }
    function onKey(e) { if (e.key === 'Escape') close(); }
    items.forEach(function (it) {
      var b = el('button', { type: 'button', className: 'sheet-item' + (it.danger ? ' danger' : '') });
      b.appendChild(icon(it.icon)); b.appendChild(el('span', {}, it.label));
      b.addEventListener('click', function () { close(); setTimeout(function () { it.run(b); }, 10); });
      box.appendChild(b);
    });
    var cancel = el('button', { type: 'button', className: 'btn btn-secondary' }, 'Cancel');
    cancel.addEventListener('click', close);
    box.appendChild(cancel);
    back.addEventListener('click', close);
    document.addEventListener('keydown', onKey);
    document.body.appendChild(back); document.body.appendChild(box);
    requestAnimationFrame(function () { back.classList.add('show'); box.classList.add('show'); var f = box.querySelector('.sheet-item'); if (f) f.focus(); });
  }

  function initKeysList() {
    var body = document.getElementById('keys-body');
    var list = document.getElementById('keys-list');
    var card = document.getElementById('keys-card');
    if (!body || !list || !card || !window.ANOY_KEYS) return;
    var owner = !!window.ANOY_KEYS.owner;
    var who = String(window.ANOY_KEYS.user || '');
    var state = { page: 1, per: 30, q: '', status: '', pages: 1, seq: 0, rows: [], selecting: false, blockedSeen: false };
    var picked = {};
    var listRequest = null;
    var search = document.getElementById('keys-search');
    var searchToggle = document.getElementById('keys-search-toggle');
    var searchRow = document.getElementById('keys-search-row');
    var tabs = document.getElementById('keys-tabs');
    var sentinel = document.getElementById('keys-sentinel');
    var tail = document.getElementById('keys-tail');
    var stateBox = document.getElementById('keys-state');
    var selectBtn = document.getElementById('keys-select');
    var selCancel = document.getElementById('keys-select-cancel');
    var selCount = document.getElementById('keys-selected-count');
    var copySel = document.getElementById('keys-copy-selected');
    var expSel = document.getElementById('keys-export-selected');
    var delSel = document.getElementById('keys-delete-selected');
    var cleanExp = document.getElementById('keys-cleanup-expired');
    var cleanUnused = document.getElementById('keys-cleanup-unused');
    var blockedTab = document.getElementById('keys-tab-blocked');
    var labels = { active: 'Active', unused: 'Unused', expired: 'Expired', blocked: 'Banned' };
    var table = document.getElementById('keys-table');
    var cols = table ? table.querySelectorAll('thead th').length : 8;

    function plural(n, one, many) { return n + ' ' + (n === 1 ? one : many); }
    function fmt(n) { return Number(n || 0).toLocaleString('en-IN'); }

    // Tab counts ("All 143"): only painted once the API sends them.
    function setCounts(counts) {
      if (!counts) return;
      Object.keys(counts).forEach(function (k) {
        var elc = tabs ? tabs.querySelector('[data-count="' + k + '"]') : null;
        if (elc) elc.textContent = fmt(counts[k]);
      });
    }

    // ---- states (empty / no match / error)
    function showState(kind) {
      stateBox.textContent = '';
      card.classList.toggle('has-state', !!kind);
      stateBox.hidden = !kind;
      if (!kind) return;
      var box = el('div', { className: 'empty' });
      var spec = {
        empty: ['key-round', 'No keys yet', 'Generate keys to hand out licences.'],
        nomatch: ['search', 'No matching keys', 'Try a different search or filter.'],
        error: ['wifi-off', 'Couldn\u2019t load keys', 'Check your connection and try again.']
      }[kind];
      box.appendChild(icon(spec[0]));
      box.appendChild(el('b', {}, spec[1]));
      box.appendChild(document.createTextNode(spec[2]));
      var action;
      if (kind === 'empty') {
        action = el('a', { className: 'btn btn-primary', href: '/keys/generate' });
        action.appendChild(icon('plus')); action.appendChild(document.createTextNode('Generate keys'));
      } else if (kind === 'nomatch') {
        action = el('button', { type: 'button', className: 'btn btn-secondary' }, 'Clear filters');
        action.addEventListener('click', function () { search.value = ''; state.q = ''; applyStatus(''); });
      } else {
        action = el('button', { type: 'button', className: 'btn btn-secondary' });
        action.appendChild(icon('rotate-ccw')); action.appendChild(document.createTextNode('Try again'));
        action.addEventListener('click', function () { load(false); });
      }
      box.appendChild(action);
      stateBox.appendChild(box);
    }
    function skeleton() {
      if (state.rows.length) { body.style.opacity = '.55'; list.style.opacity = '.55'; return; }
      showState(null);
      body.textContent = ''; list.textContent = '';
      [62, 48, 56, 40, 52, 46].forEach(function (w) {
        var tr = el('tr', { className: 'skeleton' });
        var td = el('td', { colspan: String(cols) });
        td.appendChild(el('span', { className: 'sk', style: 'width:' + w + '%' }));
        tr.appendChild(td); body.appendChild(tr);
        var li = el('li', { className: 'key-row skeleton' });
        var m = el('div', { className: 'kr-main' });
        m.appendChild(el('span', { className: 'sk', style: 'width:' + (w + 4) + '%' }));
        m.appendChild(el('span', { className: 'sk', style: 'width:' + Math.min(90, w + 20) + '%' }));
        li.appendChild(m); list.appendChild(li);
      });
    }

    // Message the seller pastes to the customer: the key plus a short expiry
    // reminder built only from what the row already shows.
    function customerText(r) {
      var lines = ['Your Anoy key: ' + r.user_key];
      if (r.state === 'expired') {
        lines.push((r.duration ? 'Duration: ' + r.duration + '. ' : '') + 'This key expired' + (r.expires ? ' on ' + r.expires : '') + '. Ask me to renew it.');
      } else if (r.state === 'blocked') {
        lines.push('This key is banned. Message me before using it.');
      } else if (r.expires) {
        lines.push((r.duration ? 'Duration: ' + r.duration + '. ' : '') + 'Expires ' + r.expires + '.');
        lines.push('Renew before it runs out to keep playing.');
      } else {
        lines.push((r.duration ? 'Duration: ' + r.duration + ', starting' : 'Time starts') + ' when you first sign in.');
        lines.push('Renew before it runs out to keep playing.');
      }
      return lines.join('\n');
    }
    function copyKey(r, btn) {
      copyText(r.user_key).then(function () { copied(btn, 'Key copied'); }, function () { toast('Copy failed', true); });
    }
    function editUrl(r) { return '/keys/' + encodeURIComponent(r.id); }
    function afterChange() { clearKeysCache(); load(true); }
    function openSheet(r, origin) {
      sheet(r.user_key, [
        { icon: 'copy', label: 'Copy key', run: function () { copyKey(r, null); } },
        { icon: 'rotate-ccw', label: 'Reset devices', run: function () { keyAction('reset', r.user_key, origin, afterChange); } },
        { icon: 'pencil', label: 'Edit', run: function () { location.href = editUrl(r); } },
        { icon: 'ban', label: r.state === 'blocked' ? 'Unban' : 'Ban', run: function () { banAction(r, origin, afterChange); } },
        { icon: 'trash-2', label: 'Delete key', danger: true, run: function () { keyAction('delete', r.user_key, origin, afterChange); } }
      ]);
    }

    // ---- selection
    function pickedKeys() { return Object.keys(picked); }
    function syncSelection() {
      var n = pickedKeys().length;
      selCount.textContent = n + ' selected';
      if (copySel) copySel.disabled = !n;
      if (expSel) expSel.disabled = !n;
      if (delSel) delSel.disabled = !n;
      $$('[data-pick]', card).forEach(function (cb) {
        cb.checked = !!picked[cb.getAttribute('data-pick')];
        var row = cb.closest('.key-row, tr');
        if (row) row.classList.toggle('selected', cb.checked);
      });
    }
    function setSelecting(on) {
      state.selecting = on;
      card.classList.toggle('selecting', on);
      document.body.classList.toggle('has-bottom-bar', on);
      if (!on) picked = {};
      syncSelection();
    }
    function togglePick(key) {
      if (picked[key]) delete picked[key]; else picked[key] = true;
      syncSelection();
    }
    function pickBox(r) {
      var lab = el('label', { className: 'pick', title: 'Select ' + r.user_key });
      var cb = el('input', { type: 'checkbox', 'data-pick': r.user_key, 'aria-label': 'Select ' + r.user_key });
      cb.checked = !!picked[r.user_key];
      cb.addEventListener('click', function (e) { e.stopPropagation(); });
      cb.addEventListener('change', function () { if (cb.checked) picked[r.user_key] = true; else delete picked[r.user_key]; syncSelection(); });
      lab.addEventListener('click', function (e) { e.stopPropagation(); });
      lab.appendChild(cb);
      return lab;
    }

    // ---- rows
    function metaLine(r) {
      var parts = [];
      if (r.duration) parts.push(String(r.duration).toLowerCase());
      parts.push(r.devices + ' of ' + plural(Number(r.max_devices) || 0, 'device', 'devices'));
      return parts.join(' \u00b7 ');
    }
    function subLine(r) {
      var s = r.expires_short ? (r.state === 'expired' ? 'Expired ' : 'Expires ') + r.expires_short : 'Starts on first use';
      if (r.relative) s = r.relative;
      if (owner && r.registrator && r.registrator !== who) s += ' \u00b7 by ' + r.registrator;
      return s;
    }
    function phoneRow(r) {
      var li = el('li', { className: 'key-row' });
      li.appendChild(pickBox(r));
      var main = el('div', { className: 'kr-main' });
      main.appendChild(el('div', { className: 'kr-key' }, r.user_key));
      var meta = el('div', { className: 'kr-meta' });
      meta.appendChild(el('span', { className: 'status ' + r.state }, labels[r.state] || r.state));
      meta.appendChild(el('span', {}, '\u00b7 ' + metaLine(r)));
      main.appendChild(meta);
      main.appendChild(el('div', { className: 'kr-sub' }, subLine(r)));
      li.appendChild(main);
      var copy = iconButton('copy', 'Copy ' + r.user_key, 'row-only');
      copy.addEventListener('click', function (e) { e.stopPropagation(); copyKey(r, copy); });
      var more = iconButton('ellipsis', 'More actions for ' + r.user_key, 'row-only');
      more.addEventListener('click', function (e) { e.stopPropagation(); openSheet(r, more); });
      li.appendChild(copy); li.appendChild(more);
      li.addEventListener('click', function () {
        if (state.selecting) togglePick(r.user_key);
        else location.href = editUrl(r);
      });
      // Long-press (500 ms) or a right-click starts Select mode.
      var pressTimer = null;
      li.addEventListener('pointerdown', function (e) {
        if (e.pointerType === 'mouse') return;
        pressTimer = setTimeout(function () { pressTimer = null; if (!state.selecting) { setSelecting(true); togglePick(r.user_key); } }, 500);
      });
      ['pointerup', 'pointercancel', 'pointerleave'].forEach(function (ev) {
        li.addEventListener(ev, function () { if (pressTimer) { clearTimeout(pressTimer); pressTimer = null; } });
      });
      li.addEventListener('contextmenu', function (e) {
        e.preventDefault();
        if (!state.selecting) setSelecting(true);
        togglePick(r.user_key);
      });
      return li;
    }
    function cell(tr, label, text, cls) {
      var td = el('td', { 'data-label': label }, text);
      if (cls) td.className = cls;
      tr.appendChild(td); return td;
    }
    function tableRow(r) {
      var tr = el('tr');
      var pc = el('td', { className: 'pick-cell' }); pc.appendChild(pickBox(r)); tr.appendChild(pc);
      var kc = cell(tr, 'Key', '', 'primary-cell');
      var kt = el('span', { className: 'keytext' }, r.user_key);
      var copy = iconButton('copy', 'Copy ' + r.user_key);
      copy.addEventListener('click', function () { copyKey(r, copy); });
      kt.appendChild(copy);
      kc.appendChild(kt);
      var st = cell(tr, 'Status', '');
      st.appendChild(el('span', { className: 'status ' + r.state }, labels[r.state] || r.state));
      cell(tr, 'Duration', r.duration);
      cell(tr, 'Devices', r.devices + ' / ' + r.max_devices);
      cell(tr, 'Expires', r.expires || 'Starts on first use');
      if (owner) cell(tr, 'Owner', r.registrator);
      var act = el('td', { className: 'actions-cell' });
      var group = el('span', { className: 'row-actions' });
      var share = iconButton('send', 'Copy for customer');
      share.addEventListener('click', function () {
        copyText(customerText(r)).then(function () { copied(share, 'Copied for customer \u2014 paste it in your chat', { label: true, ms: 1800 }); },
          function () { toast('Copy failed', true); });
      });
      var edit = el('a', { className: 'icon-btn', href: editUrl(r), 'aria-label': 'Edit ' + r.user_key, title: 'Edit' });
      edit.appendChild(icon('pencil'));
      var reset = iconButton('rotate-ccw', 'Reset devices');
      reset.addEventListener('click', function () { keyAction('reset', r.user_key, reset, afterChange); });
      var banBtn = iconButton('ban', r.state === 'blocked' ? 'Unban' : 'Ban', r.state === 'blocked' ? 'accent' : '');
      banBtn.addEventListener('click', function () { banAction(r, banBtn, afterChange); });
      var del = iconButton('trash-2', 'Delete key', 'danger');
      del.addEventListener('click', function () { keyAction('delete', r.user_key, del, afterChange); });
      group.appendChild(share); group.appendChild(edit); group.appendChild(reset); group.appendChild(banBtn); group.appendChild(del);
      act.appendChild(group);
      tr.appendChild(act);
      tr.addEventListener('click', function (e) {
        if (state.selecting && !e.target.closest('button, a, label')) togglePick(r.user_key);
      });
      return tr;
    }
    function paint(rows) {
      rows.forEach(function (r) { list.appendChild(phoneRow(r)); body.appendChild(tableRow(r)); });
    }
    function syncCleanup() {
      // Expired / Unused tab: one quiet clean-up row with the existing bulk form.
      var cleanup = !state.q ? state.status : '';
      cleanExp.hidden = cleanup !== 'expired';
      cleanUnused.hidden = cleanup !== 'unused';
      if (cleanup === 'expired') $('[data-cleanup-label]', cleanExp).textContent = 'Expired keys';
      if (cleanup === 'unused') $('[data-cleanup-label]', cleanUnused).textContent = 'Unused keys';
    }
    function cacheKey(url) { return KEYS_CACHE + who + '|' + url; }
    function readCache(url) {
      try {
        var hit = JSON.parse(sessionStorage.getItem(cacheKey(url)) || 'null');
        if (hit && Date.now() - hit.t < 60000) return hit.data;
      } catch (e) { /* ignore */ }
      return null;
    }
    function writeCache(url, data) {
      try { sessionStorage.setItem(cacheKey(url), JSON.stringify({ t: Date.now(), data: data })); } catch (e) { /* full */ }
    }
    function apiUrl(page) {
      return '/keys/api?page=' + page + '&per=' + state.per +
        '&q=' + encodeURIComponent(state.q) + '&status=' + encodeURIComponent(state.status);
    }
    function render(data, append) {
      var rows = data.rows || [];
      state.rows = append ? state.rows.concat(rows) : rows;
      if (!append) { body.textContent = ''; list.textContent = ''; }
      body.style.opacity = ''; list.style.opacity = '';
      if (rows.some(function (r) { return r.state === 'blocked'; }) || state.status === 'blocked') {
        state.blockedSeen = true;
        if (blockedTab) blockedTab.hidden = false;
      }
      if (data.counts) setCounts(data.counts);
      syncCleanup();
      if (!state.rows.length && !append) { showState(state.q || state.status ? 'nomatch' : 'empty'); }
      else { showState(null); paint(rows); }
      syncSelection();
    }
    function load(refresh) {
      var seq = ++state.seq;
      state.page = 1;
      var url = apiUrl(1) + '&counts=1';
      var cached = refresh ? null : readCache(apiUrl(1));
      if (cached) { state.pages = cached.pages || 1; render(cached, false); } else skeleton();
      if (listRequest) listRequest.abort();
      listRequest = window.AbortController ? new AbortController() : null;
      requestJson(url, { credentials: 'same-origin', headers: { Accept: 'application/json' } }, 12000, listRequest)
        .then(function (reply) {
          if (seq !== state.seq) return null;
          var res = reply.res, json = reply.json;
          if (res.status === 401 || res.redirected) { location.href = '/login'; throw new Error('Logged out'); }
          if (!res.ok || !json.ok) throw new Error(json.error || 'Could not load keys.');
          return json;
        })
        .then(function (data) {
          if (seq !== state.seq || !data) return;
          state.pages = data.pages || 1;
          writeCache(apiUrl(1), data);
          render(data, false);
        })
        .catch(function () {
          if (seq !== state.seq) return;
          body.style.opacity = ''; list.style.opacity = '';
          if (cached) { toast('Couldn\u2019t refresh keys. Showing the last list.', true); return; }
          state.rows = [];
          showState('error');
        });
    }
    function loadMore() {
      if (state.page >= state.pages || card.classList.contains('has-state')) return;
      var seq = state.seq;
      var nextPage = state.page + 1;
      tail.hidden = false;
      requestJson(apiUrl(nextPage), { credentials: 'same-origin', headers: { Accept: 'application/json' } }, 12000, null)
        .then(function (reply) {
          if (seq !== state.seq) return null;
          var res = reply.res, json = reply.json;
          if (res.status === 401 || res.redirected) { location.href = '/login'; throw new Error('Logged out'); }
          if (!res.ok || !json.ok) throw new Error(json.error || 'Could not load keys.');
          return json;
        })
        .then(function (data) {
          tail.hidden = true;
          if (seq !== state.seq || !data) return;
          state.page = nextPage;
          state.pages = data.pages || state.pages;
          render(data, true);
        })
        .catch(function () { tail.hidden = true; toast('Couldn\u2019t load more keys', true); });
    }

    // ---- tabs / search
    function applyStatus(s) {
      state.status = s; state.rows = [];
      $$('button', tabs).forEach(function (b) {
        var on = (b.getAttribute('data-status') || '') === s;
        b.classList.toggle('active', on);
        b.setAttribute('aria-selected', on ? 'true' : 'false');
      });
      load(true);
    }
    on(tabs, 'click', 'button[data-status]', function () { applyStatus(this.getAttribute('data-status') || ''); });
    if (searchToggle) searchToggle.addEventListener('click', function () {
      var show = searchRow.hidden;
      searchRow.hidden = !show;
      searchToggle.setAttribute('aria-expanded', show ? 'true' : 'false');
      if (show) search.focus();
      else if (search.value) { search.value = ''; state.q = ''; load(true); }
    });
    var timer;
    search.addEventListener('input', function () {
      clearTimeout(timer);
      timer = setTimeout(function () { state.q = search.value.trim(); load(true); }, 250);
    });

    // ---- infinite scroll: the sentinel loads page 2, 3, \u2026 while visible
    if ('IntersectionObserver' in window && sentinel) {
      new IntersectionObserver(function (entries) {
        entries.forEach(function (entry) { if (entry.isIntersecting) loadMore(); });
      }, { rootMargin: '300px 0px' }).observe(sentinel);
    }

    // ---- select mode actions
    if (selectBtn) selectBtn.addEventListener('click', function () { setSelecting(true); });
    selCancel.addEventListener('click', function () { setSelecting(false); });
    copySel.addEventListener('click', function () {
      var keys = pickedKeys();
      if (!keys.length) return;
      copyText(keys.join('\n')).then(function () { toast(plural(keys.length, 'key', 'keys') + ' copied'); }, function () { toast('Copy failed', true); });
    });
    if (expSel) expSel.addEventListener('click', function () {
      var keys = pickedKeys();
      if (!keys.length) return;
      try {
        var blob = new Blob([keys.join('\n') + '\n'], { type: 'text/plain' });
        var a = el('a', { href: URL.createObjectURL(blob), download: 'anoy-keys.txt' });
        document.body.appendChild(a); a.click();
        setTimeout(function () { URL.revokeObjectURL(a.href); a.remove(); }, 400);
      } catch (e) { toast('Export failed', true); }
    });
    delSel.addEventListener('click', function () {
      var keys = pickedKeys();
      if (!keys.length) return;
      confirmDialog('Delete ' + plural(keys.length, 'key', 'keys') + '?',
        'They stop working immediately. Never-used keys are refunded. This cannot be undone.', 'Delete', true).then(function (ok) {
        if (!ok) return;
        setBusy(delSel, 'Deleting\u2026');
        var done = 0, failed = 0, refund = 0, lastError = '';
        // One at a time, through the same per-key delete as the row action.
        (function nextKey(i) {
          if (i >= keys.length) {
            clearBusy(delSel);
            if (failed) toast(done + ' deleted, ' + failed + ' not deleted. ' + lastError, true);
            else toast((done === 1 ? 'Key deleted' : done + ' keys deleted') + (refund ? ' \u00b7 refunded \u20b9' + refund : ''));
            setSelecting(false);
            afterChange();
            return;
          }
          post('/keys/resetall', { userkey: keys[i] }).then(function (res) {
            done += 1; refund += Number(res.refund_total) || 0;
          }, function (err) { failed += 1; lastError = err.message; }).then(function () { nextKey(i + 1); });
        })(0);
      });
    });

    // Deleting from the clean-up row or elsewhere: drop the cached lists.
    $$('.keys-cleanup form').forEach(function (f) { f.addEventListener('submit', clearKeysCache); });
    if ($('.alert', document)) clearKeysCache();

    // Deep link (?status=used): light the matching tab before the first load.
    try {
      var initial = new URLSearchParams(location.search).get('status') || '';
      if (initial) {
        if (initial === 'blocked') { state.blockedSeen = true; if (blockedTab) blockedTab.hidden = false; }
        $$('button', tabs).forEach(function (b) {
          var on = (b.getAttribute('data-status') || '') === initial;
          b.classList.toggle('active', on);
          b.setAttribute('aria-selected', on ? 'true' : 'false');
        });
        state.status = initial;
      }
    } catch (e) { /* no search */ }
    load(false);
  }

  /* ------------------------------------------------------ generate keys */
  function initGenerate() {
    var form = document.getElementById('generate-form');
    if (!form) return;
    var prices = {}, prefixes = {};
    try { prices = JSON.parse(form.getAttribute('data-prices') || '{}'); } catch (e) { /* keep empty */ }
    try { prefixes = JSON.parse(form.getAttribute('data-prefixes') || '{}'); } catch (e) { /* keep empty */ }
    var unlimited = form.getAttribute('data-unlimited') === '1';
    var saldo = Number(form.getAttribute('data-saldo') || 0);
    var min = Number(form.getAttribute('data-min') || 4), max = Number(form.getAttribute('data-max') || 10);
    // 2.3.6: a custom key is the whole key (HELLO), no USER-7D- prefix.
    var fullCustom = form.getAttribute('data-full-custom') === '1';
    // Duration is a group of radio cards; fall back to a <select> if present.
    var duration = {
      get value() {
        var r = form.querySelector('[name=duration]:checked') || form.querySelector('select[name=duration]');
        return r ? r.value : '';
      }
    };
    var devices = document.getElementById('max_devices');
    var count = document.getElementById('count');
    var customInput = document.getElementById('custom_key');
    var countField = document.getElementById('count-field');
    var customField = document.getElementById('custom-field');
    var prefixEl = document.getElementById('custom-prefix');
    var example = document.getElementById('key-example');
    var unitEl = document.getElementById('unit-price');
    var totalEl = document.getElementById('total-price');
    var balanceErr = document.getElementById('balance-error');
    var submit = document.getElementById('generate-submit');
    var barTotal = document.getElementById('gen-bar-total');
    var barCaption = document.getElementById('gen-bar-caption');
    var barBalance = document.getElementById('gen-bar-balance');
    var barSubmit = document.getElementById('gen-bar-submit');
    var genBar = $('.gen-bar', form);
    if (barTotal) document.body.classList.add('has-bottom-bar');
    // Hours | Days toggle: only the matching duration tiles stay visible.
    function currentUnit() {
      var r = form.querySelector('[name=unit]:checked');
      return r ? r.value : 'd';
    }
    function syncUnitTiles() {
      var u = currentUnit();
      var firstShown = null;
      $$('.choice[data-unit]', form).forEach(function (tile) {
        var show = tile.getAttribute('data-unit') === u;
        tile.hidden = !show;
        if (show && !firstShown) firstShown = tile;
      });
      var checked = form.querySelector('[name=duration]:checked');
      if ((!checked || checked.closest('.choice').hidden) && firstShown) {
        firstShown.querySelector('input').checked = true;
      }
    }
    if (form.querySelector('[name=unit]')) syncUnitTiles();
    var reqId = document.getElementById('request_id');
    if (reqId && !reqId.value) reqId.value = randomId();
    // Store only the opaque order ID in this tab, never the keys or form data.
    var pendingStorage = 'anoy.pending-key-order:' + form.getAttribute('data-account-id');
    var pendingId = '';
    var recovery = null;
    try { pendingId = sessionStorage.getItem(pendingStorage) || ''; } catch (e) { /* storage off */ }
    function clearPending() {
      pendingId = '';
      try { sessionStorage.removeItem(pendingStorage); } catch (e) { /* storage off */ }
      if (recovery && recovery.parentNode) recovery.parentNode.removeChild(recovery);
      recovery = null;
      form.dataset.submitting = '';
      clearBusy(submit); clearBusy(barSubmit);
      if (reqId) reqId.value = randomId();
      update();
    }
    function showRecovery() {
      if (!pendingId || recovery) return;
      recovery = el('section', { className: 'card', role: 'status', 'aria-live': 'polite' });
      var title = el('h2', { className: 'card-title' }, 'Check your last order');
      var detail = el('p', { className: 'card-sub' }, 'The previous order has not been confirmed here. Check its result before creating another.');
      var check = el('button', { type: 'button', className: 'btn btn-primary' }, 'Check request status');
      var dismiss = el('button', { type: 'button', className: 'btn btn-secondary' }, 'Start a new order');
      recovery.appendChild(title); recovery.appendChild(detail);
      recovery.appendChild(check); recovery.appendChild(dismiss);
      form.parentNode.insertBefore(recovery, form);
      update();
      check.addEventListener('click', function () {
        if (!pendingId) return;
        window.stop(); // Stops browser navigation, not a committed server write.
        var id = pendingId;
        setBusy(check, 'Checking…');
        requestJson('/keys/order-status?request_id=' + encodeURIComponent(id), {
          credentials: 'same-origin', headers: { Accept: 'application/json' }
        }, 12000).then(function (reply) {
          if (pendingId !== id) return;
          if (reply.res.status === 401 || reply.res.redirected) {
            detail.textContent = 'Session ended. Sign in again to check this order.';
            return;
          }
          if (!reply.res.ok || !reply.json || reply.json.ok !== true) throw new Error('Status unavailable.');
          if (reply.json.state === 'confirmed') {
            clearPending();
            toast('Order confirmed. Open Keys to see your new keys.', false, { persistent: true });
          } else if (reply.json.state === 'rejected') {
            clearPending();
            toast('The previous order was rejected. You can submit a new order.', true);
          } else {
            detail.textContent = 'No confirmed result yet. The request may still finish. Check again or inspect your keys before starting a new order.';
          }
        }).catch(function () {
          if (pendingId === id) detail.textContent = 'Could not check the order. Keep the reference and try checking again.';
        }).then(function () { clearBusy(check); });
      });
      dismiss.addEventListener('click', function () {
        confirmDialog('Start another order?', 'The earlier order may still have succeeded. Check your keys and balance first. A new order can create additional keys.', 'Start new order', false)
          .then(function (ok) { if (ok) { window.stop(); clearPending(); } });
      });
    }
    var orderRef = form.getAttribute('data-order-ref');
    var orderOutcome = form.getAttribute('data-order-outcome');
    if (pendingId && orderRef === pendingId && (orderOutcome === 'confirmed' || orderOutcome === 'rejected')) clearPending();
    else if (pendingId) showRecovery();
    window.addEventListener('pageshow', function (e) {
      if (!e.persisted) return;
      try { pendingId = sessionStorage.getItem(pendingStorage) || ''; } catch (err) { /* storage off */ }
      if (pendingId) showRecovery();
      else if (recovery) clearPending();
      else { form.dataset.submitting = ''; update(); }
    });
    form.addEventListener('submit', function (e) {
      if (!reqId) return;
      if (pendingId) { e.preventDefault(); showRecovery(); return; }
      pendingId = reqId.value;
      try { sessionStorage.setItem(pendingStorage, pendingId); } catch (err) { /* storage off */ }
      var submitted = pendingId;
      setTimeout(function () { if (pendingId === submitted) showRecovery(); }, 12000);
    }, true);

    function isCustom() { var r = form.querySelector('[name=custom]:checked'); return !!(r && r.value === '1'); }
    function inr(n) { return '₹' + Number(n || 0).toLocaleString('en-IN'); }
    function int(input, fallback) { var n = parseInt(input && input.value, 10); return isNaN(n) ? fallback : n; }
    function suffix() {
      var prefix = prefixes[duration.value] || '';
      var v = (customInput.value || '').toUpperCase().replace(/\s+/g, '');
      if (!fullCustom && prefix && v.indexOf(prefix) === 0) v = v.slice(prefix.length);
      return v;
    }
    function update() {
      var custom = isCustom();
      countField.hidden = custom;
      customField.hidden = !custom;
      var prefix = prefixes[duration.value] || '';
      if (prefixEl) prefixEl.textContent = prefix;
      var n = custom ? 1 : Math.max(0, int(count, 1));
      var d = Math.max(0, int(devices, 1));
      var unit = Number(prices[duration.value] || 0) * d;
      var total = unit * n;
      var s = custom ? suffix() : '';
      example.textContent = custom && fullCustom ? (s || '…') : prefix + (custom ? (s || '…') : 'XXXXX');
      unitEl.textContent = unlimited ? 'Free' : inr(unit);
      totalEl.textContent = unlimited ? 'Free · ' + n + ' key' + (n === 1 ? '' : 's') : inr(total);
      if (barTotal) barTotal.textContent = unlimited ? 'Free' : inr(total);
      if (barCaption) barCaption.textContent = n + (custom ? ' custom key' : n === 1 ? ' key' : ' keys');
      if (barBalance) {
        barBalance.hidden = unlimited;
        if (!unlimited) barBalance.textContent = 'Balance ₹' + Number(saldo).toLocaleString('en-IN');
      }
      var short = !unlimited && total > saldo;
      balanceErr.hidden = !short;
      if (genBar) genBar.classList.toggle('over', !!short);
      var validCustom = !custom || (fullCustom
        ? s.length >= min && s.length <= max && /^[A-Z0-9](?:[A-Z0-9-]*[A-Z0-9])?$/.test(s)
        : new RegExp('^[A-Z0-9]{' + min + ',' + max + '}$').test(s));
      var validCount = custom || (n >= 1 && n <= 100);
      submit.disabled = !!pendingId || short || !validCustom || !validCount || d < 1 || d > 100;
      if (barSubmit && barSubmit.dataset.busy !== '1') barSubmit.disabled = submit.disabled;
    }
    form.addEventListener('input', update);
    form.addEventListener('change', update);
    if (form.querySelector('[name=unit]')) form.addEventListener('change', function (e) {
      if (e.target && e.target.name === 'unit') { syncUnitTiles(); update(); }
    });
    update();
    var out = document.getElementById('generated-keys');
    if (out) out.scrollIntoView({ block: 'nearest' });
  }

  /* -------------------------------------------------------------- shell */
  // Fast navigation: the tab lights up on pointerdown, a thin top bar shows
  // after 120 ms, and internal pages are prefetched on pointerdown/touchstart
  // (Home/Keys/Settings also when idle). Never prefetched: /logout, downloads,
  // data-changing GETs and other sites.
  var NO_PREFETCH = /^\/(logout|keys\/(reset|resetall|deleteexp|deleteunused|download)|admin\/user\/delete|api\/|connect)(\/|$|\?)/i;
  var prefetched = {};
  function prefetchable(a) {
    if (!a || !a.href || a.hasAttribute('download') || a.hasAttribute('data-no-prefetch')) return null;
    if (a.target && a.target !== '_self') return null;
    var u;
    try { u = new URL(a.href, location.href); } catch (e) { return null; }
    if (u.origin !== location.origin || !/^https?:$/.test(u.protocol)) return null;
    if (NO_PREFETCH.test(u.pathname) || u.pathname === '/keys/order-status') return null;
    if (u.pathname === location.pathname && u.search === location.search) return null;
    return u.pathname + u.search;
  }
  var specRules = typeof HTMLScriptElement !== 'undefined' && HTMLScriptElement.supports && HTMLScriptElement.supports('speculationrules');
  function prefetch(path) {
    if (!path || prefetched[path] || NO_PREFETCH.test(path)) return;
    prefetched[path] = 1;
    if (specRules) {
      var s = document.createElement('script');
      s.type = 'speculationrules';
      s.textContent = JSON.stringify({ prefetch: [{ source: 'list', urls: [path], eagerness: 'immediate' }] });
      document.head.appendChild(s);
    } else {
      var l = document.createElement('link');
      l.rel = 'prefetch'; l.href = path;
      document.head.appendChild(l);
    }
  }
  var progress = (function () {
    var bar, timer, deadline, notice;
    function stop() {
      clearTimeout(timer); clearTimeout(deadline);
      if (bar) bar.classList.remove('run');
      if (notice && notice.parentNode) notice.parentNode.removeChild(notice);
      notice = null;
    }
    return {
      start: function () {
        stop();
        bar = bar || $('.nav-progress');
        if (!bar) return;
        timer = setTimeout(function () { bar.classList.add('run'); }, 120);
        deadline = setTimeout(function () {
          bar.classList.remove('run');
          notice = toast('Still waiting for the server. If you submitted a change, check its result before trying again.', true, { persistent: true });
          var cancel = el('button', { type: 'button', className: 'btn btn-secondary btn-sm' }, 'Stop waiting');
          cancel.addEventListener('click', function () { window.stop(); stop(); });
          notice.appendChild(cancel);
        }, 32000);
      },
      stop: stop
    };
  })();
  function initShell() {
    function onPress(e) {
      var a = e.target.closest && e.target.closest('a[href]');
      if (!a) return;
      prefetch(prefetchable(a));
      var tab = a.closest('.tabbar, .rail');
      if (tab && !a.classList.contains('tab-cta')) {
        $$('a.active', tab).forEach(function (x) { x.classList.remove('active'); });
        a.classList.add('active');
      }
    }
    document.addEventListener('pointerdown', onPress, { passive: true });
    document.addEventListener('touchstart', onPress, { passive: true });
    document.addEventListener('click', function (e) {
      if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
      var a = e.target.closest && e.target.closest('a[href]');
      if (!a || a.hasAttribute('download') || (a.target && a.target !== '_self')) return;
      var u;
      try { u = new URL(a.href, location.href); } catch (err) { return; }
      if (u.origin !== location.origin || /\/keys\/download/.test(u.pathname)) return;
      if (u.pathname === location.pathname && u.search === location.search && u.hash) return;
      progress.start();
    });
    document.addEventListener('submit', function (e) {
      // Runs after the form handlers: a cancelled submit shows no bar.
      setTimeout(function () { if (!e.defaultPrevented && e.target.getAttribute('method') === 'post' && !e.target.hasAttribute('data-ajax')) progress.start(); }, 0);
    });
    window.addEventListener('pageshow', function () {
      progress.stop();
      // Restore the real active tab after back/forward.
      $$('.tabbar a.active, .rail a.active').forEach(function (x) { if (x.getAttribute('data-was-active') !== '1') x.classList.remove('active'); });
      $$('[data-was-active="1"]').forEach(function (x) { x.classList.add('active'); });
    });
    $$('.tabbar a.active, .rail a.active').forEach(function (x) { x.setAttribute('data-was-active', '1'); });

    // Idle prefetch of the three main pages.
    if ($('.tabbar')) {
      var idle = window.requestIdleCallback || function (fn) { return setTimeout(fn, 1200); };
      idle(function () { ['/dashboard', '/keys', '/settings'].forEach(function (p) { if (p !== location.pathname) prefetch(p); }); });
    }

    // Offline: one persistent toast until the connection is back.
    var offlineToast = null;
    function net() {
      if (!navigator.onLine && !offlineToast) {
        offlineToast = toast('You\u2019re offline. Changes can\u2019t be saved.', true, { persistent: true, icon: 'wifi-off' });
      } else if (navigator.onLine && offlineToast) {
        if (offlineToast.parentNode) offlineToast.parentNode.removeChild(offlineToast);
        offlineToast = null;
      }
    }
    window.addEventListener('online', net);
    window.addEventListener('offline', net);
    if (navigator.onLine === false) net();

    // Autofocus only with a mouse / trackpad (a phone keyboard would cover the form).
    var auto = $('[data-autofocus]');
    if (auto && window.matchMedia && window.matchMedia('(pointer: fine)').matches) auto.focus();

    // Keyboard open on a phone: hide the bottom bars so the field stays visible.
    var vv = window.visualViewport;
    if (vv) {
      var base = window.innerHeight;
      vv.addEventListener('resize', function () {
        if (vv.height > base) base = vv.height;
        document.body.classList.toggle('kb-open', base - vv.height > 140);
      });
    }
  }

  function ready(fn) {
    if (document.readyState !== 'loading') fn(); else document.addEventListener('DOMContentLoaded', fn);
  }
  function initTheme() {
    var root = document.documentElement;
    var controls = $$('[data-theme-toggle]');
    var choices = $$('[data-theme-choice]');
    var media = window.matchMedia('(prefers-color-scheme: light)');
    var preference = root.dataset.themePref;
    function apply(pref, persist) {
      preference = ['system','light','dark'].indexOf(pref) >= 0 ? pref : 'system';
      var effective = preference === 'system' ? (media.matches ? 'light' : 'dark') : preference;
      root.dataset.themePref = preference;
      root.dataset.theme = effective;
      if (persist) {
        try { localStorage.removeItem('anoy.theme'); } catch(e) {}
        try {
          document.cookie = 'anoy_theme=' + preference + '; Path=/; Max-Age=31536000; SameSite=Lax' + (location.protocol === 'https:' ? '; Secure' : '');
        } catch(e) {}
      }
      var meta = $('meta[name="theme-color"]');
      if (meta) meta.content = getComputedStyle(root).getPropertyValue('--bg').trim();
      choices.forEach(function (c) { c.checked = c.value === preference; });
      controls.forEach(function (b) {
        var label = effective === 'light' ? 'Switch to dark mode' : 'Switch to light mode';
        b.title = label;
        b.setAttribute('aria-label', label);
      });
    }
    apply(preference, false);
    choices.forEach(function (choice) {
      choice.addEventListener('change', function () { if (choice.checked) apply(choice.value, true); });
    });
    controls.forEach(function (b) {
      b.addEventListener('click', function () { apply(root.dataset.theme === 'light' ? 'dark' : 'light', true); });
    });
    function followSystem() { if (preference === 'system') apply('system', false); }
    if (media.addEventListener) media.addEventListener('change', followSystem);
    else if (media.addListener) media.addListener(followSystem);
  }
  ready(function () {
    initTheme();
    var caption = $('[data-page-caption]');
    var heading = $('.page-title');
    var bar = $('.topbar');
    if (caption && heading && bar && typeof IntersectionObserver === 'function') {
      caption.textContent = heading.textContent.trim();
      document.body.classList.add('qd-has-page-heading');
      function updateCaption() {
        document.body.classList.toggle('qd-heading-scrolled',
          heading.getBoundingClientRect().bottom <= bar.getBoundingClientRect().bottom);
      }
      updateCaption();
      var observer = new IntersectionObserver(updateCaption, {rootMargin:'-54px 0px 0px 0px',threshold:[0,1]});
      observer.observe(heading);
      window.addEventListener('resize', updateCaption);
    }
    initGeneric();
    initShell();
    initKeysList();
    initGenerate();
  });

  window.AnoyUI = { icon: icon, toast: toast, confirm: confirmDialog, setBusy: setBusy, clearBusy: clearBusy, post: post };
})();
