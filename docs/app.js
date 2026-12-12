/* Wafeer landing page — no dependencies. */
(function () {
  'use strict';
  var root = document.documentElement;
  var reduceMotion = window.matchMedia('(prefers-reduced-motion: reduce)');

  /* ---------- theme ---------- */
  var themeBtn = document.getElementById('themeBtn');
  var themeIcon = document.getElementById('themeIcon');
  function paintTheme() {
    var dark = root.dataset.theme === 'dark';
    if (themeIcon) themeIcon.textContent = dark ? 'light_mode' : 'dark_mode';
    if (themeBtn) themeBtn.setAttribute('aria-label', dark ? 'Switch to light theme' : 'Switch to dark theme');
  }
  paintTheme();
  if (themeBtn) {
    themeBtn.addEventListener('click', function () {
      var next = root.dataset.theme === 'dark' ? 'light' : 'dark';
      root.dataset.theme = next;
      try { localStorage.setItem('wafeer-theme', next); } catch (e) {}
      paintTheme();
    });
  }

  /* ---------- language ---------- */
  var langButtons = document.querySelectorAll('[data-lang]');
  function paintLang(lang) {
    root.lang = lang;
    root.dir = lang === 'ar' ? 'rtl' : 'ltr';
    langButtons.forEach(function (b) {
      var on = b.dataset.lang === lang;
      b.classList.toggle('is-on', on);
      b.setAttribute('aria-pressed', on ? 'true' : 'false');
    });
    document.title = lang === 'ar'
      ? 'وفير · Wafeer — ميزانية يومية تقدر تلتزم بيها'
      : 'Wafeer · وفير — a daily budget you can keep';
  }
  langButtons.forEach(function (b) {
    b.addEventListener('click', function () {
      var lang = b.dataset.lang;
      try { localStorage.setItem('wafeer-lang', lang); } catch (e) {}
      paintLang(lang);
      if (window.__wafeerStrip) window.__wafeerStrip.measure();
    });
  });
  if (root.lang === 'ar') paintLang('ar');

  /* ---------- mobile nav ---------- */
  var navToggle = document.getElementById('navToggle');
  var mobileNav = document.getElementById('mobileNav');
  if (navToggle && mobileNav) {
    navToggle.addEventListener('click', function () {
      var open = mobileNav.hasAttribute('hidden');
      if (open) mobileNav.removeAttribute('hidden'); else mobileNav.setAttribute('hidden', '');
      navToggle.setAttribute('aria-expanded', open ? 'true' : 'false');
      navToggle.querySelector('.material-symbols-rounded').textContent = open ? 'close' : 'menu';
    });
    mobileNav.addEventListener('click', function (e) {
      if (e.target.closest('a')) {
        mobileNav.setAttribute('hidden', '');
        navToggle.setAttribute('aria-expanded', 'false');
        navToggle.querySelector('.material-symbols-rounded').textContent = 'menu';
      }
    });
  }

  /* ---------- scroll spy ---------- */
  var navLinks = Array.prototype.slice.call(document.querySelectorAll('.nav a'));
  var sections = navLinks.map(function (a) { return document.querySelector(a.getAttribute('href')); }).filter(Boolean);
  if ('IntersectionObserver' in window && sections.length) {
    var spy = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        navLinks.forEach(function (a) {
          var href = a.getAttribute('href');
          if (entry.isIntersecting) a.classList.toggle('is-current', href === '#' + entry.target.id);
          else if (a.classList.contains('is-current') && href === '#' + entry.target.id) a.classList.remove('is-current');
        });
      });
    }, { rootMargin: '-45% 0px -50% 0px' });
    sections.forEach(function (s) { spy.observe(s); });
  }

  /* ---------- reveal ---------- */
  var reveals = document.querySelectorAll('.reveal');
  if ('IntersectionObserver' in window && !reduceMotion.matches) {
    var io = new IntersectionObserver(function (entries) {
      entries.forEach(function (entry) {
        if (entry.isIntersecting) { entry.target.classList.add('is-in'); io.unobserve(entry.target); }
      });
    }, { rootMargin: '0px 0px -8% 0px' });
    reveals.forEach(function (el, i) {
      el.style.transitionDelay = (i % 6) * 45 + 'ms';
      io.observe(el);
    });
  } else {
    reveals.forEach(function (el) { el.classList.add('is-in'); });
  }

  /* ---------- showcase carousel ---------- */
  var rail = document.getElementById('rail');
  var counter = document.getElementById('slideCounter');
  var prevBtn = document.getElementById('prevBtn');
  var nextBtn = document.getElementById('nextBtn');
  if (rail && counter) {
    var slides = Array.prototype.slice.call(rail.children);
    function step() {
      var s = slides[0];
      var gap = parseFloat(getComputedStyle(rail).columnGap || '16') || 16;
      return s.getBoundingClientRect().width + gap;
    }
    function index() {
      var i = Math.round(Math.abs(rail.scrollLeft) / step());
      return Math.min(slides.length - 1, Math.max(0, i));
    }
    function paint() {
      counter.textContent = String(index() + 1).padStart(2, '0') + ' / ' + String(slides.length).padStart(2, '0');
    }
    function go(dir) {
      var target = Math.min(slides.length - 1, Math.max(0, index() + dir));
      rail.scrollTo({ left: target * step() * (root.dir === 'rtl' ? -1 : 1), behavior: reduceMotion.matches ? 'auto' : 'smooth' });
    }
    if (prevBtn) prevBtn.addEventListener('click', function () { go(-1); });
    if (nextBtn) nextBtn.addEventListener('click', function () { go(1); });
    rail.addEventListener('scroll', paint, { passive: true });
    rail.addEventListener('keydown', function (e) {
      if (e.key === 'ArrowRight') { e.preventDefault(); go(root.dir === 'rtl' ? -1 : 1); }
      if (e.key === 'ArrowLeft') { e.preventDefault(); go(root.dir === 'rtl' ? 1 : -1); }
    });
    paint();
  }

  /* ---------- tag strip: vertical marquee whose weight follows position ----------
     One transform write and one font-variation-settings write per word per frame.
     Nothing here touches layout: positions are arithmetic, not measured per frame. */
  var strip = document.getElementById('tagStrip');
  if (strip) {
    var GAP = 18;
    var W_MIN = 320, W_MAX = 800;
    var cols = Array.prototype.slice.call(strip.querySelectorAll('.tagstrip__col')).map(function (col) {
      return {
        items: Array.prototype.slice.call(col.querySelectorAll('.tag')),
        speed: parseFloat(col.dataset.speed || '20'),
        phase: parseFloat(col.dataset.phase || '0'),
        dir: col.dataset.dir === 'down' ? -1 : 1,
        step: 0, cycle: 0
      };
    });
    var running = false, visible = true, raf = 0, t0 = 0;

    function measure() {
      cols.forEach(function (c) {
        if (!c.items.length) return;
        var h = c.items[0].getBoundingClientRect().height;
        c.step = h + GAP;
        c.cycle = c.step * c.items.length;
      });
    }

    /* IBM Plex Sans Arabic ships static weights only, so the Arabic strip snaps to the
       nearest served weight; the Latin strip uses Google Sans Flex's real weight axis. */
    var PLEX_WEIGHTS = [100, 200, 300, 400, 500, 600, 700];
    function snapPlex(w) {
      var best = PLEX_WEIGHTS[0], bestD = Infinity;
      for (var k = 0; k < PLEX_WEIGHTS.length; k++) {
        var d = Math.abs(PLEX_WEIGHTS[k] - w);
        if (d < bestD) { bestD = d; best = PLEX_WEIGHTS[k]; }
      }
      return best;
    }
    function place(staticMode) {
      var arabic = document.documentElement.lang === 'ar';
      var now = performance.now();
      var t = (now - t0) / 1000;
      cols.forEach(function (c) {
        if (!c.cycle) return;
        c.items.forEach(function (el, i) {
          var y;
          if (staticMode) {
            y = i * c.step;
          } else {
            var off = (t * c.speed) % c.cycle;
            y = (i * c.step + c.phase + (c.dir < 0 ? off : -off)) % c.cycle;
            if (y < 0) y += c.cycle;
          }
          el.style.transform = 'translate3d(0,' + y.toFixed(1) + 'px,0)';
          var p = 1 - y / c.cycle;                       /* 1 at the top of the strip, 0 at the bottom */
          var lo = arabic ? 100 : W_MIN, hi = arabic ? 700 : W_MAX;
          var w = lo + (hi - lo) * Math.pow(p, 0.85);
          if (arabic) {
            var snapped = snapPlex(w);
            if (el.__w !== snapped) { el.style.fontWeight = String(snapped); el.style.fontVariationSettings = 'normal'; el.__w = snapped; }
          } else {
            var rounded = Math.round(w / 2) * 2;
            if (el.__w !== rounded) { el.style.fontVariationSettings = '"wght" ' + rounded; el.style.fontWeight = '400'; el.__w = rounded; }
          }
        });
      });
    }

    function loop() {
      place(false);
      raf = requestAnimationFrame(loop);
    }
    function start() {
      if (running || reduceMotion.matches || !visible) return;
      running = true; t0 = performance.now(); raf = requestAnimationFrame(loop);
    }
    function stop() {
      running = false; cancelAnimationFrame(raf);
    }

    measure();
    if (reduceMotion.matches) {
      place(true);
    } else {
      place(false);
      start();
      if ('IntersectionObserver' in window) {
        new IntersectionObserver(function (entries) {
          visible = entries[0].isIntersecting;
          if (visible) start(); else stop();
        }, { threshold: 0 }).observe(strip);
      }
    }

    var resizeTimer = 0;
    window.addEventListener('resize', function () {
      clearTimeout(resizeTimer);
      resizeTimer = setTimeout(function () {
        measure();
        if (reduceMotion.matches) place(true);
      }, 150);
    });
    if (reduceMotion.addEventListener) {
      reduceMotion.addEventListener('change', function () {
        if (reduceMotion.matches) { stop(); measure(); place(true); }
        else { start(); }
      });
    }
    window.__wafeerStrip = { measure: function () { cols.forEach(function (c) { c.items.forEach(function (el) { el.__w = null; }); }); measure(); place(reduceMotion.matches); } };
  }
})();
