(function () {
  if (window.__daBar) return;
  window.__daBar = true;

  var ICONS = {
    home: '<path d="M3 11l9-8 9 8M5 9.5V21h5v-6h4v6h5V9.5"/>',
    cats: '<rect x="3" y="3" width="7" height="7" rx="2"/><rect x="14" y="3" width="7" height="7" rx="2"/><rect x="3" y="14" width="7" height="7" rx="2"/><rect x="14" y="14" width="7" height="7" rx="2"/>',
    search: '<circle cx="11" cy="11" r="7"/><path d="M20.5 20.5L16 16"/>',
    cart: '<path d="M5 8h14l-1 13H6zM9 8V6.5a3 3 0 016 0V8"/>',
    contact: '<path d="M3.5 20.5l1.3-4.3A8.5 8.5 0 1112 20.5a8.6 8.6 0 01-4.2-1.1z"/><path d="M8.8 8.5c0 4 2.7 6.7 6.7 6.7l1-1.7-2.3-1.1-1 1c-1.3-.5-2.3-1.500-2.8-2.8l1-1-1.1-2.3z"/>',
    phone: '<path d="M5 4h4l2 5-2.500 1.500a11 11 0 005 5L15 13l5 2v4a2 2 0 01-2 2A15 15 0 013 6a2 2 0 012-2z"/>',
    fb: '<path d="M14 8h3V4h-3a4 4 0 00-4 4v3H7v4h3v6h4v-6h3l1-4h-4V8z"/>',
    mail: '<rect x="3" y="5" width="18" height="14" rx="2"/><path d="M3 7l9 6 9-6"/>'
  };
  function svg(n) {
    return '<svg viewBox="0 0 24 24" width="24" height="24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">' + ICONS[n] + '</svg>';
  }
  var TABS = [['home', 'الرئيسية', '#006B35'], ['cats', 'الأقسام', '#0E7480'], ['search', 'البحث', '#B07C0C'], ['cart', 'السلة', '#9B3B4A'], ['contact', 'تواصل', '#1E9E4F']];

  var css = document.createElement('style');
  css.textContent =
    '#da-bar{position:fixed;left:10px;right:10px;bottom:10px;height:68px;display:flex;direction:rtl;z-index:2147483647;pointer-events:auto;border-radius:34px;background:rgba(255,255,255,.72);-webkit-backdrop-filter:blur(14px) saturate(1.6);backdrop-filter:blur(14px) saturate(1.6);border:1px solid rgba(0,107,53,.14);box-shadow:0 8px 24px rgba(0,0,0,.16)}' +
    '#da-bar button{flex:1;border:0;background:none;padding:0;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:2px;color:#4f625a;font:600 11px/1.4 inherit;font-family:inherit}' +
    '#da-bar i{display:flex;justify-content:center;align-items:center;width:52px;height:32px;border-radius:16px}' +
    '#da-bar button.on{color:var(--c)}#da-bar button.on i{background:color-mix(in srgb,var(--c) 15%,transparent)}' +
    'html.da-typing #da-bar{display:none}body{padding-bottom:88px!important}' +
    '#da-sheet{position:fixed;inset:0;z-index:2147483646;background:rgba(0,0,0,.35);display:none;align-items:flex-end;direction:rtl;pointer-events:auto}' +
    '#da-sheet.open{display:flex}' +
    '#da-sheet>div{width:100%;max-height:90%;overflow:auto;background:#F7F3E8;border-radius:24px 24px 0 0;padding:12px 18px 96px;text-align:center}' +
    '#da-sheet h3{color:#075233;font-size:21px;margin:14px 0 4px}#da-sheet p{color:#5d6b65;font-size:13px;margin:0 0 14px}' +
    '#da-sheet a{display:flex;align-items:center;gap:12px;background:#fff;border:1px solid #ece5d3;border-radius:18px;padding:12px;margin-bottom:10px;text-align:right;text-decoration:none;color:#1c2b25}' +
    '#da-sheet a i{flex:none;width:44px;height:44px;border-radius:22px;display:flex;align-items:center;justify-content:center}' +
    '#da-sheet a span{flex:1;font-size:15px;font-weight:600}#da-sheet a small{display:block;font-weight:400;font-size:12px;color:#5d6b65}' +
    '#da-sheet a b{color:#5d6b65;font-size:22px}';
  document.head.appendChild(css);

  var bar = document.createElement('nav');
  bar.id = 'da-bar';
  TABS.forEach(function (t) {
    var b = document.createElement('button');
    b.type = 'button';
    b.dataset.tab = t[0];
    b.style.setProperty('--c', t[2]);
    b.innerHTML = '<i>' + svg(t[0]) + '</i>' + t[1];
    b.onclick = function () { tap(t[0]); };
    bar.appendChild(b);
  });

  function row(href, icon, color, bg, title, sub) {
    return '<a href="' + href + '"><i style="color:' + color + ';background:' + bg + '">' + svg(icon) + '</i><span>' + title + '<small>' + sub + '</small></span><b>‹</b></a>';
  }
  var sheet = document.createElement('div');
  sheet.id = 'da-sheet';
  var siteFb = document.querySelector('a[href*="facebook.com/"]');
  var fb = siteFb ? siteFb.href : 'https://www.facebook.com/search/top?q=' + encodeURIComponent('دار الآثار للنشر والتوزيع');
  sheet.innerHTML = '<div><h3>يسعدنا تواصلك معنا</h3><p>اختر القسم المناسب لاستفسارك أو طلبك</p>' +
    row('https://wa.me/201002172494', 'contact', '#1E9E4F', '#E3F4E9', 'المبيعات والطلبات', '01002172494 · واتساب مباشر') +
    row('https://wa.me/201001220837', 'contact', '#075233', '#E3F4E9', 'مسؤول الطباعة', '01001220837 · واتساب مباشر') +
    row('tel:0225125184', 'phone', '#075233', '#E3F4E9', 'هاتف الدار', '02 25125184 · اتصال هاتفي') +
    row(fb, 'fb', '#1877F2', '#E8F0FE', 'صفحتنا على فيسبوك', 'تابع أحدث الإصدارات والعروض') +
    row('mailto:daralathareg@gmail.com', 'mail', '#9A7426', '#F8EFD6', 'البريد الإلكتروني', 'daralathareg@gmail.com') +
    '<p>شارع البيطار - خلف الجامع الأزهر الشريف، القاهرة<br>مواعيد العمل: يوميًا 10 صباحًا - 7 مساءً (الجمعة إجازة)</p></div>';
  sheet.onclick = function (e) { if (e.target === sheet) { sheet.classList.remove('open'); mark(current()); } };

  function mine(e) { return bar.contains(e) || sheet.contains(e); }
  function visible(e) { var r = e.getBoundingClientRect(); return r.width > 0 && r.height > 0 && getComputedStyle(e).visibility !== 'hidden'; }
  function byText(text) {
    return Array.prototype.find.call(document.querySelectorAll('button,a,[role=button],div,span,p,h1,h2,h3,h4'), function (e) {
      return !mine(e) && (e.textContent || '').trim() === text && visible(e);
    });
  }
  function searchInput() {
    return Array.prototype.find.call(document.querySelectorAll('input'), function (e) {
      return (e.type === 'search' || (e.placeholder || '').indexOf('ابحث') > -1) && visible(e);
    });
  }
  function closePanels() {
    sheet.classList.remove('open');
    var title = byText('تصفح الأقسام');
    for (var p = title, i = 0; p && i < 4; p = p.parentElement, i++) {
      var x = Array.prototype.find.call(p.querySelectorAll('button'), function (b) {
        return /^[×✕]?$/.test(b.textContent.trim()) || /close|إغلاق/i.test(b.getAttribute('aria-label') || '');
      });
      if (x) { x.click(); return; }
    }
  }
  function focusSearch() {
    var input = searchInput();
    if (!input) return false;
    window.scrollTo(0, 0);
    input.focus();
    input.click();
    if (window.AndroidApp) window.AndroidApp.showKeyboard();
    return true;
  }
  function current() {
    return location.pathname === '/' ? 'home' : location.pathname.indexOf('/cart') === 0 ? 'cart' : location.pathname.indexOf('/collections') === 0 ? 'cats' : '';
  }
  function mark(tab) {
    Array.prototype.forEach.call(bar.children, function (b) { b.classList.toggle('on', b.dataset.tab === tab); });
  }
  function tap(tab) {
    if (tab === 'contact') {
      var open = !sheet.classList.contains('open');
      closePanels();
      sheet.classList.toggle('open', open);
      mark(open ? tab : current());
      return;
    }
    closePanels();
    mark(tab);
    if (tab === 'home') {
      location.href = '/';
    } else if (tab === 'cats') {
      var c = byText('الأقسام');
      if (c) c.click(); else location.href = '/collections';
    } else if (tab === 'search') {
      if (!focusSearch()) { sessionStorage.setItem('daSearch', '1'); location.href = '/'; }
    } else {
      var icon = document.querySelector('header a[href$="/cart"]');
      if (icon) icon.click(); else location.href = '/cart';
    }
  }

  // يخفي زر "راسلنا" العائم
  function hideChat() {
    Array.prototype.forEach.call(document.querySelectorAll('body *'), function (e) {
      if (mine(e) || (e.textContent || '').trim() !== 'راسلنا') return;
      for (var p = e; p && p !== document.body; p = p.parentElement) {
        if (getComputedStyle(p).position === 'fixed') { p.style.setProperty('display', 'none', 'important'); return; }
      }
    });
  }

  var timer, path;
  function refresh() {
    // خارج body حتى يبقى فوق قائمة الأقسام
    if (!bar.isConnected) document.documentElement.appendChild(bar);
    if (!sheet.isConnected) document.documentElement.appendChild(sheet);
    hideChat();
    if (location.pathname !== path) { path = location.pathname; sheet.classList.remove('open'); mark(current()); }
    if (sessionStorage.getItem('daSearch') && focusSearch()) sessionStorage.removeItem('daSearch');
  }
  new MutationObserver(function () { clearTimeout(timer); timer = setTimeout(refresh, 250); })
    .observe(document.body, { childList: true, subtree: true });
  function typing() {
    var a = document.activeElement;
    document.documentElement.classList.toggle('da-typing', !!a && /^(INPUT|TEXTAREA|SELECT)$/.test(a.tagName));
  }
  document.addEventListener('focusin', typing);
  document.addEventListener('focusout', function () { setTimeout(typing, 100); });
  refresh();
})();
