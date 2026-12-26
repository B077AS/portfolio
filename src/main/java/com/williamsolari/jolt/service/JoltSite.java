package com.williamsolari.jolt.service;

import com.williamsolari.github.GitHub;
import io.github.b077as.summer.pages.EveryPage;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/** What every Jolt page shows. */
@EveryPage("jolt")
@RequiredArgsConstructor
public class JoltSite {
    private final GitHub github;

    public Optional<String> version() {
        return github.version("jolt");
    }

    public Optional<String> jpackVersion() {
        return github.version("jpack");
    }
}
