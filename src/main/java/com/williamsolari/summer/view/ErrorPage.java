package com.williamsolari.summer.view;

import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

@View(value = "summer/error", components = "summer")
@Getter
@Setter
public class ErrorPage {
    private int status;
    private String title;
}
