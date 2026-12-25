package com.williamsolari.portfolio.service;

import com.williamsolari.portfolio.model.ContactRequest;
import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.core.Config;
import io.github.b077as.summer.mail.Mail;
import io.github.b077as.summer.mail.Mailer;

/** Sends what somebody wrote in the contact form to me. Answering the mail answers that person. */
@Component
public class ContactMail {
    private final Mailer mailer;
    private final String to;

    public ContactMail(Mailer mailer, @Config("site.contact") String to) {
        this.mailer = mailer;
        this.to = to;
    }

    public void send(ContactRequest form) {
        mailer.send(Mail.to(to)
                .replyTo(form.email())
                .subject("Portfolio contact from " + form.name().strip())
                .text("""
                        New message from the portfolio contact form.

                        Name: %s
                        Email: %s

                        %s
                        """.formatted(form.name(), form.email(), form.message())));
    }
}
