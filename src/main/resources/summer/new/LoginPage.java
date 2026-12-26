package [[package]].view;

import io.github.b077as.summer.pages.View;
import lombok.Getter;
import lombok.Setter;

/** What {@code templates/login.html} shows. */
@View("login")
@Getter
@Setter
public class LoginPage {
    private boolean wrong;
}
