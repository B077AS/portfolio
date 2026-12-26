package [[package]].controller;

import [[package]].model.NewNote;
import [[package]].model.Note;
import [[package]].repository.Notes;
import [[package]].view.HomePage;
import io.github.b077as.summer.pages.Redirect;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import io.github.b077as.summer.web.Input;
import io.github.b077as.summer.web.Post;
import lombok.RequiredArgsConstructor;

import java.time.Instant;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final Notes notes;

    @Get("/")
    public HomePage home() {
        return page(Input.empty());
    }

    @Post("/")
    public HomePage add(Input<NewNote> form) {
        if (!form.ok()) {
            return page(form);
        }
        notes.save(new Note(0, form.value().text(), Instant.now()));
        throw new Redirect("/").once("saved", "Saved.");
    }

    private HomePage page(Input<NewNote> form) {
        HomePage page = new HomePage();
        page.setForm(form);
        page.setNotes(notes.newest());
        return page;
    }
}
