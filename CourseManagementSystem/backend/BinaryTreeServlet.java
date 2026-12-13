import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.CourseRecord;
import phase2_hierarchical.BinaryTreeStorage;
import phase2_hierarchical.TreeTraversals;

/**
 * Page: binary-tree.html
 * PHASE 2 - Binary tree for structured data storage + tree traversals
 *
 * URL examples:
 *   /binary-tree?action=insert&code=CS101&name=Intro&credits=4
 *   /binary-tree?action=traverse&type=inorder        (or preorder / postorder)
 *   /binary-tree?action=clear
 *   /binary-tree?action=view
 */
@WebServlet(value = "/binary-tree", loadOnStartup = 1)
public class BinaryTreeServlet extends HttpServlet {

    private static final BinaryTreeStorage tree = new BinaryTreeStorage();

    // Reload the saved tree from MySQL when Tomcat starts (same insert order, same shape).
    static {
        for (CourseRecord saved : PersistentStore.loadCourses(PersistentStore.TREE)) tree.insert(saved);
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
        String type = param(req, "type").toLowerCase();

        String message;
        boolean ok = true;
        String order = "[]";

        synchronized (tree) {
            switch (action) {
                case "insert": {
                    CourseRecord c = readCourse(req);
                    if (c == null) {
                        ok = false;
                        message = "Enter course code, name and credits (a positive number).";
                    } else if (tree.insert(c)) {
                        PersistentStore.saveCourse(PersistentStore.TREE, c);
                        message = "Inserted " + c.getCode() + " into the next free spot (level by level, left to right).";
                    } else {
                        ok = false;
                        message = "Course " + c.getCode() + " is already in the binary tree.";
                    }
                    break;
                }
                case "traverse":
                    if (type.equals("inorder")) {
                        order = TreeTraversals.inorder(tree.getRoot());
                        message = "INORDER traversal (Left, Root, Right).";
                    } else if (type.equals("preorder")) {
                        order = TreeTraversals.preorder(tree.getRoot());
                        message = "PREORDER traversal (Root, Left, Right).";
                    } else if (type.equals("postorder")) {
                        order = TreeTraversals.postorder(tree.getRoot());
                        message = "POSTORDER traversal (Left, Right, Root).";
                    } else {
                        ok = false;
                        message = "Unknown traversal.";
                    }
                    break;
                case "clear":
                    tree.clear();
                    PersistentStore.clear(PersistentStore.TREE);
                    message = "Binary tree cleared.";
                    break;
                case "view":
                    message = "Binary tree has " + tree.size() + " course(s).";
                    break;
                default:
                    ok = false;
                    message = "Unknown action.";
            }

            resp.getWriter().write("{\"ok\":" + ok
                    + ",\"message\":\"" + CourseRecord.esc(message) + "\""
                    + ",\"size\":" + tree.size()
                    + ",\"height\":" + tree.height()
                    + ",\"tree\":" + tree.toJson()
                    + ",\"orderType\":\"" + CourseRecord.esc(type) + "\""
                    + ",\"order\":" + order + "}");
        }
    }

    private static CourseRecord readCourse(HttpServletRequest req) {
        String code = param(req, "code");
        String name = param(req, "name");
        int credits;
        try {
            credits = Integer.parseInt(param(req, "credits"));
        } catch (NumberFormatException e) {
            return null;
        }
        if (code.isEmpty() || name.isEmpty() || credits <= 0) return null;
        return new CourseRecord(code, name, credits);
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
