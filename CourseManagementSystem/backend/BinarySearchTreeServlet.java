import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.CourseRecord;
import phase2_hierarchical.BinarySearchTree;
import phase2_hierarchical.TreeTraversals;

/**
 * Page: binary-search-tree.html
 * PHASE 2 - Binary search tree for efficient data access
 *
 * URL examples:
 *   /binary-search-tree?action=insert&code=CS101&name=Intro&credits=4
 *   /binary-search-tree?action=search&code=CS101
 *   /binary-search-tree?action=traverse&type=inorder   (or preorder / postorder)
 *   /binary-search-tree?action=clear
 *   /binary-search-tree?action=view
 */
@WebServlet(value = "/binary-search-tree", loadOnStartup = 1)
public class BinarySearchTreeServlet extends HttpServlet {

    private static final BinarySearchTree bst = new BinarySearchTree();

    // Reload the saved BST from MySQL when Tomcat starts (same insert order, same shape).
    static {
        for (CourseRecord saved : PersistentStore.loadCourses(PersistentStore.BST)) bst.insert(saved);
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
        String path = "[]";

        synchronized (bst) {
            switch (action) {
                case "insert": {
                    CourseRecord c = readCourse(req);
                    if (c == null) {
                        ok = false;
                        message = "Enter course code, name and credits (a positive number).";
                    } else if (bst.insert(c)) {
                        PersistentStore.saveCourse(PersistentStore.BST, c);
                        message = "Inserted " + c.getCode() + " (smaller codes go left, larger codes go right).";
                    } else {
                        ok = false;
                        message = "Course " + c.getCode() + " is already in the BST.";
                    }
                    break;
                }
                case "search": {
                    String code = param(req, "code");
                    CourseRecord found = bst.search(code);
                    path = bst.pathJson();
                    if (found != null) {
                        message = "Found " + found + " after checking " + bst.pathLength()
                                + " node(s) out of " + bst.size() + ".";
                    } else {
                        ok = false;
                        message = "Course " + code + " not found (checked " + bst.pathLength()
                                + " node(s) out of " + bst.size() + ").";
                    }
                    break;
                }
                case "traverse":
                    if (type.equals("inorder")) {
                        order = TreeTraversals.inorder(bst.getRoot());
                        message = "INORDER traversal (Left, Root, Right): the courses come out sorted by code.";
                    } else if (type.equals("preorder")) {
                        order = TreeTraversals.preorder(bst.getRoot());
                        message = "PREORDER traversal (Root, Left, Right).";
                    } else if (type.equals("postorder")) {
                        order = TreeTraversals.postorder(bst.getRoot());
                        message = "POSTORDER traversal (Left, Right, Root).";
                    } else {
                        ok = false;
                        message = "Unknown traversal.";
                    }
                    break;
                case "clear":
                    bst.clear();
                    PersistentStore.clear(PersistentStore.BST);
                    message = "Binary search tree cleared.";
                    break;
                case "view":
                    message = "Binary search tree has " + bst.size() + " course(s).";
                    break;
                default:
                    ok = false;
                    message = "Unknown action.";
            }

            resp.getWriter().write("{\"ok\":" + ok
                    + ",\"message\":\"" + CourseRecord.esc(message) + "\""
                    + ",\"size\":" + bst.size()
                    + ",\"height\":" + bst.height()
                    + ",\"tree\":" + bst.toJson()
                    + ",\"orderType\":\"" + CourseRecord.esc(type) + "\""
                    + ",\"order\":" + order
                    + ",\"path\":" + path + "}");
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
