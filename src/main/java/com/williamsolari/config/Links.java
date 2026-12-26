package com.williamsolari.config;

import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.pages.EveryPage;
import lombok.Getter;
import lombok.Setter;

/** {@code links.*}: where the pages point to outside of their own site. */
@Getter
@Setter
@EveryPage("links")
@Config("links")
public class Links {
    private String portfolio;
    private String summer;
    private String jolt;
    private String joltCentral;
    private String jpack;
    private String jpackCentral;
}
