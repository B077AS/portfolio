package [[package]].view;

import [[package]].model.NewNote;
import [[package]].model.Note;
import io.github.b077as.summer.pages.View;
import io.github.b077as.summer.web.Input;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/** What {@code templates/home.html} shows. */
@View("home")
@Getter
@Setter
public class HomePage {
    private Input<NewNote> form;
    private List<Note> notes;
}
