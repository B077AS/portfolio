package [[package]].config;

import io.github.b077as.summer.client.Http;
import io.github.b077as.summer.core.Module;
import io.github.b077as.summer.core.Provide;

import java.time.Duration;

/** The services that the application calls. A component asks for one by its name: {@code Http github}. */
@Module
public class Services {

    @Provide
    public static Http github() {
        return Http.to("https://api.github.com")
                .header("Accept", "application/vnd.github+json")
                .timeout(Duration.ofSeconds(10))
                .build();
    }
}
