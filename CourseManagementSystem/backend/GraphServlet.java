import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import phase1_linear.CourseRecord;
import phase2_hierarchical.GraphAdjacencyList;
import phase2_hierarchical.GraphBFS;

/**
 * Page: course-graph.html
 * PHASE 2 - Graph representation (adjacency list) + BFS traversal
 *
 * Courses must already exist on the Courses page (CourseServlet's linked list).
 *
 * URL examples:
 *   /graph?action=addCourse&code=CS101
 *   /graph?action=addPrerequisite&from=CS101&to=CS201    (CS101 is a prerequisite of CS201)
 *   /graph?action=bfs&start=CS101
 *   /graph?action=clear
 *   /graph?action=view
 */
@WebServlet(value = "/graph", loadOnStartup = 1)
public class GraphServlet extends HttpServlet {

    private static final GraphAdjacencyList graph = new GraphAdjacencyList();

    // Reload the saved graph from MySQL when Tomcat starts.
    static {
        for (String code : PersistentStore.loadVertices()) graph.addCourse(code);
        for (String[] e : PersistentStore.loadEdges()) graph.addPrerequisite(e[0], e[1]);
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
        String order = "[]";

        synchronized (graph) {
            switch (action) {
                case "addCourse": {
                    String code = param(req, "code");
                    CourseRecord c = lookup(code);
                    if (c == null) {
                        ok = false;
                        message = "Course " + code + " does not exist. Add it on the Courses page first.";
                    } else if (graph.addCourse(c.getCode())) {
                        PersistentStore.saveVertex(c.getCode());
                        message = "Added " + c.getCode() + " as a vertex of the graph.";
                    } else {
                        ok = false;
                        message = c.getCode() + " is already in the graph.";
                    }
                    break;
                }
                case "addPrerequisite": {
                    String from = param(req, "from");
                    String to = param(req, "to");
                    CourseRecord a = lookup(from);
                    CourseRecord b = lookup(to);
                    if (a == null || b == null) {
                        ok = false;
                        message = "Both courses must exist on the Courses page ("
                                + (a == null ? from : to) + " was not found).";
                    } else if (a.getCode().equalsIgnoreCase(b.getCode())) {
                        ok = false;
                        message = "A course cannot be a prerequisite of itself.";
                    } else if (addEdge(a.getCode(), b.getCode())) {
                        message = "Added edge " + a.getCode() + " → " + b.getCode()
                                + " (" + a.getCode() + " is a prerequisite of " + b.getCode() + ").";
                    } else {
                        ok = false;
                        message = "That prerequisite already exists.";
                    }
                    break;
                }
                case "bfs": {
                    String start = param(req, "start");
                    String result = GraphBFS.bfs(graph, start);
                    if (result == null) {
                        ok = false;
                        message = "Course " + start + " is not in the graph.";
                    } else {
                        order = result;
                        message = "BFS (breadth-first) learning path from " + start.toUpperCase() + ".";
                    }
                    break;
                }
                case "clear":
                    graph.clear();
                    PersistentStore.clear(PersistentStore.VERTICES);
                    PersistentStore.clear(PersistentStore.EDGES);
                    message = "Graph cleared.";
                    break;
                case "view":
                    message = "Graph has " + graph.vertexCount() + " course(s) and " + graph.edgeCount() + " prerequisite(s).";
                    break;
                default:
                    ok = false;
                    message = "Unknown action.";
            }

            resp.getWriter().write("{\"ok\":" + ok
                    + ",\"message\":\"" + CourseRecord.esc(message) + "\""
                    + ",\"vertices\":" + graph.vertexCount()
                    + ",\"edges\":" + graph.edgeCount()
                    + ",\"adjacency\":" + graph.adjacencyJson()
                    + ",\"order\":" + order + "}");
        }
    }

    /** Adds the edge and saves it (and any new vertices it created) in MySQL. */
    private static boolean addEdge(String from, String to) {
        boolean fromKnown = graph.contains(from);
        boolean toKnown = graph.contains(to);
        if (!graph.addPrerequisite(from, to)) return false;
        if (!fromKnown) PersistentStore.saveVertex(from);
        if (!toKnown) PersistentStore.saveVertex(to);
        PersistentStore.saveEdge(from, to);
        return true;
    }

    private static CourseRecord lookup(String code) {
        if (code.isEmpty()) return null;
        synchronized (CourseServlet.courses) {
            return CourseServlet.courses.search(code);
        }
    }

    private static String param(HttpServletRequest req, String name) {
        String v = req.getParameter(name);
        return v == null ? "" : v.trim();
    }
}
