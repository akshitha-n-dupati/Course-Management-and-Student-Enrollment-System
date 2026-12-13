package phase2_hierarchical;

import phase1_linear.CourseRecord;

/**
 * PHASE 2, POINT 4: Introducing basic graph representation (adjacency list)
 *
 * Courses are vertices. A directed edge A -> B means "A is a prerequisite of B".
 * Every vertex keeps a linked list of the vertices it points to (its adjacency list).
 * (The BFS traversal is in GraphBFS.java.)
 */
public class GraphAdjacencyList {

    static class Edge {
        Vertex to;
        Edge next;
        Edge(Vertex to) { this.to = to; }
    }

    static class Vertex {
        String code;
        Edge edges;          // adjacency list: head of the linked list of outgoing edges
        Vertex next;         // next vertex in the list of all vertices
        boolean visited;     // used by GraphBFS
        Vertex(String code) { this.code = code; }
    }

    private Vertex head;
    private int vertexCount;
    private int edgeCount;

    Vertex firstVertex() { return head; }

    Vertex find(String code) {
        Vertex cur = head;
        while (cur != null) {
            if (cur.code.equalsIgnoreCase(code)) return cur;
            cur = cur.next;
        }
        return null;
    }

    /** Adds a vertex. Returns false if the course is already in the graph. */
    public boolean addCourse(String code) {
        if (find(code) != null) return false;
        Vertex v = new Vertex(code);
        if (head == null) {
            head = v;
        } else {
            Vertex cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = v;
        }
        vertexCount++;
        return true;
    }

    /**
     * Adds the directed edge prerequisite -> course (adding the vertices if needed).
     * Returns false if the edge already exists or both codes are the same.
     */
    public boolean addPrerequisite(String prerequisite, String course) {
        if (prerequisite.equalsIgnoreCase(course)) return false;
        addCourse(prerequisite);
        addCourse(course);
        Vertex from = find(prerequisite);
        Vertex to = find(course);

        Edge e = from.edges;
        Edge last = null;
        while (e != null) {
            if (e.to == to) return false;
            last = e;
            e = e.next;
        }
        Edge edge = new Edge(to);
        if (last == null) from.edges = edge; else last.next = edge;
        edgeCount++;
        return true;
    }

    /** Every vertex with its adjacency list, as JSON: [{"code":"CS101","next":["CS201"]}, ...] */
    public String adjacencyJson() {
        StringBuilder sb = new StringBuilder("[");
        Vertex v = head;
        while (v != null) {
            sb.append("{\"code\":\"").append(CourseRecord.esc(v.code)).append("\",\"next\":[");
            Edge e = v.edges;
            while (e != null) {
                sb.append("\"").append(CourseRecord.esc(e.to.code)).append("\"");
                if (e.next != null) sb.append(",");
                e = e.next;
            }
            sb.append("]}");
            if (v.next != null) sb.append(",");
            v = v.next;
        }
        return sb.append("]").toString();
    }

    public boolean contains(String code) { return find(code) != null; }
    public int vertexCount()             { return vertexCount; }
    public int edgeCount()               { return edgeCount; }

    public void clear() {
        head = null;
        vertexCount = 0;
        edgeCount = 0;
    }
}
