// LMS.java
import com.sun.source.tree.ImportTree;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class LMS {
    /*
    Imports: bring in classes for I/O (BufferedReader, BufferedWriter,
    exceptions), Path/Files APIs, and collection/utility classes (List,
    ArrayList, Scanner, etc.).
    Start of the LMS Class (the application controller/manager).
     */
    private List<Patron> patrons = new ArrayList<>();
    /*
    In-memory list holds all Patron objects.
     */
    private Scanner scanner = new Scanner(System.in);
    /*
    Scanner reading user input from standard input (console). Good for CLI
    prompts.
     */
    private final String DATA_FILE = "patrons.csv";
    /*
    Constant filename used for saving/loading the data.
     */
    public static void main(String[] args){
        new LMS().run();
    }
    /*
    the main is the program entry point. It constructs an LMD and calls run().
     */
    public void run(){
        loadFromFileIfExists();
        boolean running = true;
        while(running){
            showMenu();
            String choice = scanner.nextLine().trim();
            switch (choice){
                case "1": addPatronFromCLI(); break;
                case "2": importFromFileCLI(); break;
                case "3": removePatronByIDCLI(); break;
                case "4": displayAllPatrons(); break;
                case "5": saveToFile(); break;
                case "6": running = false; break;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
        System.out.println("Goodbye.");
        /*
        run() is the the main loop:
        Calls loadFromFileIfExists() to preload saved data.
        Loops showing menu, reads user input, switch dispatches to appropriate
        action.
        Scanner.nextLine().trim() trims whitespace.
        When the user picks 6, running becomes false and loop ends
         */
    }
    private void showMenu() {
        System.out.println("\nLibrary Management System- Main Menu");
        System.out.println("1. Add Patron(manual)");
        System.out.println("2. Import patrons from CSV file");
        System.out.println("3. Remove patron by ID");
        System.out.println("4. Display all patrons");
        System.out.println("5. Save data to file");
        System.out.println("6. Exit");
        System.out.print("Enter a choice: ");
    }
    /*
    Prints the CLI menu. System.out.print("Enter Choice: ") keeps the cursor
    on the same line.
    // --- CLI Helpers ---
    Will divide logical sections.
     */
    private void addPatronFromCLI() {
        System.out.print("Enter 7-digit Patron ID: ");
        String id = scanner.nextLine().trim();
        if (!Patron.isValidId(id)) {
            System.out.println("Invalid ID. Must be exactly 7 digits.");
            return;
        }
        if (getById(id) !=null) {
            System.out.println("ID already exists.");
            return;
        }

        System.out.print("Enter Full Name: ");
        String name = scanner.nextLine().trim();
        System.out.print("Enter address: ");
        String address = scanner.nextLine().trim();
        System.out.print("Enter overdue Fine (0.00 - 250.00): ");
        String fineStr = scanner.nextLine().trim();
        double fine;
        try {
            fine = Double.parseDouble(fineStr);
        } catch (NumberFormatException e) {
            System.out.println("Invalid Fine Value.");
            return;
        }
        Patron p = new Patron(id, name, address, fine);
        if (!p.isValid()) {
            System.out.println("Patron data is invalid (check all fields and fine ranges.");
            return;
        }
        patrons.add(p);
        System.out.println("Patron added: " + p);
        /*
        addPatronFromCLI() prompts for each field. Key points:
        Validates the ID Format with Patron.isValidId.
        Checks for duplicate ID with getById(id).
        Reads name/address and fine as strings; parses fine with
        Double.parseDouble inside a try/catch.
        Construct Patron, calls p.isValid(), then adds to patrons and
        acknowledges the user.
         */
    }
    public void importFromFileCLI() {
        System.out.print("Enter CSV filename to import: ");
        String filename = scanner.nextLine().trim();
        ImportResult r = addPatronFromFile(filename);
        System.out.println(String.format("Imported: %d, Skipped: %d, Errors: %d", r.imported, r.skipped, r.errors));
        /*
        Prompts filename -> calls addPatronFromFile(filename) -> prints summary
        (counts of imported/skipped/errors).
         */
    }
    public void removePatronByIDCLI() {
        System.out.print("Enter 7-digit Patron ID to remove: ");
        String id = scanner.nextLine().trim();
        boolean removed = removePatronByID(id);
        System.out.println(removed ? "Removed." : "No patron with that ID.");
        /*
        Prompt ID, call removePatronByID, print the result.
        // --- Core operations ---
        Another logical Divider
         */
    }
    public Patron getById(String id) {
        for (Patron p : patrons) {
            if(p.getPatronId().equals(id)) return p;
        }
        return null;
        /*
        Linear search through patrons to find a Patron by ID. Returns null
        if not found. This is O(n). For faster lookups, it could use a
        Map<String,Patron> (ID->Patron).
         */
    }
    public boolean removePatronByID(String id) {
        Patron p = getById(id);
        if (p != null) {
            patrons.remove(p);
            return true;
        }
        return false;
        /*
        Removes the patron (if found) and returns success true / false.
         */
    }
    public void displayAllPatrons() {
        if (patrons.isEmpty()) {
            System.out.println("No patrons.");
            return;
        }
        System.out.println("\nPatronID | Name | Address | Fine");
        System.out.println("------------------------------------------------");
        for (Patron p : patrons) {
            System.out.println(p);
        }
    }
    /*
    Nicely prints header and then each patron using Patron.toString().
     */
    public void saveToFile() {
        Path tmp = Paths.get(DATA_FILE + ".tmp");
        try (BufferedWriter w = Files.newBufferedWriter(tmp)) {
            w.write("PatronID,Name,Address,OverdueFine\n");
            for (Patron p : patrons) {
                w.write(p.toCSV());
                w.write("\n");
            }
        } catch (IOException e) {
            System.out.println("Error writing file: " + e.getMessage());
            return;
        }
        try {
            Files.move(tmp, Paths.get(DATA_FILE), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            System.out.println("Saved to " + DATA_FILE);
        } catch (IOException e) {
            System.out.println("Failed to replace original file:  " + e.getMessage());
        }
    }
    /*
    Saves data to disk in a safe way:
    Writes to a temp file (patrons.csv.tmp) inside a try-with-resources
    (ensures BufferedWriter is closed)
    Writes CSV header and each patron toCSV() row.
    Then attempts to atomically move/replace the original patrons.csv
    with the temp file (reduces risk of partial writes).
    If writing or moving fails, prints an error.
    Note: ATOMIC_MOVE may not be supported on all platforms/filesystems-handle
    gracefully or fallaback if necessary.
     */
    public void loadFromFileIfExists() {
        Path path = Paths.get(DATA_FILE);
        if (Files.notExists(path)) {
            System.out.println("Loading data from " + DATA_FILE+ "...");
            ImportResult r = addPatronFromFile(DATA_FILE);
            System.out.println(String.format("Loaded: %d, Skipped: %d, Errors: %d", r.imported, r.skipped, r.errors));
        }
    }
    /*
    On Startup, if patron.csv exists, it calls addPatronFromFile to load
    entries and prints a brief summary.
     */
    // Simple CSV parser: handles quoted fields (basic)
    public ImportResult addPatronFromFile(String filename) {
        int imported = 0;
        int skipped = 0;
        int errors = 0;
        Path p = Paths.get(filename);
        if (!Files.exists(p)) {
            System.out.println("File not found: " + filename );
            return new ImportResult(imported, skipped, errors);
        }
        try (BufferedReader r = Files.newBufferedReader(p)) {
            String line = r.readLine(); // header optional
            // If header looks like data, can be handled, but we assume the first line is a header.
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                // Very simple CSV split that tolerates quoted fields with commas
                List<String> fields = splitCsv(line);
                if (fields.size() < 4) {
                    errors++;
                    continue;
                }
                String id = stripQuotes(fields.get(0));
                String name = stripQuotes(fields.get(1));
                String address = stripQuotes(fields.get(2));
                String fineStr = stripQuotes(fields.get(3));
                double fine;
                try {
                    fine = Double.parseDouble(fineStr);
                } catch (NumberFormatException e) {
                    errors++; continue;
                }
                if (!Patron.isValidId(id)) { skipped++; continue; }
                if (getById(id) != null) { skipped++; continue; }
                Patron patron = new Patron(id, name, address, fine);
                if (!patron.isValid()) { errors++; continue; }
                patrons.add(patron);
                imported++;
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return new ImportResult(imported, skipped, errors);
    }
    /*
addPatronFromFile reads a CSV file and returns counts in an ImportResult.
Important steps:
If file doesnt exist, return zeros
Reads first line into line (assumes header), then loops through subsequent
lines. (NoteL if file doesn't have header, this will skip first data row
can improve by detecting header.)
splitCsv(line) tries to split the row into fields while supporting quoted
commas.
Validates number of fields, parses fields removing quotes, parses the fine
as a double
If ID invalid or duplicate, increments skipped. If parsing/validation fails,
increments errors. Valid rows produce a new Patron added to patrons and
imported++
 */
// Utility: VERY simple CSV splitter that handles quoted fields
    private List<String> splitCsv(String line){
        List<String> out = new ArrayList<>();
        boolean inQuotes = false;
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c== '"') {
                // handle escaped quotes
                if (inQuotes && i +1 < line.length() && line.charAt(i+1) == '"') {
                    cur.append('"');
                    i++; // skip next quote
                } else {
                    inQuotes = !inQuotes;
                }
            } else if (c == ',' && !inQuotes) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out;
}

    /*
    A small CSV splitter that:
    Walks character, toogles inQuotes on ", handles "" as an escaped quote,
    splits fields on commas only when not inside quotes, and returns the
    list of field strings (still possible with surrounding quotes).
     */
private String stripQuotes(String s){
if(s == null) return "";
if (s.startsWith("\"") && s.endsWith("\"") && s.length() >=2) {
    return s.substring(1, s.length()-1).replace("\"\"", "\"");
}
return s;
}
/*
removes outer quotes from a field and in-escapes doubled quotes back to
single quote characters.
 */
private static class ImportResult {
    int imported, skipped, errors;
    ImportResult(int i, int s, int e) { imported = i; skipped = s; errors = e; }
}
/*
A simple private static nested class used to return the counts from
addPatronFromFile. static because it doesn't need a reference to the
enclosing LMS instance
 */
    /*
    Small improvements
    Data structure:use a Map<String,Patron> in addition to (or instead of)
     the List so getById is O(1). Keep both in sync, or store only a Map
     and iterate its values for listing. CSV parsing: for real-world CSV
     (embedded newlines, complex escaping), use a library (OpenCSV or
     Apache Commons CSV). The custom splitCsv is simple and often enough for
     this project.Money type: use BigDecimal when you do arithmetic on fines.
     Header detection: detect if the first line is a header or real data.
     For example, check if the first non-empty line contains non-digit
     characters in the first field. Currently the code assumes a header and
     discards the first line unconditionally.Scanner closing: you might close
     scanner before exit or avoid closing System.in (closing Scanner
     sometimes closes System.in and affects later use). For small CLI app,
     it's fine to leave it open until exit.Atomic move fallback:
     Files.move(..., ATOMIC_MOVE) can throw AtomicMoveNotSupportedException.
     You can catch that and retry without ATOMIC_MOVE.Concurrency & locking:
     not needed for single-user CLI, but if multiple instances might run you’d
     need file locks.User feedback: when importing, consider printing
     problematic line numbers or the offending data so a librarian can fix
     the CSV.
     */
}
