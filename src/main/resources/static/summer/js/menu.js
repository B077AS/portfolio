// The menu of a small screen. The browser opens and closes it; this only shows where we are in the docs, and closes it after "back"
(function () {
    var side = document.getElementById('side');

    side.addEventListener('toggle', function (e) {
        var current = side.querySelector('[aria-current=true]');
        if (e.newState === 'open' && current) side.scrollTop = current.offsetTop - side.clientHeight / 2;
    });
    addEventListener('pageshow', function (e) {
        if (e.persisted && side.matches(':popover-open')) side.hidePopover();
    });
})();
