package com.williamsolari.config;

import io.github.b077as.summer.core.Use;
import io.github.b077as.summer.mail.Mailer;
import io.github.b077as.summer.pages.Pages;
import io.github.b077as.summer.scheduler.Scheduler;
import io.github.b077as.summer.security.Security;
import io.github.b077as.summer.starter.ServerModule;

/** What the application takes from Summer. */
@Use({
        ServerModule.class,
        Security.class,
        Pages.class,
        Mailer.class,
        Scheduler.class
})
public class Modules { }
