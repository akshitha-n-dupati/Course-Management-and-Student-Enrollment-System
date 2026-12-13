import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.CourseRecord;
import phase4_dynamic_programming.CreditLimitKnapsackDP;
import phase4_dynamic_programming.GreedyByRatio;

/**
 * Page: course-planner.html
 * PHASE 4 - Dynamic programming (0/1 knapsack): pick the best courses for a credit limit.
 * The courses come from the Courses page (CourseServlet's linked list).
 *
 * URL example:
 *   /course-planner?capacity=12&priorities=CS101:8,CS201:6,CS301:9
 *   (courses missing from "priorities" get the default priority 5)
 */
@WebServlet("/course-planner")
public class CoursePlannerServlet extends HttpServlet {

    private static final int MAX_CREDITS = 60;
    private static final int DEFAULT_PRIORITY = 5;
    private static final int TABLE_MAX_COURSES = 10;     // the table is drawn only for small inputs
    private static final int TABLE_MAX_CREDITS = 30;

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

        CourseRecord[] courses;
        synchronized (CourseServlet.courses) {
            courses = CourseServlet.courses.toArray();
        }

        int capacity = parseInt(req.getParameter("capacity"));
        String error = null;
        if (courses.length == 0) {
            error = "There are no courses yet. Add some on the Courses page first.";
        } else if (capacity < 1 || capacity > MAX_CREDITS) {
            error = "Enter a credit limit between 1 and " + MAX_CREDITS + ".";
        }

        int[] priority = new int[courses.length];
        if (error == null) {
            for (int i = 0; i < priority.length; i++) priority[i] = DEFAULT_PRIORITY;
            String list = req.getParameter("priorities") == null ? "" : req.getParameter("priorities");
            for (String part : list.split(",")) {
                int colon = part.lastIndexOf(':');
                if (colon <= 0) continue;
                String code = part.substring(0, colon).trim();
                int p = parseInt(part.substring(colon + 1));
                if (p < 1 || p > 10) {
                    error = "Each priority must be a number from 1 to 10.";
                    break;
                }
                for (int i = 0; i < courses.length; i++) {
                    if (courses[i].getCode().equalsIgnoreCase(code)) priority[i] = p;
                }
            }
        }

        if (error != null) {
            resp.getWriter().write("{\"ok\":false,\"message\":\"" + CourseRecord.esc(error) + "\"}");
            return;
        }

        CreditLimitKnapsackDP dp = new CreditLimitKnapsackDP(courses, priority, capacity);
        long t = System.nanoTime();
        dp.solve();
        long nanos = System.nanoTime() - t;
        GreedyByRatio greedy = new GreedyByRatio(courses, priority, capacity);

        String message;
        if (dp.getTotalCredits() == 0) {
            message = "No course fits within " + capacity + " credit(s).";
        } else {
            message = "Best plan for " + capacity + " credits: " + dp.getTotalCredits() + " credits with a total priority of "
                    + dp.getTotalPriority() + ".";
        }

        StringBuilder list = new StringBuilder("[");
        for (int i = 0; i < courses.length; i++) {
            if (i > 0) list.append(",");
            list.append("{\"code\":\"").append(CourseRecord.esc(courses[i].getCode()))
                .append("\",\"name\":\"").append(CourseRecord.esc(courses[i].getName()))
                .append("\",\"credits\":").append(courses[i].getCredits())
                .append(",\"priority\":").append(priority[i]).append("}");
        }
        list.append("]");

        boolean showTable = courses.length <= TABLE_MAX_COURSES && capacity <= TABLE_MAX_CREDITS;

        resp.getWriter().write("{\"ok\":true"
                + ",\"message\":\"" + CourseRecord.esc(message) + "\""
                + ",\"capacity\":" + capacity
                + ",\"courses\":" + list
                + ",\"chosen\":" + dp.chosenJson()
                + ",\"totalCredits\":" + dp.getTotalCredits()
                + ",\"totalPriority\":" + dp.getTotalPriority()
                + ",\"cells\":" + dp.cellsComputed()
                + ",\"nanos\":" + nanos
                + ",\"greedy\":{\"chosen\":" + greedy.chosenJson()
                    + ",\"totalCredits\":" + greedy.getTotalCredits()
                    + ",\"totalPriority\":" + greedy.getTotalPriority() + "}"
                + ",\"table\":" + (showTable ? dp.tableJson() : "null")
                + ",\"path\":" + (showTable ? dp.pathJson() : "[]") + "}");
    }

    private static int parseInt(String s) {
        try { return Integer.parseInt(s == null ? "" : s.trim()); } catch (NumberFormatException e) { return -1; }
    }
}
