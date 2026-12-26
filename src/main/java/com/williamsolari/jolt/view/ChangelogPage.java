package com.williamsolari.jolt.view;

import com.williamsolari.jolt.service.JoltChangelog;
import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@View(value = "jolt/changelog", components = "jolt")
@Getter
@Setter
public class ChangelogPage {
    private List<JoltChangelog.Release> releases;
}
