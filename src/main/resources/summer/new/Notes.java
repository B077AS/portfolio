package [[package]].repository;

import [[package]].model.Note;
~if data
import io.github.b077as.summer.data.Query;
import io.github.b077as.summer.data.Repo;

import java.util.List;

public interface Notes extends Repo<Note, Long> {

    @Query("select * from notes order by id desc limit 50")
    List<Note> newest();
}
~else
import io.github.b077as.summer.core.Component;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicLong;

/** Keeps the notes in memory: they are gone after a restart. */
@Component
public class Notes {
    private final List<Note> all = new CopyOnWriteArrayList<>();
    private final AtomicLong lastId = new AtomicLong();

    public List<Note> newest() {
        return all.reversed().stream().limit(50).toList();
    }

    public Optional<Note> find(long id) {
        return all.stream().filter(note -> note.id() == id).findFirst();
    }

    public Note save(Note note) {
        Note saved = new Note(lastId.incrementAndGet(), note.text(), note.createdAt());
        all.add(saved);
        return saved;
    }

    public long count() {
        return all.size();
    }
}
~end
