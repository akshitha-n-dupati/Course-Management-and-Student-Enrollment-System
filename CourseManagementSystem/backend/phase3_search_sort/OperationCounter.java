package phase3_search_sort;

/**
 * PHASE 3 - helper used by every search and sort class.
 * Counts the work an algorithm does, so the algorithms can be compared fairly
 * (comparisons and moves do not depend on how fast the computer is).
 */
public class OperationCounter {
    public long comparisons;
    public long moves;

    private final boolean record;                 // remember which codes were looked at?
    private final StringBuilder visited = new StringBuilder("[");
    private int visitedCount;

    public OperationCounter(boolean recordVisited) { this.record = recordVisited; }

    /** Called by the searches each time they look at one course. */
    public void visit(String code) {
        if (!record) return;
        if (visitedCount > 0) visited.append(",");
        visited.append("\"").append(phase1_linear.CourseRecord.esc(code)).append("\"");
        visitedCount++;
    }

    public String visitedJson() { return visited + "]"; }
}
