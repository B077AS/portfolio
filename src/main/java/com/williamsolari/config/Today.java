package com.williamsolari.config;

import io.github.b077as.summer.pages.EveryPage;

import java.time.Year;

/** The year in the footers. */
@EveryPage("today")
public class Today {
    public int year() {
        return Year.now().getValue();
    }
}
