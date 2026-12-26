package [[package]].model;

~if data
import io.github.b077as.summer.data.Id;
import io.github.b077as.summer.data.Length;
import io.github.b077as.summer.data.Table;

~end
import java.time.Instant;

~if data
/** A row of the table {@code notes}. */
@Table("notes")
public record Note(
        @Id long id,
        @Length(max = 500) String text,
        Instant createdAt) {
}
~else
public record Note(long id, String text, Instant createdAt) {
}
~end
