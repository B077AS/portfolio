package com.williamsolari.jolt.view;

import com.williamsolari.jolt.model.Doc;
import com.williamsolari.jolt.service.JoltDocs;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Optional;

@View(value = "jolt/doc", components = "jolt")
@Getter
@Setter
public class DocPage {
    private Doc doc;
    /** The text of the page as HTML, from the application's own files. */
    private String body;
    private List<JoltDocs.Group> groups;
    private Optional<Doc> previous;
    private Optional<Doc> next;
}
