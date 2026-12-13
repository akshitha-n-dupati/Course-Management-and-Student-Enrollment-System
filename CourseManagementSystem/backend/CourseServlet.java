import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.*;

/**
 * Page: courses.html
 * PHASE 1 - Linked list: insert, delete, traverse (and search)
 *
 * URL examples:
 *   /course?action=insert&code=CS101&name=Intro&credits=4
 *   /course?action=delete&code=CS101
 *   /course?action=traverse
 *   /course?action=search&code=CS101
 */
@WebServlet(value = "/course", loadOnStartup = 1)
public class CourseServlet extends HttpServlet {

    /** The one linked list shared by all requests (also read by EnrollmentServlet). */
    static final CourseLinkedList courses = new CourseLinkedList();

    // Reload the saved courses from MySQL when Tomcat starts.
    static {
        for (CourseRecord saved : PersistentStore.loadCourses(PersistentStore.COURSES)) {
            courses.insert(saved);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        handle(req, resp);
    }

    private void handle(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setContentType("application/json;charset=UTF-8");
        String action = param(req, "action");
        String message;
        boolean ok = true;

        synchronized (courses) {
            switch (action) {
                case "insert": {
                    String code = param(req, "code");
                    String name = param(req, "name");
                    int credits = parseInt(param(req, "credits"));
                    if (code.isEmpty() || name.isEmpty() || credits <= 0) {
                        ok = false;
                        message = "Enter course code, name and credits (a positive number).";
                    } else if (courses.insert(new CourseRecord(code, name, credits))) {
                        PersistentStore.saveCourse(PersistentStore.COURSES, new CourseRecord(code, name, credits));
                        message = "Inserted " + code + " at the end of the linked list.";
                    } else {
                        ok = false;
                        message = "Course " + code + " already exists.";
                    }
                    break;
                }
                case "delete": {
                    String code = param(req, "code");
                    if (courses.delete(code)) {
                        PersistentStore.deleteCourse(PersistentStore.COURSES, code);
                        message = "Deleted " + code + " from the linked list.";
                    } else {
                        ok = false;
                        message = "Course " + code + " not found.";
                    }
                    break;
                }
                case "search": {
                    String code = param(req, "code");
                    CourseRecord found = courses.search(code);
                    if (found != null) {
                        message = "Found: " + found;
                    } else {
                        ok = false;
                        message = "Course " + code + " not found.";
                    }
                    break;
                }
                case "traverse":
                    message = "Traversed the linked list: " + courses.size() + " course(s).";
                    break;
                default:
                    ok = false;
                    message = "Unknown action.";
            }

            resp.getWriter().write("{\"ok\":" + ok
                    + ",\"message\":\"" + CourseRecord.esc(message)
                    + "\",\"courses\":" + courses.traverse() + "}");
        }
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return -1; }
    }
}
