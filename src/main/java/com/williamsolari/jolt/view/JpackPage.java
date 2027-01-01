package com.williamsolari.jolt.view;

import com.williamsolari.docs.Docs;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "jolt/jpack", components = "jolt")
@Getter
@Setter
public class JpackPage {
    private String description;
    /** The index of the documentation. Empty while it has not been read. */
    private List<Docs.Group> groups;
}
