package com.williamsolari.portfolio;

import com.williamsolari.WilliamSolariApplication;
import io.github.b077as.summer.mail.Mailer;
import io.github.b077as.summer.test.SummerTest;
import io.github.b077as.summer.test.TestClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SummerTest(value = WilliamSolariApplication.class, properties = {"mail.capture=true", "scheduler.manual=true"})
class ContactTest {
    private static final Map<String, String> MESSAGE = Map.of("name", "Ada", "email", "ada@example.com", "message", "Hello\nthere", "website", "");

    private static Map<String, String> with(String field, String value) {
        var changed = new HashMap<>(MESSAGE);
        changed.put(field, value);
        return changed;
    }

    @Test
    void aMessageReachesTheMailbox(TestClient client, Mailer mailer) {
        assertTrue(client.post("/contact").form(MESSAGE).send().expect(200).text().contains("Message sent"));
        var mail = mailer.sent().getFirst();
        assertEquals("Portfolio contact from Ada", mail.subject());
        assertTrue(mail.text().contains("Email: ada@example.com") && mail.text().contains("there"), mail.text());
        assertTrue(mail.raw().contains("Reply-To: ada@example.com"), mail.raw());
    }

    @Test
    void aBotIsToldThatItWorked(TestClient client, Mailer mailer) {
        client.post("/contact").form(with("website", "https://spam.example")).send().expect(200);
        assertTrue(mailer.sent().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"name, '  '", "name, 'Ada\r\nBcc: other@example.com'", "email, ada", "email, ''", "message, ''"})
    void whatIsNotFilledInWellIsRefused(String field, String value, TestClient client, Mailer mailer) {
        assertTrue(client.post("/contact").form(with(field, value)).send().expect(400).text().contains("Please fill in every field"));
        assertTrue(mailer.sent().isEmpty());
    }

    @Test
    void aMessageThatIsTooLongIsRefused(TestClient client, Mailer mailer) {
        client.post("/contact").form(with("message", "x".repeat(2001))).send().expect(400);
        assertTrue(mailer.sent().isEmpty());
    }

    @Test
    void anotherSiteCannotSendTheForm(TestClient client, Mailer mailer) {
        client.post("/contact").header("Origin", "https://evil.example").header("Sec-Fetch-Site", "cross-site").form(MESSAGE).send().expect(403);
        assertTrue(mailer.sent().isEmpty());
    }

    @Test
    void theSixthMessageInAnHourIsRefused(TestClient client, Mailer mailer) {
        for (int i = 0; i < 5; i++) client.post("/contact").form(MESSAGE).send().expect(200);
        var answer = client.post("/contact").form(MESSAGE).send().expect(429);
        assertTrue(answer.text().contains("Too many messages"), answer.text());
        assertNotNull(answer.header("Retry-After"));
        assertEquals(5, mailer.sent().size());
    }
}
