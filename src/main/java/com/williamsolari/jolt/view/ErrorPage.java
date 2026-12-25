package com.williamsolari.jolt.view;

import io.github.b077as.summer.pages.View;

@View(value = "jolt/error", components = "jolt")
public record ErrorPage(int status, String title) { }
