package com.williamsolari.jolt.view;

import com.williamsolari.docs.Docs;
import com.williamsolari.docs.Search;
import com.williamsolari.jolt.service.DocBook;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "jolt/search", components = "jolt")
@Getter
@Setter
public class SearchPage {
    private DocBook book;
    private String words;
    private List<Search.Hit> hits;
    private List<Docs.Group> groups;
}
