import phase1_linear.*;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import jakarta.servlet.annotation.*;
import java.io.IOException;

@WebServlet("/CourseDSAServlet")
public class CourseDSAServlet extends HttpServlet {
    private static CourseLinkedList courseList = new CourseLinkedList();
    private static CourseQueue enrollQueue = new CourseQueue();
    private static CourseStack actionStack = new CourseStack();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String op = request.getParameter("op");
        response.setContentType("application/json");

        if ("traverse".equals(op)) {
            response.getWriter().write(courseList.traverse());
        } else if ("q_traverse".equals(op)) {
            response.getWriter().write(enrollQueue.traverse());
        } else if ("s_traverse".equals(op)) {
            response.getWriter().write(actionStack.traverse());
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String op = request.getParameter("op");

        if ("insert".equals(op)) {
            String code = request.getParameter("code");
            String name = request.getParameter("name");
            int credits = Integer.parseInt(request.getParameter("credits"));
            courseList.insert(new CourseRecord(code, name, credits));
            response.sendRedirect("courses.html");
        } else if ("delete".equals(op)) {
            courseList.delete(request.getParameter("code"));
            response.sendRedirect("courses.html");
        } else if ("enqueue".equals(op)) {
            enrollQueue.enqueue(request.getParameter("student"));
            response.sendRedirect("enrollments.html");
        } else if ("dequeue".equals(op)) {
            enrollQueue.dequeue();
            response.sendRedirect("enrollments.html");
        } else if ("push".equals(op)) {
            actionStack.push(request.getParameter("action"));
            response.sendRedirect("enrollments.html");
        } else if ("pop".equals(op)) {
            actionStack.pop();
            response.sendRedirect("enrollments.html");
        }
    }
}