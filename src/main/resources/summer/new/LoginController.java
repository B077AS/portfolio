package [[package]].controller;

import [[package]].view.LoginPage;
import io.github.b077as.summer.http.Request;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;

/** Shows the form. Summer itself answers it. */
@Controller("/login")
public class LoginController {

    @Get
    public LoginPage login(Request request) {
        LoginPage page = new LoginPage();
        page.setWrong(request.rawQuery() != null && request.rawQuery().contains("error"));
        return page;
    }
}
