package [[package]];

~if examples
import [[package]].model.NewNote;
import [[package]].model.Note;
~end
import io.github.b077as.summer.test.SummerTest;
import io.github.b077as.summer.test.TestClient;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

~if data
@SummerTest(value = [[Name]].class, properties = "db.url=jdbc:h2:mem:test")
~else
@SummerTest([[Name]].class)
~end
class [[Name]]Test {

~if examples
    @Test
    void aNoteCanBeAddedAndRead(TestClient client) {
~if login
        TestClient user = client.asUser("1");
        Note added = user.post("/api/notes").json(new NewNote("Buy milk")).send().expect(200).json(Note.class);

        assertEquals("Buy milk", user.get("/api/notes/" + added.id()).send().expect(200).json(Note.class).text());
~else
        Note added = client.post("/api/notes").json(new NewNote("Buy milk")).send().expect(200).json(Note.class);

        assertEquals("Buy milk", client.get("/api/notes/" + added.id()).send().expect(200).json(Note.class).text());
~end
    }

    @Test
    void aNoteNeedsAText(TestClient client) {
~if login
        client.asUser("1").post("/api/notes").json(new NewNote("")).send().expect(400);
    }

    @Test
    void nobodyReadsWithoutALogin(TestClient client) {
        client.get("/api/notes").header("Accept", "application/json").send().expect(401);
    }
~else
        client.post("/api/notes").json(new NewNote("")).send().expect(400);
    }
~end
~else
    @Test
    void itSaysHello(TestClient client) {
~if login
        assertEquals("Hello, Ada!", client.asUser("1").get("/hello/Ada").send().expect(200).text());
~else
        assertEquals("Hello, Ada!", client.get("/hello/Ada").send().expect(200).text());
~end
    }
~end
}
