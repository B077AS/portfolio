package com.williamsolari.summer.controller;

import com.williamsolari.summer.view.ErrorPage;
import io.github.b077as.summer.http.Request;
import io.github.b077as.summer.pages.Redirect;
import io.github.b077as.summer.web.Catch;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.HttpError;
import io.github.b077as.summer.web.NotFound;
import lombok.extern.slf4j.Slf4j;

/** The error page of the Summer site. It keeps the real status: a redirect home would hide broken links from search engines. */
@Slf4j
@Controller(site = "summer")
public class SummerErrors {
    @Catch
    public ErrorPage unknownPage(NotFound e, Request request) {
        String path = request.rawPath();
        if (path.matches("(/[^/]+)+/")) throw Redirect.permanent(path.substring(0, path.length() - 1));      // one address per page
        return page(404, "Page not found");
    }

    @Catch
    public ErrorPage refused(HttpError e) {
        return page(e.status().code(), "Something went wrong");
    }

    @Catch
    public ErrorPage broken(Exception e) {
        log.error("A page of the Summer site failed", e);
        return page(500, "Something went wrong");
    }

    private static ErrorPage page(int status, String title) {
        ErrorPage page = new ErrorPage();
        page.setStatus(status);
        page.setTitle(title);
        return page;
    }
}
