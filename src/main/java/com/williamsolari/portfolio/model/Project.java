package com.williamsolari.portfolio.model;

import java.util.List;

/** One card of {@code portfolio/projects.json}. */
public record Project(String slug, String name, String tagline, String description, List<String> tech, String icon,
                      boolean featured, Link primaryLink, List<Link> repos) {

    public record Link(String label, String url) {
    }
}
