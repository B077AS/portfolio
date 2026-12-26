// "New project": the files on the right follow the form. The server makes them; here is only what they have to remember
(function () {
    var form = document.getElementById('choices'), open = new Set();

    // a file stays the same one when the project gets another name
    function key(details) {
        var box = document.getElementById('files');
        return details.dataset.path.replace(box.dataset.package.replaceAll('.', '/'), '').replace(box.dataset.name, '');
    }

    // "toggle" does not bubble
    document.addEventListener('toggle', function (e) {
        if (e.target.matches('#files details')) open[e.target.open ? 'add' : 'delete'](key(e.target));
    }, true);

    document.body.addEventListener('htmx:afterSwap', function () {
        var box = document.getElementById('files');
        if (box.querySelector('.problems')) return;
        form.elements.title.placeholder = box.dataset.title;
        form.elements.packageName.placeholder = box.dataset.package;
        box.querySelectorAll('details').forEach(function (d) { d.open = open.has(key(d)); });
    });

    // after "back" the browser fills in the form again, but not the files
    addEventListener('pageshow', function (e) {
        var how = performance.getEntriesByType('navigation')[0];
        if (e.persisted || (how && how.type !== 'navigate')) form.dispatchEvent(new Event('change', { bubbles: true }));
    });
})();
