package com.williamsolari.jolt.view;

import com.williamsolari.jolt.model.Doc;
import io.github.b077as.summer.pages.View;

import java.util.List;

@View(value = "jolt/home", components = "jolt")
public record HomePage(String description, List<Doc> firstDocs) { }
