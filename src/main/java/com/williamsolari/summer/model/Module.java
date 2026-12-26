package com.williamsolari.summer.model;

/**
 * A module of Summer, as the home page lists it.
 *
 * @param icon its name in {@code static/summer/icons.svg}
 */
public record Module(String name, String icon, String text) {
    public String artifact() {
        return "summer-" + name.toLowerCase();
    }
}
