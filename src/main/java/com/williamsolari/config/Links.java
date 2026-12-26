package com.williamsolari.config;

import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.pages.EveryPage;

/** {@code links.*}: where the pages point to outside of their own site. */
@EveryPage("links")
@Config("links")
public record Links(String portfolio, String joltSite, String summer, String jolt, String joltCentral, String jpack, String jpackCentral) {
}
