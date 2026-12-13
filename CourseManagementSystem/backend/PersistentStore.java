import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import phase1_linear.CourseRecord;

/**
 * Saves the project's records in MySQL so they survive a Tomcat restart.
 *
 * The data structures (linked list, queue, stack, trees, graph) still do all the work in memory.
 * This class only keeps a copy in the database:
 *   - after every successful change, the servlet calls a save/delete method here
 *   - when Tomcat starts, each servlet calls a load method and rebuilds its structure
 *
 * Tables are created automatically in the same database that DBConnection uses.
 * If MySQL is not running, the project still works (in memory only) and a message is printed.
 */
public class PersistentStore {

    // table names
    public static final String COURSES  = "dsa_courses";
    public static final String TREE     = "dsa_binary_tree";
    public static final String BST      = "dsa_bst";
    public static final String QUEUE    = "dsa_enroll_queue";
    public static final String STACK    = "dsa_enroll_stack";
    public static final String VERTICES = "dsa_graph_courses";
    public static final String EDGES    = "dsa_graph_prereqs";

    private static boolean tablesReady = false;

    // ---------- tables ----------

    private static synchronized void ensureTables() throws Exception {
        if (tablesReady) return;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            for (String t : new String[] { COURSES, TREE, BST }) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS " + t
                        + " (id INT AUTO_INCREMENT PRIMARY KEY,"
                        + " code VARCHAR(50) NOT NULL,"
                        + " name VARCHAR(200) NOT NULL,"
                        + " credits INT NOT NULL)");
            }
            for (String t : new String[] { QUEUE, STACK }) {
                st.executeUpdate("CREATE TABLE IF NOT EXISTS " + t
                        + " (id INT AUTO_INCREMENT PRIMARY KEY,"
                        + " entry VARCHAR(500) NOT NULL)");
            }
            st.executeUpdate("CREATE TABLE IF NOT EXISTS " + VERTICES
                    + " (id INT AUTO_INCREMENT PRIMARY KEY, code VARCHAR(50) NOT NULL)");
            st.executeUpdate("CREATE TABLE IF NOT EXISTS " + EDGES
                    + " (id INT AUTO_INCREMENT PRIMARY KEY,"
                    + " prerequisite VARCHAR(50) NOT NULL, course VARCHAR(50) NOT NULL)");
        }
        tablesReady = true;
    }

    private static void warn(String what, Exception e) {
        System.err.println("[PersistentStore] " + what + " failed (is MySQL running?): " + e);
    }

    // ---------- course records (courses list, binary tree, BST) ----------

    public static void saveCourse(String table, CourseRecord c) {
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO " + table + " (code, name, credits) VALUES (?, ?, ?)")) {
                ps.setString(1, c.getCode());
                ps.setString(2, c.getName());
                ps.setInt(3, c.getCredits());
                ps.executeUpdate();
            }
        } catch (Exception e) { warn("save course", e); }
    }

    public static void deleteCourse(String table, String code) {
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "DELETE FROM " + table + " WHERE code = ?")) {
                ps.setString(1, code);
                ps.executeUpdate();
            }
        } catch (Exception e) { warn("delete course", e); }
    }

    /** Saved courses, oldest first (so the structure is rebuilt in the same order). */
    public static List<CourseRecord> loadCourses(String table) {
        List<CourseRecord> out = new ArrayList<>();
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "SELECT code, name, credits FROM " + table + " ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new CourseRecord(rs.getString(1), rs.getString(2), rs.getInt(3)));
                }
            }
        } catch (Exception e) { warn("load courses", e); }
        return out;
    }

    // ---------- text entries (enrollment queue and stack) ----------

    public static void addEntry(String table, String entry) {
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO " + table + " (entry) VALUES (?)")) {
                ps.setString(1, entry);
                ps.executeUpdate();
            }
        } catch (Exception e) { warn("save entry", e); }
    }

    /** Queue dequeue: remove the oldest entry (front). Stack pop: remove the newest (top). */
    public static void removeEntry(String table, boolean oldest) {
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection()) {
                int id = -1;
                try (PreparedStatement ps = con.prepareStatement(
                             "SELECT " + (oldest ? "MIN" : "MAX") + "(id) FROM " + table);
                     ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) id = rs.getInt(1);
                }
                if (id > 0) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "DELETE FROM " + table + " WHERE id = ?")) {
                        ps.setInt(1, id);
                        ps.executeUpdate();
                    }
                }
            }
        } catch (Exception e) { warn("remove entry", e); }
    }

    public static List<String> loadEntries(String table) {
        List<String> out = new ArrayList<>();
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "SELECT entry FROM " + table + " ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(rs.getString(1));
            }
        } catch (Exception e) { warn("load entries", e); }
        return out;
    }

    // ---------- graph ----------

    public static void saveVertex(String code) {
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO " + VERTICES + " (code) VALUES (?)")) {
                ps.setString(1, code);
                ps.executeUpdate();
            }
        } catch (Exception e) { warn("save graph course", e); }
    }

    public static void saveEdge(String prerequisite, String course) {
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "INSERT INTO " + EDGES + " (prerequisite, course) VALUES (?, ?)")) {
                ps.setString(1, prerequisite);
                ps.setString(2, course);
                ps.executeUpdate();
            }
        } catch (Exception e) { warn("save prerequisite", e); }
    }

    public static List<String> loadVertices() {
        return loadEntriesFrom("SELECT code FROM " + VERTICES + " ORDER BY id");
    }

    /** Each element is {prerequisite, course}. */
    public static List<String[]> loadEdges() {
        List<String[]> out = new ArrayList<>();
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(
                         "SELECT prerequisite, course FROM " + EDGES + " ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(new String[] { rs.getString(1), rs.getString(2) });
            }
        } catch (Exception e) { warn("load prerequisites", e); }
        return out;
    }

    private static List<String> loadEntriesFrom(String sql) {
        List<String> out = new ArrayList<>();
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(rs.getString(1));
            }
        } catch (Exception e) { warn("load graph", e); }
        return out;
    }

    // ---------- clear a table (Clear buttons) ----------

    public static void clear(String table) {
        try {
            ensureTables();
            try (Connection con = DBConnection.getConnection();
                 Statement st = con.createStatement()) {
                st.executeUpdate("DELETE FROM " + table);
            }
        } catch (Exception e) { warn("clear " + table, e); }
    }
}
