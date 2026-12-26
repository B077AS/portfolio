package [[package]].model;

import io.github.b077as.summer.web.Length;

/** What somebody sends to add a note. */
public record NewNote(@Length(min = 1, max = 500) String text) {
}
