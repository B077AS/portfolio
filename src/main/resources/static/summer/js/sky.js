// The sky of the visitor's own hour. In the head and not deferred: the first picture is already the right one.
(function () {
    // hour; four bands of sky from the top; two of sea; how much night it is
    var moments = [
        [0, '3A0D18', '54121F', '701A28', '8F2632', '4A0C15', '33080F', 1],
        [4.5, '3A0D18', '54121F', '701A28', '8F2632', '4A0C15', '33080F', 1],
        [5.75, '6E2338', 'A33A48', 'D9675F', 'FFA583', '64101A', '460A12', 0.5],
        [6.5, 'FFC4BA', 'FFB3A4', 'FFA58E', 'FFC998', '80101A', '5D0B11', 0.1],
        [7, 'FFE9E5', 'FFD3CB', 'FFB9A8', 'FFD9A6', '8A1018', '650B12', 0],
        [9, 'FFF4F1', 'FFE9E5', 'FFDCD5', 'FFCFC6', '8A1018', '650B12', 0],
        [12, 'FFF8F6', 'FFF0ED', 'FFE6E1', 'FFDAD3', '8A1018', '650B12', 0],
        [15, 'FFF1EE', 'FFE4DE', 'FFD3CB', 'FFC1B7', '8A1018', '650B12', 0],
        [17.5, 'FFD9CF', 'FFC6B4', 'FFC9A0', 'FFDFA8', '83101A', '610B12', 0],
        [19.5, 'FFAA9C', 'FFA48E', 'FFBC90', 'FFE0A8', '7A0D14', '5B0A10', 0],
        [20.75, '7A2238', 'B03A48', 'E2645A', 'FF9A78', '64101A', '460A12', 0.5],
        [22, '3A0D18', '54121F', '701A28', '8F2632', '4A0C15', '33080F', 1],
        [24, '3A0D18', '54121F', '701A28', '8F2632', '4A0C15', '33080F', 1]];
    var names = ['sky0', 'sky1', 'sky2', 'sky3', 'sea0', 'sea1'];

    function rgb(hex) { return [0, 2, 4].map(function (i) { return parseInt(hex.substr(i, 2), 16); }); }
    function within(v) { return Math.max(0, Math.min(1, v)); }

    /** How bright a colour looks, from 0 to 1. */
    function brightness(colour) {
        var c = colour.map(function (v) { v /= 255; return v <= 0.04045 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4); });
        return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2];
    }

    /** The height at which something that rises and sets stands after a part of its way, in blocks from the top. 72 is under the horizon. */
    function height(way, highest, power) {
        return way <= 0 || way >= 1 ? 72 : Math.round(72 - (72 - highest) * Math.pow(Math.sin(Math.PI * way), power));
    }

    function paint() {
        var now = new Date(), hour = now.getHours() + now.getMinutes() / 60, i = 0;
        while (hour >= moments[i + 1][0]) i++;
        var from = moments[i], to = moments[i + 1], part = (hour - from[0]) / (to[0] - from[0]);
        var style = document.documentElement.style, top;
        function set(name, value) { style.setProperty('--' + name, value); }
        names.forEach(function (name, n) {
            var a = rgb(from[n + 1]), b = rgb(to[n + 1]);
            var colour = a.map(function (v, k) { return Math.round(v + (b[k] - v) * part); });
            if (n === 0) top = colour;
            set(name, 'rgb(' + colour.join(', ') + ')');
        });
        var night = from[7] + (to[7] - from[7]) * part;
        var sun = (hour - 5.75) / 15, moon = ((hour + 3.25) % 24) / 9;
        var sunY = height(sun, 15, 0.7), moonY = height(moon, 14, 0.5);
        set('night', night);
        set('day', 1 - night);
        set('sky-ink', brightness(top) > 0.19 ? '#221012' : '#FFFFFF');
        set('sun-x', (22 + 54 * within(sun)).toFixed(2) + '%');
        set('sun-y', 'calc(var(--u) * ' + sunY + ')');
        set('sun-glow', within((66 - sunY) / 12));
        set('moon-x', (25 + 45 * within(moon)).toFixed(2) + '%');
        set('moon-y', 'calc(var(--u) * ' + moonY + ')');
        set('moon-glow', within((66 - moonY) / 12));
        set('boat', (48 + 22 * Math.cos(Math.PI * hour / 12)).toFixed(2) + '%');
    }

    paint();
    setInterval(paint, 60000);
    document.documentElement.classList.add('js');
})();
