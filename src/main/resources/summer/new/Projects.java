package [[package]].service;

import io.github.b077as.summer.client.Http;
import io.github.b077as.summer.core.Component;
import lombok.RequiredArgsConstructor;

import java.util.Optional;

/** Reads projects from GitHub. */
@Component
@RequiredArgsConstructor
public class Projects {
    private final Http github;

    public record Project(String name, Optional<String> description) {
    }

    public Project find(String owner, String name) {
        return github.get("/repos/" + owner + "/" + name).send().json(Project.class);
    }
}
