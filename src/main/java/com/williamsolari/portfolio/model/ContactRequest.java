package com.williamsolari.portfolio.model;

import io.github.b077as.summer.web.Email;
import io.github.b077as.summer.web.Length;
import io.github.b077as.summer.web.Pattern;

public record ContactRequest(
        @Length(max = 100) @Pattern(ONE_LINE) String name,
        @Length(max = 200) @Email String email,
        @Length(max = 2000) @Pattern(NOT_BLANK) String message) {

    private static final String NOT_BLANK = "(?s).*\\S.*";
    private static final String ONE_LINE = "\\P{Cntrl}*[^\\s\\p{Cntrl}]\\P{Cntrl}*";
}
