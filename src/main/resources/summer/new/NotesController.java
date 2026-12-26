package [[package]].controller;

import [[package]].model.NewNote;
import [[package]].model.Note;
import [[package]].repository.Notes;
import io.github.b077as.summer.web.Controller;
import io.github.b077as.summer.web.Get;
import io.github.b077as.summer.web.NotFound;
import io.github.b077as.summer.web.Post;
import lombok.RequiredArgsConstructor;

import java.time.Instant;
import java.util.List;

/** The notes as JSON. */
@Controller("/api/notes")
@RequiredArgsConstructor
public class NotesController {
    private final Notes notes;

~if openapi
    /** The newest notes, 50 at most. */
~end
    @Get
    public List<Note> newest() {
        return notes.newest();
    }

~if openapi
    /**
     * Reads one note.
     *
     * @throws NotFound there is no such note
     */
~end
    @Get("/{id}")
    public Note one(long id) {
        return notes.find(id).orElseThrow(() -> new NotFound("there is no note " + id));
    }

~if openapi
    /** Adds a note. */
~end
    @Post
    public Note add(NewNote body) {
        return notes.save(new Note(0, body.text(), Instant.now()));
    }
}
