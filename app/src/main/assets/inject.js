(function () {
  if (window.__daApp) return;
  window.__daApp = true;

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
  var css = document.createElement('style');
  css.textContent =
    '#da-sheet{position:fixed;inset:0;z-index:2147483646;background:rgba(0,0,0,.35);display:none;align-items:flex-end;direction:rtl;pointer-events:auto}' +
    '#da-sheet.open{display:flex}' +
    '#da-sheet>div{width:100%;max-height:90%;overflow:auto;background:#F7F3E8;border-radius:24px 24px 0 0;padding:12px 18px 20px;text-align:center}' +
    '#da-sheet h3{color:#075233;font-size:21px;margin:14px 0 4px}#da-sheet p{color:#5d6b65;font-size:13px;margin:0 0 14px}' +
    '#da-sheet a{display:flex;align-items:center;gap:12px;background:#fff;border:1px solid #ece5d3;border-radius:18px;padding:12px;margin-bottom:10px;text-align:right;text-decoration:none;color:#1c2b25}' +
    '#da-sheet a i{flex:none;width:44px;height:44px;border-radius:22px;display:flex;align-items:center;justify-content:center}' +
    '#da-sheet a span{flex:1;font-size:15px;font-weight:600}#da-sheet a small{display:block;font-weight:400;font-size:12px;color:#5d6b65}' +
    '#da-sheet a b{color:#5d6b65;font-size:22px}';
  document.head.appendChild(css);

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
  if (window.AndroidApp && window.AndroidApp.canUpdate && window.AndroidApp.canUpdate()) {
    var up = document.createElement('button');
    up.type = 'button';
    up.textContent = '⟳ تحديث التطبيق';
    up.style.cssText = 'width:100%;border:0;border-radius:18px;padding:14px;margin-bottom:12px;background:#0A4A33;color:#F7F3E8;font:600 15px inherit';
    up.onclick = function () { window.AndroidApp.update(); };
    var h = sheet.querySelector('h3');
    h.parentNode.insertBefore(up, h);
  }

  // اختيار طريقة البحث
  var find = document.createElement('div');
  find.style.cssText = 'position:fixed;inset:0;z-index:2147483646;background:rgba(3,32,21,.55);display:none;align-items:flex-end;direction:rtl;pointer-events:auto';
  find.innerHTML = '<style>@keyframes daUp{from{transform:translateY(40px);opacity:0}}@keyframes daRing{from{transform:scale(1);opacity:.7}to{transform:scale(1.55);opacity:0}}</style>' +
    '<div style="width:100%;background:linear-gradient(#0F5A3F,#06331F);border-top:2px solid #E0AE58;border-radius:30px 30px 0 0;padding:12px 20px 26px;text-align:center;color:#F7F3E8;animation:daUp .28s ease-out">' +
    '<div style="width:44px;height:4px;border-radius:2px;background:rgba(224,174,88,.6);margin:0 auto 16px"></div>' +
    '<div style="font-size:19px;font-weight:700">ابحث في دار الآثار</div>' +
    '<div style="font-size:13px;color:#E9DFC4;margin-top:4px">عن كتاب أو مؤلف أو دار نشر</div></div>';
  var card = find.lastChild;
  function svg(d, size) {
    return '<svg width="' + size + '" height="' + size + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="' + d + '"/></svg>';
  }
  function option(cls, css, html, run) {
    var b = document.createElement('button');
    b.type = 'button';
    b.className = cls;
    b.style.cssText = 'font-family:inherit;cursor:pointer;' + css;
    b.innerHTML = html;
    b.onclick = function () { find.style.display = 'none'; closed(); run(); };
    card.appendChild(b);
  }
  option('da-voice', 'display:block;margin:26px auto 22px;background:none;border:0;color:#F7F3E8;padding:0',
    '<span style="position:relative;display:block;width:96px;height:96px;margin:0 auto">' +
    '<span style="position:absolute;inset:0;border-radius:50%;border:2px solid #E0AE58;animation:daRing 1.6s ease-out infinite"></span>' +
    '<span style="position:relative;display:flex;align-items:center;justify-content:center;width:96px;height:96px;border-radius:50%;background:linear-gradient(140deg,#F5D590,#C8913A);color:#06331F;box-shadow:0 10px 24px rgba(0,0,0,.35)">' +
    svg('M12 3a3 3 0 0 1 3 3v5a3 3 0 0 1-6 0V6a3 3 0 0 1 3-3zM5.5 11a6.5 6.5 0 0 0 13 0M12 17.5V21M8.500 21h7', 44) + '</span></span>' +
    '<span style="display:block;font-size:17px;font-weight:700;margin-top:14px">بحث بالصوت</span>' +
    '<span style="display:block;font-size:12.5px;color:#E9DFC4;margin-top:2px">اضغط وقل اسم الكتاب</span>',
    function () { window.AndroidApp.voice(); });
  option('da-type', 'display:flex;align-items:center;gap:12px;width:100%;background:#F7F3E8;color:#0A4A33;border:1.5px solid #E0AE58;border-radius:18px;padding:15px 18px;text-align:right',
    svg('M3 11a7 7 0 1 0 14 0a7 7 0 1 0-14 0M15.500 16L21 21', 24) +
    '<span style="flex:1;font-size:15px;font-weight:700">بحث بالكتابة</span><span style="font-size:12px;color:#8a7650">اكتب هنا…</span>',
    function () { window.daTap('type'); });
  find.onclick = function (e) { if (e.target === find) { find.style.display = 'none'; closed(); } };

  sheet.onclick = function (e) { if (e.target === sheet) { sheet.classList.remove('open'); closed(); } };

  function mine(e) { return sheet.contains(e) || find.contains(e); }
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
  function focusSearch() {
    var input = searchInput();
    if (!input) return false;
    window.scrollTo(0, 0);
    input.focus();
    input.click();
    if (window.AndroidApp) window.AndroidApp.showKeyboard();
    return true;
  }
  // زر السلة في أعلى الموقع: أيقونة فوق خانة البحث
  function cartIcon() {
    var input = searchInput();
    if (!input) return null;
    var limit = input.getBoundingClientRect().top + 4;
    return Array.prototype.find.call(document.querySelectorAll('svg'), function (e) {
      var r = e.getBoundingClientRect();
      return !mine(e) && r.width > 10 && r.width < 60 && r.top >= 0 && r.bottom <= limit && visible(e);
    }) || null;
  }
  function clickCart() {
    window.scrollTo(0, 0);
    var icon = cartIcon();
    if (!icon) return false;
    icon.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true }));
    return true;
  }
  // الرقم الأحمر بجوار أيقونة السلة
  function reportCart() {
    var icon = cartIcon();
    if (!icon || !window.AndroidApp) return;
    var r = icon.getBoundingClientRect(), n = 0;
    Array.prototype.forEach.call(document.querySelectorAll('span,div,p,small,b,sup'), function (e) {
      var t = e.textContent.trim();
      if (e.children.length || !/^\d{1,3}$/.test(t)) return;
      var b = e.getBoundingClientRect();
      if (b.width && Math.abs(b.left + b.width / 2 - (r.left + r.width / 2)) < 45 &&
          Math.abs(b.top + b.height / 2 - (r.top + r.height / 2)) < 45) n = parseInt(t, 10);
    });
    window.AndroidApp.cartCount(n);
  }
  // القائمتان الجانبيتان في الموقع، ونعرف كلًا منهما بعنوانها
  var PANELS = { cats: 'تصفح الأقسام', cart: 'سلة التسوق' };
  function onScreen(e) {
    var r = e.getBoundingClientRect();
    if (!r.width || !r.height || r.right <= 0 || r.left >= innerWidth || r.bottom <= 0 || r.top >= innerHeight) return false;
    if (getComputedStyle(e).visibility === 'hidden') return false;
    for (var p = e; p; p = p.parentElement) if (parseFloat(getComputedStyle(p).opacity) < 0.1) return false;
    return true;
  }
  function findText(text) {
    var all = Array.prototype.filter.call(document.querySelectorAll('h1,h2,h3,h4,h5,p,span,div,button,a'), function (e) {
      return !mine(e) && (e.textContent || '').replace(/\s+/g, ' ').trim() === text && onScreen(e);
    });
    return all[all.length - 1] || null;
  }
  function panelTitle(name) {
    // تبويب "دور النشر" لا يوجد إلا داخل قائمة الأقسام
    return findText(PANELS[name]) || (name === 'cats' ? findText('دور النشر') : null);
  }
  // لمسة حقيقية من التطبيق، كأنها إصبع المستخدم
  function press(x, y) {
    if (window.AndroidApp && window.AndroidApp.tap) return window.AndroidApp.tap(x, y);
    var e = document.elementFromPoint(x, y);
    if (e) e.dispatchEvent(new MouseEvent('click', { bubbles: true, cancelable: true }));
  }
  function drawer(title) {
    for (var p = title.parentElement; p && p !== document.body; p = p.parentElement) {
      var r = p.getBoundingClientRect();
      if (r.height >= innerHeight * 0.7 && r.width >= innerWidth * 0.6) return p;
    }
    return null;
  }
  // مكان زر × : في سطر العنوان من جهة اليسار
  function closePoint(title) {
    var t = title.getBoundingClientRect(), y = t.top + t.height / 2, box = drawer(title);
    var found = Array.prototype.filter.call((box || document.body).querySelectorAll('*'), function (e) {
      var r = e.getBoundingClientRect();
      if (!r.width || r.width >= 80 || r.height >= 80 || r.right > t.left || Math.abs(r.top + r.height / 2 - y) >= 35) return false;
      return /^(BUTTON|svg)$/.test(e.tagName) || /^[×✕✖xX]$/.test(e.textContent.trim()) || getComputedStyle(e).cursor === 'pointer';
    }).sort(function (a, b) { return b.getBoundingClientRect().left - a.getBoundingClientRect().left; });
    if (found.length) {
      var r = found[0].getBoundingClientRect();
      return [r.left + r.width / 2, r.top + r.height / 2];
    }
    var d = box ? box.getBoundingClientRect() : { left: 0, right: innerWidth };
    return [d.left + Math.max(d.right - t.right, 12) + 20, y];
  }
  function closePanel(name) {
    var title = panelTitle(name);
    if (!title) return false;
    var box = drawer(title), r = box && box.getBoundingClientRect(), p = closePoint(title);
    press(p[0], p[1]);
    // احتياطي: إن بقيت مفتوحة نلمس الخلفية خارج القائمة
    setTimeout(function () {
      if (!r || !panelTitle(name)) return;
      var x = r.left > 24 ? r.left / 2 : (r.right < innerWidth - 24 ? (r.right + innerWidth) / 2 : null);
      if (x !== null) press(x, innerHeight / 2);
    }, 450);
    return true;
  }
  function closePanels() {
    sheet.classList.remove('open');
    closePanel('cats');
    closePanel('cart');
  }
  function closed() {
    if (window.AndroidApp) window.AndroidApp.sheetClosed();
  }
  // إن لم يوجد العنصر في هذه الصفحة: نذهب للرئيسية ثم ننفذ الأمر
  function later(tab) {
    sessionStorage.setItem('daPending', tab);
    location.href = '/';
  }
  window.daTap = function (tab) {
    if (tab === 'search') {
      var show = find.style.display === 'none';
      closePanels();
      if (!find.isConnected) document.documentElement.appendChild(find);
      find.style.display = show ? 'flex' : 'none';
      if (!show) closed();
      return;
    }
    find.style.display = 'none';
    if (tab === 'contact') {
      var open = !sheet.classList.contains('open');
      closePanels();
      sheet.classList.toggle('open', open);
      if (!open) closed();
      return;
    }
    // ضغطة ثانية على القسم المفتوح تغلقه
    if (PANELS[tab] && panelTitle(tab)) {
      sheet.classList.remove('open');
      closePanel(tab);
      closed();
      return;
    }
    var busy = panelTitle('cats') || panelTitle('cart');
    closePanels();
    if (busy && tab !== 'home') {
      setTimeout(function () { window.daTap(tab); }, 800);
      return;
    }
    if (tab === 'home') {
      var h = byText('الرئيسية');
      if (location.pathname === '/') window.scrollTo({ top: 0, behavior: 'smooth' });
      else if (h) h.click(); else location.href = '/';
    } else if (tab === 'cats') {
      var c = byText('الأقسام');
      if (c) c.click(); else later(tab);
    } else if (tab === 'type') {
      if (!focusSearch()) later(tab);
    } else if (!clickCart()) {
      later(tab);
    }
  };

  // يخفي شريط الموقع السفلي حتى لا يظهر شريطان
  function hideSiteBar() {
    Array.prototype.forEach.call(document.querySelectorAll('body div, body nav, body ul, body footer'), function (e) {
      var t = e.textContent || '';
      if (t.length > 80 || t.indexOf('المزيد') < 0 || t.indexOf('سلة التسوق') < 0) return;
      for (var p = e; p && p !== document.body; p = p.parentElement) {
        var pos = getComputedStyle(p).position;
        if (pos === 'fixed' || pos === 'sticky') { p.style.setProperty('display', 'none', 'important'); return; }
      }
    });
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

  // البحث بالصوت
  window.daQuery = function (text) {
    closePanels();
    var input = searchInput();
    if (!input) {
      sessionStorage.setItem('daQuery', text);
      location.href = '/';
      return;
    }
    window.scrollTo(0, 0);
    // الطريقة التي تجعل الموقع (React) يلتقط القيمة
    Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set.call(input, text);
    input.dispatchEvent(new Event('input', { bubbles: true }));
    input.focus();
    setTimeout(function () {
      var form = input.form, button = null;
      for (var p = input.parentElement, i = 0; p && i < 3 && !button; p = p.parentElement, i++) {
        button = Array.prototype.find.call(p.querySelectorAll('button'), function (b) {
          return !b.classList.contains('da-mic') && b.querySelector('svg') && visible(b);
        });
      }
      if (button) button.click();
      else if (form && form.requestSubmit) form.requestSubmit();
      else ['keydown', 'keypress', 'keyup'].forEach(function (type) {
        input.dispatchEvent(new KeyboardEvent(type, { key: 'Enter', keyCode: 13, which: 13, bubbles: true }));
      });
    }, 350);
  };
  function addMic() {
    var input = searchInput();
    if (!input || !window.AndroidApp || !window.AndroidApp.voice) return;
    var box = input.parentElement, mic = box.querySelector('.da-mic');
    if (!mic) {
      mic = document.createElement('button');
      mic.type = 'button';
      mic.className = 'da-mic';
      mic.setAttribute('aria-label', 'البحث بالصوت');
      mic.innerHTML = '<svg viewBox="0 0 24 24" width="22" height="22" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><rect x="9" y="3" width="6" height="11" rx="3"/><path d="M5.5 11a6.5 6.5 0 0013 0M12 17.5V21"/></svg>';
      mic.style.cssText = 'position:absolute;width:36px;height:36px;padding:0;border:0;background:none;color:#006B35;display:flex;align-items:center;justify-content:center;z-index:5';
      mic.onclick = function (e) { e.preventDefault(); e.stopPropagation(); window.AndroidApp.voice(); };
      if (getComputedStyle(box).position === 'static') box.style.position = 'relative';
      input.style.paddingLeft = '44px';
      box.appendChild(mic);
    }
    mic.style.left = (input.offsetLeft + 4) + 'px';
    mic.style.top = (input.offsetTop + input.offsetHeight / 2 - 18) + 'px';
  }
  var queued, wasOpen = false;
  function refresh() {
    queued = false;
    if (!sheet.isConnected) document.documentElement.appendChild(sheet);
    hideSiteBar();
    hideChat();
    reportCart();
    addMic();
    var query = sessionStorage.getItem('daQuery');
    if (query && searchInput()) {
      sessionStorage.removeItem('daQuery');
      setTimeout(function () { window.daQuery(query); }, 500);
    }
    // لو أُغلقت القائمة من زر × نلغي تمييز القسم في الشريط
    var isOpen = !!(panelTitle('cats') || panelTitle('cart'));
    if (wasOpen && !isOpen) closed();
    wasOpen = isOpen;
    var tab = sessionStorage.getItem('daPending');
    if (tab && searchInput()) {
      sessionStorage.removeItem('daPending');
      setTimeout(function () { window.daTap(tab); }, 300);
    }
  }
  // مرة واحدة كحد أقصى كل 400 ملي ثانية حتى لا يتقطع التمرير
  new MutationObserver(function () { if (!queued) { queued = true; setTimeout(refresh, 400); } })
    .observe(document.body, { childList: true, subtree: true, characterData: true, attributes: true, attributeFilter: ['class', 'style'] });
  refresh();
})();
