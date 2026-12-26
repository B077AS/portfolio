package [[package]].model;

~if data
import io.github.b077as.summer.data.Id;
import io.github.b077as.summer.data.Table;
import io.github.b077as.summer.data.Unique;
~end
import io.github.b077as.summer.security.User;

/** Somebody who can log in. */
~if data
@Table("accounts")
public record Account(
        @Id String id,
        @Unique String login,
        String passwordHash) implements User {
}
~else
public record Account(String id, String login, String passwordHash) implements User {
}
~end
