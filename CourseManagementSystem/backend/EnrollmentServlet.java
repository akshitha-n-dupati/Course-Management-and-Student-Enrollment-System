import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.*;

/**
 * Page: enrollments.html
 * PHASE 1 - Queue using linked list, stack using linked list, stack for expressions
 *
 * URL examples:
 *   /enrollment?action=enqueue&student=Asha&code=CS101   (queue: add request)
 *   /enrollment?action=dequeue                           (queue: serve first request, pushes it on the stack)
 *   /enrollment?action=undo                              (stack: pop last confirmed enrollment)
 *   /enrollment?action=expression&expr=(3%2B4)*2         (stack: check brackets and evaluate)
 *   /enrollment?action=view
 */
@WebServlet(value = "/enrollment", loadOnStartup = 1)
public class EnrollmentServlet extends HttpServlet {

    private static final CourseQueue requestQueue = new CourseQueue();   // waiting requests (FIFO)
    private static final CourseStack confirmed = new CourseStack();      // confirmed enrollments (LIFO)

    // Reload the saved queue and stack from MySQL when Tomcat starts (oldest first).
    static {
        for (String e : PersistentStore.loadEntries(PersistentStore.QUEUE)) requestQueue.enqueue(e);
        for (String e : PersistentStore.loadEntries(PersistentStore.STACK)) confirmed.push(e);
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
        String extra = "";   // extra JSON fields, used by the expression action

        synchronized (requestQueue) {
            switch (action) {
                case "enqueue": {
                    String student = param(req, "student");
                    String code = param(req, "code");
                    CourseRecord course = CourseServlet.courses.search(code);
                    if (student.isEmpty() || code.isEmpty()) {
                        ok = false;
                        message = "Enter student name and course code.";
                    } else if (course == null) {
                        ok = false;
                        message = "Course " + code + " does not exist. Add it on the Courses page first.";
                    } else {
                        String entry = student + " -> " + course.getCode() + " (" + course.getName() + ")";
                        requestQueue.enqueue(entry);
                        PersistentStore.addEntry(PersistentStore.QUEUE, entry);
                        message = "Enqueued request for " + student + " at the rear of the queue.";
                    }
                    break;
                }
                case "dequeue": {
                    String served = requestQueue.dequeue();
                    if (served == null) {
                        ok = false;
                        message = "Queue is empty. No request to serve.";
                    } else {
                        confirmed.push(served);
                        PersistentStore.removeEntry(PersistentStore.QUEUE, true);
                        PersistentStore.addEntry(PersistentStore.STACK, served);
                        message = "Dequeued from the front and confirmed: " + served;
                    }
                    break;
                }
                case "undo": {
                    Object undone = confirmed.pop();
                    if (undone == null) {
                        ok = false;
                        message = "Stack is empty. Nothing to undo.";
                    } else {
                        PersistentStore.removeEntry(PersistentStore.STACK, false);
                        message = "Popped from the stack (undone): " + undone;
                    }
                    break;
                }
                case "expression": {
                    String expr = param(req, "expr");
                    boolean balanced = ExpressionEvaluator.isBalanced(expr);
                    try {
                        double result = ExpressionEvaluator.evaluate(expr);
                        String shown = (result == Math.rint(result) && Math.abs(result) < 1e15)
                                ? String.valueOf((long) result) : String.valueOf(result);
                        message = "Brackets balanced. " + expr + " = " + shown;
                        extra = ",\"balanced\":true,\"result\":\"" + CourseRecord.esc(shown) + "\"";
                    } catch (IllegalArgumentException e) {
                        ok = false;
                        message = e.getMessage();
                        extra = ",\"balanced\":" + balanced + ",\"result\":\"\"";
                    }
                    break;
                }
                case "view":
                    message = "Queue has " + requestQueue.size() + " waiting; stack has " + confirmed.size() + " confirmed.";
                    break;
                default:
                    ok = false;
                    message = "Unknown action.";
            }

            resp.getWriter().write("{\"ok\":" + ok
                    + ",\"message\":\"" + CourseRecord.esc(message) + "\""
                    + ",\"queue\":" + requestQueue.traverse()
                    + ",\"stack\":" + confirmed.traverse()
                    + extra + "}");
        }
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
