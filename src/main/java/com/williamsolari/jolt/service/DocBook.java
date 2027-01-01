package com.williamsolari.jolt.service;

/**
 * One of the documentations on the Jolt site, as its pages need to know it.
 *
 * @param name       the name of the project
 * @param nav        the link of the navbar that is marked on its pages
 * @param home       the page of the project
 * @param base       the address of its pages, without a slash at the end
 * @param repository where the code and the pages are
 */
public record DocBook(String name, String nav, String home, String base, String repository) {

    public String start() {
        return base + "/getting-started";
    }

    public String search() {
        return base + "/search";
    }

    public String searchLabel() {
        return "Jolt".equals(name) ? "Search the docs" : "Search " + name + " docs";
    }
}
