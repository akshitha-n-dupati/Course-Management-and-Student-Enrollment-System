package phase2_hierarchical;

import phase1_linear.CourseQueue;
import phase1_linear.CourseRecord;

/**
 * PHASE 2, POINT 5: Performing simple traversal (BFS, breadth-first search)
 *
 * Starts at one course, visits it, then every course one step away, then two
 * steps away, and so on. It reuses the CourseQueue built in Phase 1.
 */
public class GraphBFS {

    /** Returns the visiting order as a JSON array of course codes, or null if start is not in the graph. */
    public static String bfs(GraphAdjacencyList graph, String start) {
        GraphAdjacencyList.Vertex s = graph.find(start);
        if (s == null) return null;

        GraphAdjacencyList.Vertex v = graph.firstVertex();
        while (v != null) {
            v.visited = false;
            v = v.next;
        }

        CourseQueue queue = new CourseQueue();
        StringBuilder order = new StringBuilder("[");

        s.visited = true;
        queue.enqueue(s.code);

        while (!queue.isEmpty()) {
            GraphAdjacencyList.Vertex cur = graph.find(queue.dequeue());
            if (order.length() > 1) order.append(",");
            order.append("\"").append(CourseRecord.esc(cur.code)).append("\"");

            GraphAdjacencyList.Edge e = cur.edges;
            while (e != null) {
                if (!e.to.visited) {
                    e.to.visited = true;
                    queue.enqueue(e.to.code);
                }
                e = e.next;
            }
        }
        return order.append("]").toString();
    }
}
