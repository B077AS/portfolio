package com.williamsolari.portfolio.controller;

import io.github.b077as.summer.http.Response;
import io.github.b077as.summer.http.Status;
import io.github.b077as.summer.pages.Redirect;
import io.github.b077as.summer.security.TooManyAttempts;
import io.github.b077as.summer.web.Catch;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.HttpError;
import io.github.b077as.summer.web.NotFound;

/** What the portfolio answers when something is wrong. */
@Controller
public class ErrorController {
    /** The portfolio is a single page: anything unknown goes back to it. */
    @Catch
    public Redirect unknownPage(NotFound e) {
        return new Redirect("/");
    }

    /** More messages from one visitor than the contact form takes. */
    @Catch
    public HttpError tooManyMessages(TooManyAttempts e, Response response) {
        response.header("Retry-After", Long.toString(e.retrySeconds()));
        return new HttpError(Status.TOO_MANY_REQUESTS, "Too many messages sent recently - please try again later.");
    }
}
