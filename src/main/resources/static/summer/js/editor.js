// The editor on the home page and of "New project": files open in tabs, and folders open and close. Without this file, the links still show their file
(function () {
function start(editor) {
    var tree = editor.querySelector('nav'), strip = editor.querySelector('.open'), show = editor.querySelector('.show');
    var rows = Array.from(tree.querySelectorAll('li')), places = {}, now;
    var tabs = Array.from(editor.querySelectorAll('[data-tab]')).filter(function (s) { return s.dataset.tab >= 0; })
        .sort(function (a, b) { return a.dataset.tab - b.dataset.tab; }).map(function (s) { return s.id; });

    function row(id) {
        return tree.querySelector('a[href="#' + id + '"]');
    }

    function drawTree() {
        var closed = Array.from(tree.querySelectorAll('[aria-expanded=false]')).map(function (b) { return b.dataset.folder; });
        rows.forEach(function (li) {
            li.hidden = closed.some(function (folder) { return li.dataset.in.startsWith(folder); });
        });
    }

    function button(name, html, id) {
        var b = document.createElement('button');
        b.type = 'button';
        b.dataset[name] = id;
        b.innerHTML = html;
        return b;
    }

    function drawTabs() {
        strip.replaceChildren.apply(strip, tabs.map(function (id) {
            var tab = document.createElement('div'), shut = button('shut', '×', id);
            shut.setAttribute('aria-label', 'Close ' + row(id).textContent);
            tab.append(button('show', row(id).innerHTML, id), shut);
            if (id === now) {
                tab.className = 'on';
                tab.firstChild.setAttribute('aria-current', 'true');
            }
            return tab;
        }));
        var on = strip.querySelector('.on');
        strip.scrollLeft = on.offsetLeft - strip.offsetLeft - 60;
    }

    function open(id) {
        var before = document.getElementById(now), file = document.getElementById(id);
        if (before) {
            places[now] = [before.scrollLeft, before.scrollTop];
            before.classList.remove('on');
            row(now).removeAttribute('aria-current');
        }
        now = id;
        if (tabs.indexOf(id) < 0) tabs.push(id);
        file.classList.add('on');
        file.scrollTo.apply(file, places[id] || [0, 0]);
        row(id).setAttribute('aria-current', 'true');
        tree.querySelectorAll('[data-folder]').forEach(function (b) {
            if (row(id).parentElement.dataset.in.startsWith(b.dataset.folder)) b.setAttribute('aria-expanded', 'true');
        });
        drawTree();
        drawTabs();
        // only the tree may move, not the page
        var line = row(id).getBoundingClientRect(), box = tree.getBoundingClientRect();
        if (line.top < box.top) tree.scrollTop += line.top - box.top - 40;
        if (line.bottom > box.bottom) tree.scrollTop += line.bottom - box.bottom + 40;
    }

    function shut(id) {
        var i = tabs.indexOf(id);
        if (tabs.length === 1) return;
        tabs.splice(i, 1);
        delete places[id];
        if (id === now) open(tabs[Math.max(0, i - 1)]);
        else drawTabs();
        strip.querySelector('.on button').focus({ preventScroll: true });
    }

    function files(on) {
        editor.classList.toggle('files-on', on);
        show.setAttribute('aria-expanded', on);
    }

    editor.addEventListener('click', function (e) {
        var to = e.target.closest('a, button');
        // what else is in the bar is not the editor's
        if (!to || (to !== show && to.closest('.bar'))) return;
        if (to === show) files(!editor.classList.contains('files-on'));
        else if (to.dataset.folder) {
            to.setAttribute('aria-expanded', to.getAttribute('aria-expanded') !== 'true');
            drawTree();
        }
        else if (to.dataset.shut) shut(to.dataset.shut);
        else if (to.dataset.show) {
            open(to.dataset.show);
            strip.querySelector('.on button').focus({ preventScroll: true });
        }
        else {
            e.preventDefault();
            var inTree = tree.contains(to);
            open(to.hash.slice(1));
            files(false);
            if (!inTree || !to.offsetParent) document.getElementById(now).focus({ preventScroll: true });
        }
    });
    // the middle button closes a tab
    strip.addEventListener('mousedown', function (e) {
        if (e.button === 1) e.preventDefault();
    });
    strip.addEventListener('auxclick', function (e) {
        var tab = e.target.closest('div:not(.open)');
        if (e.button === 1 && tab) shut(tab.lastChild.dataset.shut);
    });

    var asked = document.getElementById(location.hash.slice(1));
    editor.querySelector('.code.on').classList.remove('on');
    open(asked && editor.contains(asked) && asked.dataset.tab ? asked.id : tabs[0]);
}

var editors = document.querySelectorAll('.editor');
editors.forEach(start);
// "New project" has none yet: Summer puts it into its window, and does not say when
if (!editors.length) new MutationObserver(function () {
    var editor = document.querySelector('.sm-modal .editor');
    if (!editor || editor.dataset.started) return;
    editor.dataset.started = 'yes';
    start(editor);
}).observe(document.body, { childList: true, subtree: true });
})();
