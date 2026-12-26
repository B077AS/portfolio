package com.williamsolari.portfolio.controller;

import com.williamsolari.portfolio.view.PrivacyPage;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;

@Controller
public class PrivacyController {
    @Get("/privacy")
    public PrivacyPage privacy() {
        return new PrivacyPage();
    }
}
