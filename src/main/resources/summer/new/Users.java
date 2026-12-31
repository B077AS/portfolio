package [[package]].service;

import [[package]].model.Account;
import [[package]].repository.Accounts;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.core.Setup;
import io.github.b077as.summer.security.Passwords;
import io.github.b077as.summer.security.UserStore;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;
import java.util.UUID;

/** Where Summer finds the users. */
@Slf4j
@Component
@RequiredArgsConstructor
public class Users implements UserStore {
    private final Accounts accounts;

    @Config("app.first-password")
    private final Optional<String> firstPassword;

    @Override
    public Optional<Account> byId(String id) {
        return accounts.find(id);
    }

    @Override
    public Optional<Account> byLogin(String login) {
        return accounts.named(login);
    }

    public Account add(String login, String password) {
        return accounts.save(new Account(UUID.randomUUID().toString(), login, Passwords.hash(password)));
    }

    /** Somebody has to be the first. */
    @Setup
    public void addTheFirst() {
        if (accounts.count() > 0) {
            return;
        }
        if (firstPassword.isPresent()) {
            add("admin", firstPassword.get());
            return;
        }
        String password = UUID.randomUUID().toString();
        add("admin", password);
        log.warn("There was no account yet. Log in as admin with the password {}", password);
    }
}
