package [[package]].service;

import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.redis.Counters;
import io.github.b077as.summer.redis.Redis;

import java.time.Duration;

/** Counts in Redis, so all servers count together. There are also {@code values}, {@code sets}, {@code rankings} and {@code locks}. */
@Component
public class Views {
    private final Counters views;

    public Views(Redis redis) {
        this.views = redis.counters("views", Duration.ofDays(1));
    }

    public long seen(String page) {
        return views.add(page);
    }
}
