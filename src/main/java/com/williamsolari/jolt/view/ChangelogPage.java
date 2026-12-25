package com.williamsolari.jolt.view;

import com.williamsolari.jolt.service.JoltChangelog;
import io.github.b077as.summer.pages.View;

import java.util.List;

@View(value = "jolt/changelog", components = "jolt")
public record ChangelogPage(List<JoltChangelog.Release> releases) { }
