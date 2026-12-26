package com.williamsolari.summer.view;

import com.williamsolari.docs.Docs;
import com.williamsolari.docs.Search;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "summer/search", components = "summer")
@Getter
@Setter
public class SearchPage {
    private String words;
    private List<Search.Hit> hits;
    private List<Docs.Group> groups;
}
