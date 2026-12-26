package [[package]].repository;

import [[package]].model.Account;
~if data
import io.github.b077as.summer.data.Query;
import io.github.b077as.summer.data.Repo;

import java.util.Optional;

public interface Accounts extends Repo<Account, String> {

    @Query("select * from accounts where login = :login")
    Optional<Account> named(String login);
}
~else
import io.github.b077as.summer.core.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Keeps the accounts in memory: they are gone after a restart. */
@Component
public class Accounts {
    private final Map<String, Account> byId = new ConcurrentHashMap<>();

    public Optional<Account> find(String id) {
        return Optional.ofNullable(byId.get(id));
    }

    public Optional<Account> named(String login) {
        return byId.values().stream().filter(account -> account.login().equals(login)).findFirst();
    }

    public Account save(Account account) {
        byId.put(account.id(), account);
        return account;
    }

    public long count() {
        return byId.size();
    }
}
~end
