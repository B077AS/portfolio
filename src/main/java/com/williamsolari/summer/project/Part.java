package com.williamsolari.summer.project;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.Locale;

/** What a new project can have, as on the page. */
@Getter
@RequiredArgsConstructor
public enum Part {
    PAGES("Web pages", "file-code", "HTML pages, checked by the build"),
    DATA("Database", "database", "Tables, queries and transactions"),
    LOGIN("Login", "shield-lock", "Every route needs a login. With web pages it is a form, without them a token"),
    JOBS("Jobs", "clock-outline", "What runs every night or every ten minutes"),
    MAIL("Mail", "email-outline", "Sends mails over SMTP"),
    OPENAPI("API description", "api", "Swagger UI, made from your code"),
    CLIENT("Calls to other services", "swap-horizontal", "An HTTP client for the APIs of others"),
    EXAMPLES("Example code", "test-tube", "A small list of notes that uses what you chose"),
    DOCKER("Dockerfile", "server-network", "The application as a container");

    /** The last ones are not modules of Summer. */
    public static final List<Part> MODULES = List.of(values()).subList(0, 7);
    public static final List<Part> EXTRAS = List.of(values()).subList(7, 9);

    private final String title;
    private final String icon;
    private final String text;

    /** Its name in an address, and in the files of a project. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }
}
