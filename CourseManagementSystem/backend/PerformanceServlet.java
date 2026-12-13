import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.CourseRecord;
import phase3_search_sort.PerformanceComparison;

/**
 * Page: performance-comparison.html
 * PHASE 3 - POINT 3: compare linear vs binary search and insertion vs merge sort
 *
 * URL example:
 *   /performance?n=1000      (n = number of sample courses, 10 to 10000)
 */
@WebServlet("/performance")
public class PerformanceServlet extends HttpServlet {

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
        int n = -1;
        try {
            n = Integer.parseInt(req.getParameter("n") == null ? "" : req.getParameter("n").trim());
        } catch (NumberFormatException e) {
            // handled below
        }
        if (n < PerformanceComparison.MIN_N || n > PerformanceComparison.MAX_N) {
            resp.getWriter().write("{\"ok\":false,\"message\":\"" + CourseRecord.esc(
                    "Enter a number of courses between " + PerformanceComparison.MIN_N + " and "
                    + PerformanceComparison.MAX_N + ".") + "\"}");
            return;
        }
        resp.getWriter().write("{\"ok\":true,\"message\":\"Compared the algorithms on " + n
                + " sample courses.\",\"result\":" + PerformanceComparison.run(n) + "}");
    }
}
