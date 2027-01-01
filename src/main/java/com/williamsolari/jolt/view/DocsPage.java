package com.williamsolari.jolt.view;

import com.williamsolari.docs.DocPage;
import com.williamsolari.docs.Docs;
import com.williamsolari.jolt.service.DocBook;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Optional;

@View(value = "jolt/doc", components = "jolt")
@Getter
@Setter
public class DocsPage {
    private DocBook book;
    private DocPage doc;
    /** The text of the page as HTML, with the released version. */
    private String body;
    private List<Docs.Group> groups;
    private Optional<DocPage> previous;
    private Optional<DocPage> next;
}
