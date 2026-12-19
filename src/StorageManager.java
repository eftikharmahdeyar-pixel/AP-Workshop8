    import java.io.*;
    import java.util.ArrayList;

    public class StorageManager {

        private static final String FILE_NAME = "notes.dat";

        public boolean saveNotes(ArrayList<Note> notes) {

            try (ObjectOutputStream out =
                         new ObjectOutputStream(
                                 new FileOutputStream(FILE_NAME))) {

                out.writeObject(notes);
                return true;

            } catch (IOException e) {
                System.out.println("Error saving notes: " + e.getMessage());
                return false;
            }
        }
        public ArrayList<Note> loadNotes() {

            try (ObjectInputStream in =
                         new ObjectInputStream(
                                 new FileInputStream(FILE_NAME))) {

                return (ArrayList<Note>) in.readObject();

            } catch (FileNotFoundException e) {

                return new ArrayList<>();

            } catch (IOException | ClassNotFoundException e) {

                System.out.println("Error loading notes: " + e.getMessage());
                return new ArrayList<>();
            }
        }

    }