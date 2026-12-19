import java.util.Scanner;
import java.util.ArrayList;
import java.io.File;
import java.io.FileWriter;
import java.io.BufferedWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;


public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        NoteManager manager = new NoteManager();
        DateTimeFormatter dateFormatter =
                DateTimeFormatter.ofPattern("dd/MM/yyyy");
        boolean running = true;

        while (running) {

            System.out.println("\n====Notes Application===");
            System.out.println("1. Add Note");
            System.out.println("2. View Notes");
            System.out.println("3. Remove Note");
            System.out.println("4. Export Note");
            System.out.println("5. Exit");

            System.out.print("Choose an option: ");

            String choice = scanner.nextLine();

            switch (choice) {
                case "1":{

                    System.out.print("Enter note title: ");
                    String title = scanner.nextLine();

                    if (title.trim().isEmpty()) {

                        System.out.println("Title cannot be empty!");
                        break;

                    }

                    title = title.trim();

                    if (title.matches(".*[\\\\/:*?\"<>|].*")
                            || title.endsWith(".")
                            || title.endsWith(" ")) {

                        System.out.println("Title contains invalid characters for a file name!");
                        break;
                    }

                    System.out.println("Enter note content:");
                    System.out.println("Write :end to finish.");
                    System.out.println("Write :back to cancel.");
                    StringBuilder content = new StringBuilder();
                    boolean cancelled = false;

                    while (true) {
                        String line = scanner.nextLine();

                        if (line.trim().equals(":end")) {
                            break;
                        }

                        if (line.trim().equals(":back")) {
                            cancelled = true;
                            break;
                        }

                        content.append(line).append("\n");
                    }
                    if (cancelled) {
                        System.out.println("Adding note cancelled!");
                        break;
                    }

                    if (content.toString().trim().isEmpty()) {
                        System.out.println("Content cannot be empty!");
                        break;
                    }

                    Note note = new Note(title, content.toString());

                    try {
                        if (manager.addNote(note)) {
                            System.out.println("Note added successfully!");
                        } else {
                            System.out.println("Note could not be saved!");
                        }

                    } catch (DuplicateNoteException e) {
                        System.out.println("Error: " + e.getMessage());
                    }

                    break;}

                case "2":{

                    if (!manager.hasNotes()) {
                        System.out.println("No notes available.");
                        break;
                    }
                    ArrayList<Note> notes = manager.getAllNotes();

                    System.out.println("\n===== Notes List =====");

                    for (int i = 0; i < notes.size(); i++) {
                        Note note = notes.get(i);

                        System.out.println((i + 1) + ". " + note.getTitle()
                                + " | Date: " + note.getCreationDate().format(dateFormatter));
                    }
                    System.out.print("\nEnter note number to view (0 to go back): ");

                    String input = scanner.nextLine();

                    if (input.equals("0")) {
                        break;
                    }

                    try {
                        int index = Integer.parseInt(input);


                        if (index < 1 || index > notes.size()) {
                            System.out.println("Invalid note number!");
                            break;
                        }

                        Note selectedNote = notes.get(index - 1);

                        System.out.println("\n===== Note Details =====");
                        System.out.println("Title: " + selectedNote.getTitle());
                        System.out.println("Date: " + selectedNote.getCreationDate().format(dateFormatter));
                        System.out.println("Content:");
                        System.out.println(selectedNote.getContent());

                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number!");
                    }

                    break;}

                case "3": {

                    if (!manager.hasNotes()) {
                        System.out.println("No notes available.");
                        break;
                    }

                    ArrayList<Note> notes = manager.getAllNotes();

                    System.out.println("\n===== Notes List =====");

                    for (int i = 0; i < notes.size(); i++) {
                        System.out.println((i + 1) + ". " + notes.get(i).getTitle());
                    }

                    System.out.print("Enter note title to remove (0 to go back): ");
                    String title = scanner.nextLine();

                    if (title.equals("0")) {
                        break;
                    }
                    if (title.trim().isEmpty()) {
                        System.out.println("Title cannot be empty!");
                        break;
                    }
                    title = title.trim();

                    boolean removed = manager.removeNote(title);

                    if (removed) {
                        System.out.println("Note removed successfully!");
                    } else if (manager.findNote(title) != null) {
                        System.out.println("Could not save changes. Note was not removed.");
                    } else {
                        System.out.println("Note not found!");
                    }
                    break;
                }

                case "4": {

                    if (!manager.hasNotes()) {
                        System.out.println("No notes available.");
                        break;
                    }

                    ArrayList<Note> notes = manager.getAllNotes();

                    System.out.println("\n===== Notes List =====");

                    for (int i = 0; i < notes.size(); i++) {
                        System.out.println((i + 1) + ". " + notes.get(i).getTitle());
                    }

                    System.out.print("Enter note number to export (0 to go back): ");
                    String input = scanner.nextLine();

                    if (input.equals("0")) {
                        break;
                    }

                    try {
                        int index = Integer.parseInt(input);

                        if (index < 1 || index > notes.size()) {
                            System.out.println("Invalid note number!");
                            break;
                        }

                        Note selectedNote = notes.get(index - 1);

                        String fileName = selectedNote.getTitle();

                        File exportDir = new File("export");

                        if (!exportDir.exists()) {
                            if (!exportDir.mkdirs()) {
                                System.out.println("Error: Could not create export directory!");
                                break;
                            }
                        }

                        if (!exportDir.isDirectory()) {
                            System.out.println("Error: Export path is not a directory!");
                            break;
                        }

                        File exportFile = new File(exportDir, fileName + ".txt");

                        try (BufferedWriter writer =
                                     new BufferedWriter(new FileWriter(exportFile))) {

                            writer.write("Title: " + selectedNote.getTitle());
                            writer.newLine();

                            writer.write("Date: " + selectedNote.getCreationDate().format(dateFormatter));
                            writer.newLine();

                            writer.newLine();

                            writer.write(selectedNote.getContent());

                        } catch (IOException e) {
                            System.out.println("Error exporting note: " + e.getMessage());
                            break;
                        }

                        System.out.println("Note exported successfully!");
                        System.out.println("File location: " + exportFile.getAbsolutePath());
                    } catch (NumberFormatException e) {
                        System.out.println("Please enter a valid number!");
                    }

                    break;
                }

                case "5":
                    running = false;
                    System.out.println("Goodbye!");
                    break;

                default:
                    System.out.println("Invalid option!");
            }
        }

        scanner.close();

    }
}