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
})();
