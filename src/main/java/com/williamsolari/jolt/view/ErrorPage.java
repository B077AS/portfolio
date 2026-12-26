package com.williamsolari.jolt.view;

import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

@View(value = "jolt/error", components = "jolt")
@Getter
@Setter
public class ErrorPage {
    private int status;
    private String title;
}
