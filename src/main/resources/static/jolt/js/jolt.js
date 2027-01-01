/* Jolt site scripts. Everything here is progressive enhancement: the pages are complete server-rendered HTML. */
(function () {
  'use strict';
  document.documentElement.classList.add('js');
  var $ = function (s, r) { return (r || document).querySelector(s); };
  var $$ = function (s, r) { return Array.prototype.slice.call((r || document).querySelectorAll(s)); };

  /* ---------- theme switch (the early script in the layout already set data-theme) ---------- */
  var themeBtn = $('#theme-toggle');
  if (themeBtn) themeBtn.addEventListener('click', function () {
    var next = document.documentElement.dataset.theme === 'light' ? 'dark' : 'light';
    document.documentElement.dataset.theme = next;
    try { localStorage.setItem('jolt-theme', next); } catch (e) {}
    var m = $('meta[name="theme-color"]');
    if (m) m.setAttribute('content', next === 'light' ? '#faf8f5' : '#0c0d10');
  });

  /* ---------- hero: a grid of dots that light up around the mouse ---------- */
  function dots(hero) {
    var canvas = $('.hero-dots', hero), c = canvas.getContext('2d'), still = matchMedia('(prefers-reduced-motion: reduce)');
    var GAP = 24, w, h, texts, rest, lit, mouse = null, frame = 0;
    if (!c || !window.ResizeObserver) return;
    hero.classList.add('live');

    function within(v) { return Math.max(0, Math.min(1, v)); }
    function measure() {
      var box = hero.getBoundingClientRect(), scale = Math.min(2, window.devicePixelRatio || 1), css = getComputedStyle(hero);
      w = hero.clientWidth; h = hero.clientHeight;
      canvas.width = w * scale; canvas.height = h * scale;
      c.setTransform(scale, 0, 0, scale, 0, 0);
      rest = css.getPropertyValue('--border-strong'); lit = css.getPropertyValue('--b');
      texts = $$('.hero-head, .layers p', hero).map(function (n) {
        var r = n.getBoundingClientRect();
        return { left: r.left - box.left, right: r.right - box.left, top: r.top - box.top, bottom: r.bottom - box.top };
      });
    }
    // 0 on a text and 1 a little away from it, so that the dots leave room for the words
    function room(x, y) {
      return texts.reduce(function (least, b) {
        return Math.min(least, within(Math.hypot(Math.max(b.left - x, 0, x - b.right), Math.max(b.top - y, 0, y - b.bottom)) / 60));
      }, 1);
    }
    function dot(x, y, r, color, alpha) {
      c.globalAlpha = alpha; c.fillStyle = color;
      c.beginPath(); c.arc(x, y, r, 0, 7); c.fill();
    }
    function draw() {
      frame = 0;
      c.clearRect(0, 0, w, h);
      for (var y = (h % GAP) / 2; y < h; y += GAP) {
        for (var x = (w % GAP) / 2; x < w; x += GAP) {
          var free = room(x, y), light = mouse ? within(1 - Math.hypot(x - mouse.x, y - mouse.y) / 100) : 0;
          if (!free) continue;
          dot(x, y, 1.2, rest, free * 0.8);
          if (light > 0.02) dot(x, y, 1.2 + 2 * light, lit, free * light * 0.9);
        }
      }
    }
    function redraw() { if (!frame) frame = requestAnimationFrame(draw); }
    function update() {
      cancelAnimationFrame(frame);
      if (!hero.isConnected) { size.disconnect(); theme.disconnect(); return; } // another page took its place
      measure(); draw();
    }
    var size = new ResizeObserver(update), theme = new MutationObserver(update);
    size.observe(hero);
    theme.observe(document.documentElement, { attributes: true, attributeFilter: ['data-theme'] });
    if (document.fonts) document.fonts.ready.then(update);
    hero.addEventListener('pointermove', function (e) {
      if (e.pointerType !== 'mouse' || still.matches) return;
      var box = hero.getBoundingClientRect();
      mouse = { x: e.clientX - box.left, y: e.clientY - box.top };
      redraw();
    });
    hero.addEventListener('pointerleave', function () { mouse = null; redraw(); });
  }

  /* ---------- jpack page: the name updates itself, only one letter of it at a time ---------- */
  function swapping(mark) {
    var letters = $$('.letter', mark), order = [1, 3, 0, 4, 2], turn = 0, last = 0;
    var still = matchMedia('(prefers-reduced-motion: reduce)');
    function swap(letter) {
      if (still.matches || Date.now() - last < 900) return;
      last = Date.now();
      letter.classList.remove('swap');
      letter.getBoundingClientRect(); // so that the same letter can start over
      letter.classList.add('swap');
    }
    letters.forEach(function (letter) { letter.addEventListener('pointerenter', function () { swap(letter); }); });
    var timer = setInterval(function () {
      if (!mark.isConnected) clearInterval(timer); // another page took its place
      else if (!document.hidden) swap(letters[order[turn++ % order.length]]);
    }, 2800);
  }

  /* ---------- tiny syntax highlighter (java, js, html, bash) ---------- */
  var KW = /^(abstract|assert|async|await|boolean|break|byte|case|catch|char|class|const|continue|default|do|double|else|enum|extends|final|finally|float|for|function|if|implements|import|instanceof|int|interface|let|long|new|null|of|package|private|protected|public|record|return|short|static|super|switch|this|throw|throws|try|typeof|var|void|while|yield|true|false)$/;
  function esc(s) { return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;'); }
  function span(c, s) { return '<span class="' + c + '">' + esc(s) + '</span>'; }

  function hlCode(src) {
    var re = /(\/\/[^\n]*|\/\*[\s\S]*?\*\/)|("""[\s\S]*?"""|"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*'|`(?:\\.|[^`\\])*`)|(\b\d[\d_.]*\b)|(@?[A-Za-z_$][\w$]*)(\s*\()?/g;
    var out = '', last = 0, m;
    while ((m = re.exec(src))) {
      out += esc(src.slice(last, m.index));
      if (m[1]) out += span('c', m[1]);
      else if (m[2]) {
        if (m[2].slice(0, 3) === '"""') {
          // a Java text block: the quotes are a string, the HTML inside gets markup colours
          var body = m[2].slice(3, -3);
          out += span('s', '"""') + (body.indexOf('<') >= 0 ? hlMarkup(body) : span('s', body)) + span('s', '"""');
        } else out += span('s', m[2]);
      }
      else if (m[3]) out += span('n', m[3]);
      else if (m[4]) {
        if (KW.test(m[4])) out += span('k', m[4]);
        else if (m[5]) out += span('f', m[4]);
        else out += esc(m[4]);
        if (m[5]) out += esc(m[5]);
      }
      last = re.lastIndex;
    }
    return out + esc(src.slice(last));
  }

  function hlMarkup(src) {
    var re = /(<!--[\s\S]*?-->)|(<\/?[A-Za-z][^>]*>)/g, out = '', last = 0, m;
    while ((m = re.exec(src))) {
      out += esc(src.slice(last, m.index));
      if (m[1]) out += span('c', m[1]);
      else {
        // attribute values first: wrapping the tag name afterwards adds a class="..." that must not be matched
        out += esc(m[2])
          .replace(/"([^"]*)"/g, function (_, v) { return '<span class="s">"' + v + '"</span>'; })
          .replace(/^(&lt;\/?)([A-Za-z][\w-]*)/, '$1<span class="k">$2</span>');
      }
      last = re.lastIndex;
    }
    return out + esc(src.slice(last));
  }

  function hlShell(src) {
    return src.split('\n').map(function (l) {
      var i = l.indexOf('#');
      return i >= 0 ? esc(l.slice(0, i)) + span('c', l.slice(i)) : esc(l);
    }).join('\n');
  }

  var LABELS = { java: 'Java', js: 'JavaScript', html: 'HTML', xml: 'XML', bash: 'Shell', powershell: 'PowerShell', text: '' };

  /* ---------- the page scrolls inside #scroller, so keep the window itself (and the navbar) in place ---------- */
  var resetRoot = function () { window.scrollTo(0, 0); document.documentElement.scrollTop = 0; document.body.scrollTop = 0; };
  window.addEventListener('load', resetRoot);
  window.addEventListener('hashchange', resetRoot);

  /* ---------- mobile navigation: a sidebar from the right over a dimmed page ---------- */
  var toggle = $('.nav-toggle'), links = $('nav .links'), backdrop = $('#nav-backdrop');
  var setMenuOpen = function (open) {
    if (!toggle || !links) return;
    links.classList.toggle('open', open);
    toggle.classList.toggle('open', open);
    if (backdrop) backdrop.classList.toggle('open', open);
    document.body.classList.toggle('menu-open', open);
    toggle.setAttribute('aria-expanded', open ? 'true' : 'false');
  };
  if (toggle && links) {
    toggle.addEventListener('click', function () { setMenuOpen(!links.classList.contains('open')); });
    if (backdrop) backdrop.addEventListener('click', function () { setMenuOpen(false); });
    links.addEventListener('click', function (e) { if (e.target.closest('a')) setMenuOpen(false); });
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Escape' && links.classList.contains('open')) { setMenuOpen(false); toggle.focus(); }
    });
    // growing the window past the breakpoint must not leave the page locked
    window.addEventListener('resize', function () { if (window.innerWidth > 1000) setMenuOpen(false); });
  }

  /* ---------- docs search: the field opens a window that lists what fits while you type ---------- */
  function finder(box) {
    var input = $('input', box), list = $('.hits', box), status = $('[role="status"]', box);
    var address = $('form', box).getAttribute('action'); // each of the two docs has its own
    var asked = '', timer = 0, asking = null, options = [], at = -1, pressed = null;

    function pick(i) {
      if (options[at]) options[at].setAttribute('aria-selected', 'false');
      at = i;
      if (options[at]) { options[at].setAttribute('aria-selected', 'true'); input.setAttribute('aria-activedescendant', options[at].id); }
      else input.removeAttribute('aria-activedescendant');
    }
    function show(content, words) {
      asked = words;
      list.replaceChildren.apply(list, content);
      list.scrollTop = 0;
      var ul = $('ul', list);
      options = $$('a', list);
      if (ul) { ul.id = 'found'; ul.setAttribute('role', 'listbox'); ul.setAttribute('aria-label', 'Found in the docs'); }
      $$('li', list).forEach(function (li) { li.setAttribute('role', 'presentation'); });
      options.forEach(function (a, i) { a.id = 'found-' + i; a.tabIndex = -1; a.setAttribute('role', 'option'); a.setAttribute('aria-selected', 'false'); });
      input.setAttribute('aria-expanded', ul ? 'true' : 'false');
      at = -1;
      pick(0);
      status.textContent = !words ? '' : options.length ? options.length + (options.length === 1 ? ' result' : ' results') : list.textContent.trim();
    }
    function ask() {
      var words = input.value.trim();
      if (asking) asking.abort();
      asking = null;
      if (words === asked) return;
      if (!words) { show([], ''); return; }
      var mine = asking = new AbortController();
      // these headers ask for the list alone, without the page around it
      fetch(address + '?q=' + encodeURIComponent(words), { headers: { 'HX-Request': 'true', 'HX-Target': 'div#results' }, signal: mine.signal })
        .then(function (res) { if (!res.ok) throw new Error('no answer'); return res.text(); })
        .then(function (html) {
          if (mine !== asking) return; // typed on
          show(Array.from($('#results', new DOMParser().parseFromString(html, 'text/html')).childNodes), words);
        })
        .catch(function () {
          if (mine !== asking) return;
          var p = document.createElement('p');
          p.textContent = 'The search does not answer right now. Please try again in a moment.';
          show([p], words);
          asked = ''; // so that the same words can be asked again
        });
    }

    input.setAttribute('role', 'combobox');
    input.setAttribute('aria-autocomplete', 'list');
    input.setAttribute('aria-controls', 'found');
    input.setAttribute('aria-expanded', 'false');
    input.addEventListener('input', function () { clearTimeout(timer); timer = setTimeout(ask, 120); });
    input.addEventListener('keydown', function (e) {
      if (e.isComposing) return;
      if (e.key === 'Escape') { e.preventDefault(); box.close(); } // a search field would only empty itself
      if (!options.length) return;
      if (e.key === 'ArrowDown' || e.key === 'ArrowUp') {
        e.preventDefault();
        pick((at + (e.key === 'ArrowDown' ? 1 : -1) + options.length) % options.length);
        options[at].scrollIntoView({ block: 'nearest' });
      }
      // if the list is not up to date yet, Enter opens the search page with the words instead
      if (e.key === 'Enter' && options[at] && input.value.trim() === asked) { e.preventDefault(); options[at].click(); }
    });
    list.addEventListener('mousemove', function (e) {
      var i = options.indexOf(e.target.closest('a'));
      if (i >= 0 && i !== at) pick(i);
    });
    list.addEventListener('click', function (e) {
      var a = e.target.closest('a');
      if (!a || e.ctrlKey || e.metaKey || e.shiftKey) return;
      box.close();
      if (a.pathname !== location.pathname || a.hash) return;
      e.preventDefault(); // this very page: the browser would load it again
      if (location.hash) history.pushState(null, '', a.pathname);
      scroller.scrollTop = 0;
    });
    $('button', box).addEventListener('click', function () { box.close(); });
    // a click beside the window closes it, but not the end of a selection that was dragged out of the field
    box.addEventListener('mousedown', function (e) { pressed = e.target; });
    box.addEventListener('click', function (e) { if (e.target === box && pressed === box) box.close(); });
  }
  function openFinder() {
    var box = $('.finder');
    if (!box || !box.showModal) return false;
    if (!box.open) box.showModal();
    $('input', box).focus();
    $('input', box).select();
    return true;
  }
  document.addEventListener('keydown', function (e) {
    if (!(e.ctrlKey || e.metaKey) || e.altKey || e.shiftKey || e.key.toLowerCase() !== 'k') return;
    var field = $('.find-form input'); // the one on the search page, which has no window
    if (openFinder()) e.preventDefault();
    else if (field && !field.closest('dialog')) { e.preventDefault(); field.focus(); field.select(); }
  });

  /* ---------- everything that belongs to the page content: run again after each swap ---------- */
  function initPage() {
    $$('.code[data-lang]').forEach(function (box) {
      var lang = box.getAttribute('data-lang'), codeEl = $('code', box);
      if (!codeEl) return;
      var raw = codeEl.textContent.replace(/\n$/, '');
      codeEl.innerHTML = (lang === 'html' || lang === 'xml') ? hlMarkup(raw)
        : (lang === 'bash' || lang === 'powershell') ? hlShell(raw)
        : lang === 'text' ? esc(raw) : hlCode(raw);

      var cap = document.createElement('div');
      cap.className = 'cap';
      var label = box.getAttribute('data-file') || LABELS[lang] || lang;
      cap.innerHTML = '<span></span>';
      cap.firstChild.textContent = label;
      var btn = document.createElement('button');
      btn.type = 'button'; btn.className = 'copy'; btn.textContent = 'Copy';
      btn.addEventListener('click', function () {
        if (navigator.clipboard) navigator.clipboard.writeText(raw);
        btn.textContent = 'Copied';
        setTimeout(function () { btn.textContent = 'Copy'; }, 1300);
      });
      cap.appendChild(btn);
      box.insertBefore(cap, box.firstChild);
    });


    /* ---------- docs tables: they must stay inside their column ---------- */
    // long names may wrap after . ( _ or /, never in the middle of a word
    $$('.doc td code').forEach(function (c) {
      if (c.children.length) return;
      var parts = c.textContent.split(/([.(_\/]+)/);
      if (parts.length < 3) return;
      c.textContent = '';
      parts.forEach(function (part, i) {
        c.appendChild(document.createTextNode(part));
        if (i % 2 && parts[i + 1] && parts[i + 1].charAt(0) !== ')') c.appendChild(document.createElement('wbr'));
      });
    });
    $$('.doc table').forEach(function (table) {
      var box = document.createElement('div');
      box.className = 'table-wrap';
      table.parentNode.insertBefore(box, table);
      box.appendChild(table);
    });

    /* ---------- docs search ---------- */
    var find = $('.find');
    if (find && $('.finder').showModal) {
      finder($('.finder'));
      if (/Mac|iP(hone|ad)/.test(navigator.platform)) $('kbd', find).textContent = '\u2318 K';
      find.addEventListener('click', function (e) {
        if (!e.ctrlKey && !e.metaKey && !e.shiftKey && openFinder()) e.preventDefault();
      });
    }

    var hero = $('.hero');
    if (hero) dots(hero);

    var mark = $('.jmark');
    if (mark) swapping(mark);

    /* ---------- projects page: show only the projects that use a feature ---------- */
    var filters = $$('.proj-filter button');
    filters.forEach(function (b) {
      b.addEventListener('click', function () {
        var repos = b.getAttribute('data-repos');
        filters.forEach(function (x) { x.classList.toggle('on', x === b); x.setAttribute('aria-pressed', x === b ? 'true' : 'false'); });
        $$('.proj-list > li').forEach(function (li) { li.hidden = !!repos && repos.split(' ').indexOf(li.id) < 0; });
      });
    });

    /* ---------- feature explorer (jpack page) ---------- */
    var ex = $('[data-explorer]');
    if (ex) {
      var items = $$('.fitem', ex), panels = $$('.fpanel', ex);
      var show = function (i) {
        items.forEach(function (b, k) { b.classList.toggle('on', k === i); b.setAttribute('aria-selected', k === i ? 'true' : 'false'); });
        panels.forEach(function (p, k) { p.hidden = k !== i; });
      };
      items.forEach(function (b, i) { b.addEventListener('click', function () { show(i); }); });
      show(0);
    }

    /* ---------- changelog: filter by type ---------- */
    var clFilter = $('.cl-filter');
    if (clFilter) {
      var clButtons = $$('button', clFilter), clSecs = $$('.cl .sec'), clRels = $$('.cl .rel');
      clButtons.forEach(function (b) {
        b.addEventListener('click', function () {
          var kind = b.getAttribute('data-kind');
          clButtons.forEach(function (x) { x.classList.toggle('on', x === b); });
          clSecs.forEach(function (s) { s.hidden = kind !== 'all' && s.getAttribute('data-kind') !== kind; });
          clRels.forEach(function (r) { r.hidden = !$$('.sec', r).some(function (s) { return !s.hidden; }); });
        });
      });
    }

    /* ---------- docs: keep the current page's link in view (direct visits, Previous / Next) ---------- */
    var side = $('.side'), current = side && $('a.on', side);
    if (current) {
      var box = side.getBoundingClientRect(), link = current.getBoundingClientRect();
      // only the sidebar moves: scrollIntoView() would scroll the page as well
      if (link.top < box.top || link.bottom > box.bottom) side.scrollTop += link.top - box.top - (box.height - link.height) / 2;
    }

    /* ---------- docs: table of contents + active section ---------- */
    var toc = $('.toc .toclinks'), article = $('.doc');
    if (toc && article) {
      var heads = $$('h2[id]', article);
      heads.forEach(function (h) {
        var a = document.createElement('a');
        a.href = '#' + h.id; a.textContent = h.textContent;
        toc.appendChild(a);
      });
      if (!heads.length) { toc.parentNode.style.display = 'none'; }
    }
  }

  /* ---------- page-to-page navigation without a full reload ----------
     A normal link click unloads the page and paints a blank frame before the next one (a white flash in some
     browsers). Instead the next page is fetched and only #scroller (page + footer) is swapped; the navbar never
     goes away. Anything unusual falls back to a normal navigation, so this is purely an enhancement. */
  var scroller = $('#scroller');
  var navToken = 0;
  var shown = location.pathname + location.search; // the page currently in #scroller

  function sameOriginLink(a, e) {
    if (!a || !a.href || e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return false;
    if (a.target && a.target !== '_self') return false;
    if (a.hasAttribute('download') || a.origin !== location.origin) return false;
    // same page, only the #fragment differs: the browser handles it (scrolling to the element)
    if (a.pathname === location.pathname && a.search === location.search) return false;
    return true;
  }

  function swapPage(doc, url, push) {
    document.title = doc.title;
    ['meta[name="description"]', 'meta[name="robots"]', 'link[rel="canonical"]', 'meta[property^="og:"]', 'meta[name^="twitter:"]']
      .forEach(function (sel) {
        $$(sel, document.head).forEach(function (n) { n.remove(); });
        $$(sel, doc.head).forEach(function (n) { document.head.appendChild(document.importNode(n, true)); });
      });
    $$('script[type="application/ld+json"]', document.head).forEach(function (n) { n.remove(); });
    $$('script[type="application/ld+json"]', doc.head).forEach(function (n) { document.head.appendChild(document.importNode(n, true)); });

    // navbar: keep the element (and its listeners), only move the "current page" mark. The version and the link to GitHub
    // belong to Jolt or to jpack, so those come from the new page
    var right = $('nav .right'), gh = $('.gh', right), chip = $('.chip', right), newChip = $('nav .chip', doc);
    if (chip) chip.remove();
    if (newChip) right.insertBefore(document.importNode(newChip, true), gh);
    gh.replaceWith(document.importNode($('nav .gh', doc), true));
    $('nav .links .drawer-only').replaceWith(document.importNode($('nav .links .drawer-only', doc), true));
    var fresh = $$('nav .links a', doc);
    $$('nav .links a').forEach(function (a) {
      var match = fresh.filter(function (b) { return b.getAttribute('href') === a.getAttribute('href'); })[0];
      a.className = match ? match.className : '';
    });
    setMenuOpen(false);

    // the docs sidebar is part of the swapped content, so carry its scroll position over to the new one
    var side = $('.side', scroller), sideTop = side ? side.scrollTop : 0;
    var next = $('#scroller', doc);
    if (!swapAround(scroller, next)) scroller.innerHTML = next.innerHTML;
    side = $('.side', scroller);
    if (side) side.scrollTop = sideTop;
    if (push) history.pushState(null, '', url);
    shown = location.pathname + location.search;
    var target = location.hash && document.getElementById(decodeURIComponent(location.hash.slice(1)));
    if (target) target.scrollIntoView(); else scroller.scrollTop = 0;
    resetRoot();
    initPage();
  }

  // From one docs page to another the switch between the two docs stays where it is, and the new page is put around it.
  // It can slide to its other state that way: a new element would jump there, and one that is taken out and put back
  // forgets the pointer over it. False if one of the two pages has no switch
  function swapAround(here, there) {
    var kept = $('.books', here), twin = $('.books', there), levels = [];
    if (!kept || !twin) return false;
    for (var a = kept, b = twin; a !== here && b !== there; a = a.parentNode, b = b.parentNode) levels.unshift([a, b]);
    if (a !== here || b !== there) return false; // not built the same way
    levels.forEach(function (level) {
      var stays = level[0], parent = stays.parentNode;
      var nodes = Array.prototype.slice.call(level[1].parentNode.childNodes), at = nodes.indexOf(level[1]);
      Array.prototype.slice.call(parent.childNodes).forEach(function (n) { if (n !== stays) n.remove(); });
      nodes.slice(0, at).forEach(function (n) { parent.insertBefore(n, stays); });
      nodes.slice(at + 1).forEach(function (n) { parent.appendChild(n); });
      if (stays !== kept) stays.className = level[1].className; // the search page has one column less
    });
    var now = $$('a', twin);
    $$('a', kept).forEach(function (link, i) {
      link.className = now[i].className;
      link.setAttribute('aria-current', now[i].getAttribute('aria-current'));
    });
    return true;
  }

  function go(url, push) {
    var token = ++navToken;
    fetch(url, { headers: { 'X-Requested-With': 'jolt-nav' }, credentials: 'same-origin' })
      .then(function (res) {
        var type = res.headers.get('content-type') || '';
        if (!res.ok || type.indexOf('text/html') < 0) throw new Error('not a page');
        return res.text().then(function (html) { return { html: html, url: res.url }; });
      })
      .then(function (r) {
        if (token !== navToken) return; // a newer click won
        var doc = new DOMParser().parseFromString(r.html, 'text/html');
        if (!$('#scroller', doc)) throw new Error('not a Jolt page');
        var finalUrl = new URL(r.url);
        var target = finalUrl.pathname + finalUrl.search + (finalUrl.hash || new URL(url, location.href).hash);
        swapPage(doc, target, push);
      })
      .catch(function () { location.href = url; }); // errors, 404s and odd responses get a real page load
  }

  if (scroller && window.fetch && window.DOMParser && window.history && history.pushState) {
    document.addEventListener('click', function (e) {
      var a = e.target.closest && e.target.closest('a');
      if (sameOriginLink(a, e)) { e.preventDefault(); go(a.href, true); }
    });
    window.addEventListener('popstate', function () {
      // a #fragment change fires popstate too, but there is nothing to load for it
      if (location.pathname + location.search !== shown) go(location.href, false);
    });
  }

  initPage();
})();
