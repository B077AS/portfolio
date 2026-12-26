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

// The list of pages is long: it stays where it was, and shows where we are
(function () {
    var menu = document.querySelector('.docs-side nav'), current = menu.querySelector('[aria-current=true]');
    menu.scrollTop = sessionStorage.getItem('docs list') || 0;
    addEventListener('pagehide', function () { sessionStorage.setItem('docs list', menu.scrollTop); });
    if (!current) return;
    var box = menu.getBoundingClientRect(), link = current.getBoundingClientRect();
    if (link.top < box.top || link.bottom > box.bottom) menu.scrollTop += link.top - box.top - (box.height - link.height) / 2;
})();
