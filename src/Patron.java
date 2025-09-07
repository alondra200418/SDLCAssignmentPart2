/*
In the comments I will explain what each line/block does, why it will be
there, call out improvements for later improvements.
 */
public class Patron {
    /*
    Declare a public class named Patron. This will be a blueprint for a
    patron record.
     */
    private String patronId; // exactly 7 digits
    private String name;
    private String address;
    private double overdueFine; // 0-250
    /*
    Four private fields: patronId, name, address, and overdueFine.
    Double is used for money (can work for simple use, if necessary for
     precise money math BigDecimal.
     */
    public Patron(String patronId, String name, String address, double overdueFine) {
        this.patronId = patronId;
        this.name = name;
        this.address = address;
        this.overdueFine = overdueFine;
    }
    /*
    Constructor: runs when you create new Patron(...). It will assigns
    parameters to the object fields.
     */
    public String getPatronId() { return patronId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public double getOverdueFine() { return overdueFine; }

    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setOverdueFine(double overdueFine) { this.overdueFine =overdueFine; }
    /*
    Setters: allow updating some fields. Notice there's no setPatronId -- good because,
    IDs should be immutable after creation
     */
    public static boolean isValidId(String id){
        return id != null && id.matches("\\d{7}");
    }
    /*
    Static helper to validate the ID Format: will check non-null and
     matches exactly 7 digits. \\d{7} = seven decimal digits. Static, so you
      can call Patron.isValidId(...) without an instances. Making it a
      method static allows using it as a functionality without needing
      to create aan instance of the Patron class. This is ideal for utility
      methods that perform a general-purpose action and don't depend on the
      specific state of a Patron object.
     */
    public boolean isValid(){
        return isValidId(patronId)
                && name != null && !name.trim().isEmpty()
                && address != null && !address.trim().isEmpty()
                && overdueFine >= 0.0 && overdueFine <= 250.0;
        /*
        Instance validation: It checks the whole patron objects rules
        (id format, non-empty name/address, fine range).
         */
    }
    public String toCSV() {
        // Minimal CSV escaping: Replace any double with two double quotes
        // and wrap fields with quotes
        return quote(patronId) + "," + quote(name) + "," + quote(address) + "," + String.format("%.2f", overdueFine);

    }
    /*
    Convert a Patron into a CSV row.
    quote(...) wraps fields in "and escapes" characters inside fields.
    String.format("%.2f", overdueFine) produces two decimal places for
    the money.
     */
    private static String quote(String s){
        if (s == null) s = "";
        s = s.replace("\"", "\"\"");
        return "\"" + s + "\"";
    }
    /*
    Helper used by toCSV() to handle CSV quoting rules: " with "" and wrap
    in quotes. Simple, but great for typical CSV.
    This quote method ensures that a given string is properly formated for
    contexts where it needs to be enclosed in double quotes and any internal
    double quotes must be escaped.
    This is likely used for formats like CSV (Comma Seperated Values) where
    double quotes are used to encapsulate values and internal double quotes
    will need to escape.
    They need to escape because the double quote character has a special
    meaning in the CSV file format; it acts as a text delimiter. Without
    proper escaping, a double quote within the data would be mistaken for the
    end of a field corrupting the structure of the file.
     */
    @Override
    public String toString() {
        return String.format("%s | %s | %.2f", patronId, name, overdueFine);
        /*
        toString() override: a human-friendly single-line representation for
        printing to console (System.out.println(p) will use this).
        Overriding the toString provides a customized, human-friendly
        single-line string representation of an object for printing and
        debugging. This is crucial because if you do not override it, the
        default toString() inherited from the object class is used, which
        produces a non-descriptive string containing the class name and
        the object memory address.
         */
        /*
        Small improvements that might incorporate later
        For money arithmetic prefer BigDecimal instead of double to avoid
        floating-point rounding issues.
        Consider adding .trim() to constructor assignment to normalize
        whitespace:
        this.name = name == null ? null : name.trim();
        Add more structure validation feedback (exceptions or error messages)
        instead of a boolean isValid() if I want to tell the user what failed.
         */
    }





}
