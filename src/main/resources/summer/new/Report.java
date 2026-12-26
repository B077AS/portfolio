package [[package]].service;

import [[package]].repository.Notes;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.scheduler.Daily;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** A job. There are also {@code @Every("10m")}, {@code @Weekly}, {@code @Monthly} and {@code @Cron}. */
@Slf4j
@Component
@RequiredArgsConstructor
public class Report {
    private final Notes notes;

    @Daily("08:00")
    public void countNotes() {
        log.info("There are {} notes", notes.count());
    }
}
