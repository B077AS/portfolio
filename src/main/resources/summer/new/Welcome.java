package [[package]].service;

import io.github.b077as.summer.core.Component;
import io.github.b077as.summer.mail.Mail;
import io.github.b077as.summer.mail.Mailer;
import lombok.RequiredArgsConstructor;

/** Sends a mail. While {@code mail.capture} is on, nothing leaves your computer. */
@Component
@RequiredArgsConstructor
public class Welcome {
    private final Mailer mailer;

    public void send(String email, String name) {
        mailer.send(Mail.to(email)
                .subject("Welcome")
                .text("Hello " + name + ", it is nice to have you here."));
    }
}
