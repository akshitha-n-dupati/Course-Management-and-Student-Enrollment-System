package phase1_linear;

/**
 * PHASE 1 - Defining project input data (list of elements/records)
 * One course = one record: code, name, credits.
 */
public class CourseRecord {
    private final String code;
    private final String name;
    private final int credits;

    public CourseRecord(String code, String name, int credits) {
        this.code = code;
        this.name = name;
        this.credits = credits;
    }

    public String getCode()   { return code; }
    public String getName()   { return name; }
    public int getCredits()   { return credits; }

    /** Used by the servlets to send this record to the web page as JSON. */
    public String toJson() {
        return "{\"code\":\"" + esc(code) + "\",\"name\":\"" + esc(name)
                + "\",\"credits\":" + credits + "}";
    }

    /** Makes text safe to place inside a JSON string. */
    public static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", " ").replace("\r", " ");
    }

    @Override
    public String toString() {
        return code + " | " + name + " | " + credits + " credits";
    }
}
