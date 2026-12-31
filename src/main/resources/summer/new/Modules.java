package [[package]].config;

import io.github.b077as.summer.core.Use;
~if data
import io.github.b077as.summer.data.Database;
~end
~if mail
import io.github.b077as.summer.mail.Mailer;
~end
~if openapi
import io.github.b077as.summer.openapi.OpenApi;
~end
~if pages
import io.github.b077as.summer.pages.Pages;
~end
~if redis
import io.github.b077as.summer.redis.Redis;
~end
~if jobs
import io.github.b077as.summer.scheduler.Scheduler;
~end
~if login
~if pages
import io.github.b077as.summer.security.FormLogin;
~else
import io.github.b077as.summer.security.TokenLogin;
~end
~end
import io.github.b077as.summer.starter.ServerModule;

/** What the application takes from Summer. */
@Use({
~if pages
        Pages.class,
~end
~if data
        Database.class,
~end
~if redis
        Redis.class,
~end
~if login
~if pages
        FormLogin.class,
~else
        TokenLogin.class,
~end
~end
~if jobs
        Scheduler.class,
~end
~if mail
        Mailer.class,
~end
~if openapi
        OpenApi.class,
~end
        ServerModule.class
})
public class Modules {
}
