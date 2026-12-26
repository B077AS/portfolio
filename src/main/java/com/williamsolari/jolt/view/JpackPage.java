package com.williamsolari.jolt.view;

import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

@View(value = "jolt/jpack", components = "jolt")
@Getter
@Setter
public class JpackPage {
    private String description;
}
