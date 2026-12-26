package com.williamsolari.jolt.view;

import com.williamsolari.docs.DocPage;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "jolt/home", components = "jolt")
@Getter
@Setter
public class HomePage {
    private String description;
    private List<DocPage> firstDocs;
}
