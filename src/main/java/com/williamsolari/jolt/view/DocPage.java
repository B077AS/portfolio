package com.williamsolari.jolt.view;

import com.williamsolari.jolt.model.Doc;
import com.williamsolari.jolt.service.JoltDocs;
import io.github.b077as.summer.pages.View;

import java.util.List;
import java.util.Optional;

/** @param body the text of {@code doc} as HTML, from the application's own files */
@View(value = "jolt/doc", components = "jolt")
public record DocPage(Doc doc, String body, List<JoltDocs.Group> groups, Optional<Doc> previous, Optional<Doc> next) { }
