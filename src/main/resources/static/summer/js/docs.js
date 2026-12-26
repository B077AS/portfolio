// The docs: in the search, the arrow keys move through what it finds, Escape closes it
(function () {
    var field = document.querySelector('.doc-search input');

    function results() { return document.getElementById('results'); }

    document.addEventListener('keydown', function (e) {
        var inside = e.target === field || results().contains(e.target);
        if (!inside) return;
        if (e.key === 'Escape') {
            close();
            field.focus();
        }
        if (e.key !== 'ArrowDown' && e.key !== 'ArrowUp') return;
        var stops = [field].concat(Array.from(results().querySelectorAll('a')));
        var to = stops[stops.indexOf(e.target) + (e.key === 'ArrowDown' ? 1 : -1)];
        if (to) to.focus();
        e.preventDefault();
    });

    // over a page the results are a list that opens; on the search page they stay
    function close() { if (field.form.contains(results())) results().replaceChildren(); }

    document.addEventListener('click', function (e) {
        if (!field.form.contains(e.target) || e.target.closest('#results a')) close();
        var copy = e.target.closest('.copy');
        if (!copy) return;
        navigator.clipboard.writeText(copy.closest('figure').querySelector('code').textContent).then(function () {
            copy.textContent = 'Copied';
            setTimeout(function () { copy.textContent = 'Copy'; }, 1500);
        });
    });
})();

// The page scrolls below the header. The browser does the rest only for a whole window: the keys, and the place after a reload or "back"
(function () {
    var page = document.querySelector('.page');
    var place = 'scroll ' + location.pathname;
    var how = performance.getEntriesByType('navigation')[0];

    page.tabIndex = -1;
    if (how && how.type !== 'navigate') page.scrollTop = sessionStorage.getItem(place) || 0;
    addEventListener('pagehide', function () { sessionStorage.setItem(place, page.scrollTop); });
    document.addEventListener('keydown', function (e) {
        if (e.target === document.body && [' ', 'PageDown', 'PageUp', 'Home', 'End', 'ArrowDown', 'ArrowUp'].includes(e.key)) page.focus({ preventScroll: true });
    });

    // the menu is long: show where we are
    var menu = document.querySelector('.docs-side nav'), current = menu && menu.querySelector('[aria-current=true]');
    if (!current) return;
    var box = menu.getBoundingClientRect(), link = current.getBoundingClientRect();
    if (link.bottom > box.bottom) menu.scrollTop += link.top - box.top - (box.height - link.height) / 2;
})();
