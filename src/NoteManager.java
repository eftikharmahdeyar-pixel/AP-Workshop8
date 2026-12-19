import java.util.ArrayList;

public class NoteManager {

    private ArrayList<Note> notes;
    private StorageManager storageManager;
    public NoteManager() {
        //this.notes = new ArrayList<>();
        this.storageManager = new StorageManager();
        this.notes = storageManager.loadNotes();

    }
    public boolean addNote(Note note) throws DuplicateNoteException {

        for (int i = 0; i < notes.size(); i++) {
            String existingTitle = notes.get(i).getTitle();

            if (existingTitle.equalsIgnoreCase(note.getTitle())) {
                throw new DuplicateNoteException("Note title already exists");
            }
        }

        notes.add(note);

        if (storageManager.saveNotes(notes)) {
            return true;
        } else {
            notes.remove(notes.size() - 1);
            return false;
        }
    }

    public boolean removeNote(String title) {
        title = title.trim();

        for (int i = 0; i < notes.size(); i++) {

            if (notes.get(i).getTitle().equalsIgnoreCase(title)) {

                Note removedNote = notes.remove(i);

                if (storageManager.saveNotes(notes)) {
                    return true;
                } else {
                    notes.add(i, removedNote);
                    return false;
                }
            }
        }

        return false;
    }
    public ArrayList<Note> getAllNotes() {
        return new ArrayList<>(notes);
    }
    public Note findNote(String title) {

        for (int i = 0; i < notes.size(); i++) {

            if (notes.get(i).getTitle().equalsIgnoreCase(title)) {
                return notes.get(i);
            }
        }

        return null;
    }
    public boolean hasNotes() {
        return !notes.isEmpty();
    }

}