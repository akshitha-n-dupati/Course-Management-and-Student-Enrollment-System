import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.CourseRecord;
import phase3_search_sort.CourseOrder;
import phase3_search_sort.InsertionSort;
import phase3_search_sort.MergeSort;
import phase3_search_sort.OperationCounter;

/**
 * Page: sort-courses.html
 * PHASE 3 - POINT 2: insertion sort and merge sort on the real course list
 *
 * URL examples:
 *   /sort?algo=insertion&field=credits
 *   /sort?algo=merge&field=name        (field = code, name or credits)
 */
@WebServlet("/sort")
public class SortServlet extends HttpServlet {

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
        String algo = param(req, "algo").toLowerCase();
        String field = param(req, "field").toLowerCase();

        CourseRecord[] before;
        synchronized (CourseServlet.courses) {
            before = CourseServlet.courses.toArray();
        }
        CourseRecord[] after = new CourseRecord[before.length];
        System.arraycopy(before, 0, after, 0, before.length);

        boolean ok = true;
        String message;
        long comparisons = 0, moves = 0, nanos = 0;

        if (before.length == 0) {
            ok = false;
            message = "There are no courses yet. Add some on the Courses page first.";
        } else if (!CourseOrder.isValidField(field)) {
            ok = false;
            message = "Choose what to sort by: code, name or credits.";
        } else if (algo.equals("insertion") || algo.equals("merge")) {
            OperationCounter c = new OperationCounter(false);
            long t = System.nanoTime();
            if (algo.equals("insertion")) InsertionSort.sort(after, field, c);
            else MergeSort.sort(after, field, c);
            nanos = System.nanoTime() - t;
            comparisons = c.comparisons;
            moves = c.moves;
            message = (algo.equals("insertion") ? "Insertion sort" : "Merge sort") + " sorted "
                    + after.length + " course(s) by " + field + " using " + c.comparisons
                    + " comparison(s) and " + c.moves + " move(s).";
        } else {
            ok = false;
            message = "Choose insertion sort or merge sort.";
        }

        resp.getWriter().write("{\"ok\":" + ok
                + ",\"message\":\"" + CourseRecord.esc(message) + "\""
                + ",\"algo\":\"" + CourseRecord.esc(algo) + "\""
                + ",\"field\":\"" + CourseRecord.esc(field) + "\""
                + ",\"comparisons\":" + comparisons
                + ",\"moves\":" + moves
                + ",\"nanos\":" + nanos
                + ",\"before\":" + CourseOrder.toJson(before)
                + ",\"after\":" + CourseOrder.toJson(ok ? after : before) + "}");
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
