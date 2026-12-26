package com.williamsolari.summer.project;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Locale;

@Getter
@RequiredArgsConstructor
public enum DatabaseKind {
    H2("H2, needs no server", false),
    SQLITE("SQLite, needs no server", false),
    POSTGRESQL("PostgreSQL", true),
    MYSQL("MySQL", true),
    MARIADB("MariaDB", true);

    private final String title;
    private final boolean server;

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
