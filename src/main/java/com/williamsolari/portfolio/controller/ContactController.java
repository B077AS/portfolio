package com.williamsolari.portfolio.controller;

import com.williamsolari.portfolio.model.ContactRequest;
import com.williamsolari.portfolio.service.ContactMail;
import io.github.b077as.summer.http.Status;
import io.github.b077as.summer.security.Limit;
import io.github.b077as.summer.web.BadRequest;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.HttpError;
import io.github.b077as.summer.web.Input;
import io.github.b077as.summer.web.Post;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller("/contact")
@RequiredArgsConstructor
public class ContactController {
    private static final Sent SENT = new Sent("Message sent - I'll get back to you soon.");

    private final ContactMail mail;

    /** What the form shows when it worked. An error carries its text in {@code detail}. */
    public record Sent(String message) {
    }

    @Post
    @Limit(value = 5, per = "1h")
    public Sent submit(Input<ContactRequest> form) {
        if (!form.text("website").isBlank()) {      // a hidden field: only a bot fills it in
            log.debug("A bot filled in the contact form");
            return SENT;
        }
        if (!form.ok()) {
            throw new BadRequest("Please fill in every field with a valid email address.");
        }
        try {
            mail.send(form.value());
        } catch (RuntimeException e) {
            log.error("The contact message could not be sent", e);
            throw new HttpError(Status.BAD_GATEWAY, "Something went wrong sending your message - please try again later.");
        }
        return SENT;
    }
}
