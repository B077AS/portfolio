// "New project": choosing modules in a window, the keys, and the link to share. The server makes the line with the download
(function () {
    var form = document.getElementById('choices'), add = document.getElementById('add'), picker = form.querySelector('.picker');
    var search = picker.querySelector('[type=search]'), rows = Array.from(form.querySelectorAll('.chosen li'));

    function box(id) { return picker.querySelector('[value="' + id + '"]'); }

    function changed(field) { field.dispatchEvent(new Event('change', { bubbles: true })); }

    // the list beside the form is what is ticked in the window
    function drawChosen() {
        rows.forEach(function (row) { row.hidden = !box(row.dataset.part).checked; });
        form.querySelector('.none').hidden = rows.some(function (row) { return !row.hidden; });
    }

    function find() {
        var words = search.value.trim().toLowerCase(), labels = Array.from(picker.querySelectorAll('label'));
        labels.forEach(function (l) { l.hidden = l.textContent.toLowerCase().indexOf(words) < 0; });
        picker.querySelector('.parts p').hidden = labels.some(function (l) { return !l.hidden; });
    }

    function choose() {
        if (picker.open) return;
        search.value = '';
        find();
        picker.showModal();
        search.focus();
    }

    form.addEventListener('change', drawChosen);
    add.addEventListener('click', choose);
    form.querySelector('.chosen').addEventListener('click', function (e) {
        var button = e.target.closest('button');
        if (!button) return;
        var field = box(button.closest('li').dataset.part);
        field.checked = false;
        changed(field);
        add.focus();
    });

    // what is typed here changes nothing in the project
    search.addEventListener('input', function (e) {
        e.stopPropagation();
        find();
    });
    search.addEventListener('change', function (e) { e.stopPropagation(); });
    search.addEventListener('keydown', function (e) { if (e.key === 'Enter') e.preventDefault(); });
    picker.addEventListener('click', function (e) { if (e.target === picker || e.target.closest('.done')) picker.close(); });

    // with a problem in the form there are no buttons
    function press(id) {
        var button = document.getElementById(id);
        if (button) button.click();
    }

    document.addEventListener('keydown', function (e) {
        if (!(e.ctrlKey || e.metaKey) || e.altKey || e.shiftKey || e.repeat) return;
        var over = document.querySelector('.sm-modal[open]');
        if (e.key.toLowerCase() === 'b') { if (!over) choose(); }
        else if (e.key === ' ') {
            if (!over) {
                picker.close();
                press('look');
            }
        }
        else if (e.key === 'Enter') press('download');
        else return;
        e.preventDefault();
    });

    document.addEventListener('click', function (e) {
        var share = e.target.closest('#share');
        if (!share) return;
        var link = location.origin + '/new?' + new URLSearchParams(new FormData(form));
        navigator.clipboard.writeText(link).then(function () { share.textContent = 'Link copied'; }, function () { share.textContent = 'Not copied'; });
        setTimeout(function () { share.textContent = 'Share'; }, 1500);
    });

    document.body.addEventListener('htmx:after:swap', function () {
        var result = document.getElementById('result');
        if (result.querySelector('.wrong')) return;
        form.elements.title.placeholder = result.dataset.title;
        form.elements.packageName.placeholder = result.dataset.package;
    });

    drawChosen();
    // after "back" the browser fills in the form again, but not what follows from it
    addEventListener('pageshow', function (e) {
        var how = performance.getEntriesByType('navigation')[0];
        if (e.persisted || (how && how.type !== 'navigate')) changed(form);
    });
})();
