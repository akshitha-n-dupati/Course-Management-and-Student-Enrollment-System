import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.CourseRecord;
import phase3_search_sort.BinarySearch;
import phase3_search_sort.CourseOrder;
import phase3_search_sort.LinearSearch;
import phase3_search_sort.MergeSort;
import phase3_search_sort.OperationCounter;

/**
 * Page: search-courses.html
 * PHASE 3 - POINT 1: linear search and binary search on the real course list
 * PHASE 3 - POINT 4: sorting + searching inside the project workflow
 *   (binary search first sorts the courses by code with merge sort, then searches)
 *
 * URL examples:
 *   /search?algo=linear&code=CS101
 *   /search?algo=binary&code=CS101
 */
@WebServlet("/search")
public class SearchServlet extends HttpServlet {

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
        String code = param(req, "code");

        CourseRecord[] courses;
        synchronized (CourseServlet.courses) {
            courses = CourseServlet.courses.toArray();          // a copy: the real list is not changed
        }

        boolean ok = true;
        String message;
        boolean found = false;
        String listed = "[]";
        String checked = "[]";
        String course = "null";
        String sortNote = "";
        long comparisons = 0, nanos = 0;

        if (courses.length == 0) {
            ok = false;
            message = "There are no courses yet. Add some on the Courses page first.";
        } else if (code.isEmpty()) {
            ok = false;
            message = "Enter a course code to search for.";
        } else if (algo.equals("linear")) {
            OperationCounter c = new OperationCounter(true);
            long t = System.nanoTime();
            int idx = LinearSearch.search(courses, code, c);
            nanos = System.nanoTime() - t;
            comparisons = c.comparisons;
            listed = CourseOrder.codesJson(courses);
            checked = c.visitedJson();
            if (idx >= 0) {
                found = true;
                course = courses[idx].toJson();
                message = "Linear search found " + courses[idx].getCode() + " at position " + (idx + 1)
                        + " after " + c.comparisons + " comparison(s) out of " + courses.length + " courses.";
            } else {
                ok = false;
                message = "Course " + code + " not found. Linear search checked all " + c.comparisons + " course(s).";
            }
        } else if (algo.equals("binary")) {
            // WORKFLOW: binary search needs sorted data, so sort by code first with merge sort
            OperationCounter sortCount = new OperationCounter(false);
            MergeSort.sort(courses, "code", sortCount);
            sortNote = "Courses were first sorted by code with merge sort (" + sortCount.comparisons
                    + " comparisons), because binary search needs sorted data. ";

            OperationCounter c = new OperationCounter(true);
            long t = System.nanoTime();
            int idx = BinarySearch.search(courses, code, c);
            nanos = System.nanoTime() - t;
            comparisons = c.comparisons;
            listed = CourseOrder.codesJson(courses);
            checked = c.visitedJson();
            if (idx >= 0) {
                found = true;
                course = courses[idx].toJson();
                message = sortNote + "Binary search found " + courses[idx].getCode() + " after "
                        + c.comparisons + " comparison(s) out of " + courses.length + " courses.";
            } else {
                ok = false;
                message = sortNote + "Course " + code + " not found. Binary search needed only "
                        + c.comparisons + " comparison(s).";
            }
        } else {
            ok = false;
            message = "Choose linear or binary search.";
        }

        resp.getWriter().write("{\"ok\":" + ok
                + ",\"message\":\"" + CourseRecord.esc(message) + "\""
                + ",\"algo\":\"" + CourseRecord.esc(algo) + "\""
                + ",\"found\":" + found
                + ",\"comparisons\":" + comparisons
                + ",\"nanos\":" + nanos
                + ",\"total\":" + courses.length
                + ",\"listed\":" + listed
                + ",\"checked\":" + checked
                + ",\"course\":" + course + "}");
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
