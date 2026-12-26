// The home page has no scrollbar: a sun on the right shows how far down it is, and can be dragged. It stays away from the beach,
// and leaves when nothing moves for a while
(function () {
    var root = document.documentElement, way = document.querySelector('.way'), sun = way.querySelector('.sun'), name = way.querySelector('span');
    var parts = Array.from(document.querySelectorAll('[data-way]')), dark = Array.from(document.querySelectorAll('.hero, .speed, .start, .footer'));
    var marks = [], held = null, near = false, still, drawing = false;

    function longest() { return Math.max(1, root.scrollHeight - innerHeight); }
    function run() { return way.clientHeight - sun.clientHeight; }
    function top(part) { return part.getBoundingClientRect().top + scrollY; }

    function mark(y, big) {
        var i = document.createElement('i');
        i.className = big ? 'big' : '';
        i.style.top = y + 'px';
        way.insertBefore(i, sun);
        marks.push({ line: i, y: y });
    }

    /** A long mark where a part of the page begins, and short ones between them. */
    function build() {
        marks.forEach(function (m) { m.line.remove(); });
        marks = [];
        var half = sun.clientHeight / 2, begins = parts.map(function (p) { return Math.min(1, top(p) / longest()) * run() + half - 1; });
        begins.forEach(function (y) { mark(y, true); });
        for (var y = 0; y < way.clientHeight - 8; y += 18) {
            if (begins.every(function (b) { return Math.abs(b - y - 4) >= 11; })) mark(y, false);
        }
        draw();
    }

    function draw() {
        drawing = false;
        if (!way.clientHeight) return;     // small screens have none
        var line = way.getBoundingClientRect(), size = sun.clientHeight, y = Math.round(Math.max(0, Math.min(1, scrollY / longest())) * run());
        var bands = dark.map(function (d) { return d.getBoundingClientRect(); });
        function light(at) { return bands.some(function (b) { return line.top + at >= b.top && line.top + at < b.bottom; }); }

        sun.style.transform = name.style.transform = 'translateY(' + y + 'px)';
        sun.classList.toggle('light', light(y + size / 2));
        marks.forEach(function (m) {
            m.line.classList.toggle('light', light(m.y));
            m.line.style.visibility = Math.abs(m.y + 3 - y - size / 2) < size / 2 + 5 ? 'hidden' : '';
        });
        var now = parts[0];
        parts.forEach(function (p) { if (p.getBoundingClientRect().top < innerHeight * 0.45) now = p; });
        if (scrollY > longest() - 4) now = parts[parts.length - 1];
        name.textContent = now.dataset.way;
    }

    function show() {
        var beach = parts[0].getBoundingClientRect().bottom > innerHeight * 0.55;
        way.classList.toggle('on', held !== null || !beach);
        clearTimeout(still);
        still = setTimeout(function () { if (held === null && !near) way.classList.remove('on'); }, 2500);
    }

    addEventListener('scroll', function () {
        show();
        if (!drawing) requestAnimationFrame(draw);
        drawing = true;
    }, { passive: true });
    addEventListener('pointermove', function (e) {
        var was = near;
        near = e.pointerType === 'mouse' && e.clientX > innerWidth - 60;
        if (near !== was) show();
    }, { passive: true });
    root.addEventListener('pointerleave', function () { near = false; show(); });

    sun.addEventListener('pointerdown', function (e) {
        if (e.button !== 0) return;
        held = e.clientY - sun.getBoundingClientRect().top;
        sun.setPointerCapture(e.pointerId);
        way.classList.add('held');
        e.preventDefault();
    });
    sun.addEventListener('pointermove', function (e) {
        if (held === null) return;
        var y = e.clientY - held - way.getBoundingClientRect().top;
        scrollTo({ top: y / run() * longest(), behavior: 'instant' });
    });
    sun.addEventListener('lostpointercapture', function () {
        held = null;
        way.classList.remove('held');
        show();
    });
    way.addEventListener('click', function (e) {
        if (sun.contains(e.target)) return;
        var y = e.clientY - way.getBoundingClientRect().top - sun.clientHeight / 2;
        scrollTo({ top: y / run() * longest(), behavior: matchMedia('(prefers-reduced-motion: reduce)').matches ? 'auto' : 'smooth' });
    });

    new ResizeObserver(build).observe(document.body);     // also when another example is longer
    addEventListener('resize', build);
    build();
    show();
})();
