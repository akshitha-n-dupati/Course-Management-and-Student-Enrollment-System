package phase4_dynamic_programming;

import phase1_linear.CourseRecord;

/**
 * PHASE 4 - Dynamic programming: 0/1 knapsack ("credit-limit course picker").
 *
 * Problem: a student may take at most W credits. Every course costs its credits
 * and has a priority score. Choose the set of courses with the highest total
 * priority whose credits add up to at most W. Each course is taken once or not at all.
 *
 * Idea: best[i][c] = highest total priority using only the first i courses with a
 * limit of c credits. Each cell is built from smaller cells that are already solved:
 *     best[i][c] = best[i-1][c]                                  (skip course i)
 *     or           best[i-1][c - credits_i] + priority_i          (take course i, if it fits)
 * and the larger of the two is kept. The answer is best[n][W]. Then we walk back
 * through the table to find which courses were taken.
 */
public class CreditLimitKnapsackDP {

    private final CourseRecord[] courses;
    private final int[] priority;
    private final int capacity;

    private int[][] best;              // best[i][c]
    private boolean[] taken;           // taken[i] = course i is in the best selection
    private int[] pathRow, pathCol;    // cells visited while walking back through the table
    private int pathLength;
    private int totalCredits, totalPriority;

    public CreditLimitKnapsackDP(CourseRecord[] courses, int[] priority, int capacity) {
        this.courses = courses;
        this.priority = priority;
        this.capacity = capacity;
    }

    /** Fills the table, then finds the chosen courses. */
    public void solve() {
        int n = courses.length;
        best = new int[n + 1][capacity + 1];                 // row 0 and column 0 stay 0

        for (int i = 1; i <= n; i++) {
            int w = courses[i - 1].getCredits();
            int v = priority[i - 1];
            for (int c = 0; c <= capacity; c++) {
                best[i][c] = best[i - 1][c];                  // skip this course
                if (w <= c) {
                    int takeIt = best[i - 1][c - w] + v;      // take this course
                    if (takeIt > best[i][c]) best[i][c] = takeIt;
                }
            }
        }

        // walk back from the answer cell to see which courses were taken
        taken = new boolean[n];
        pathRow = new int[n + 1];
        pathCol = new int[n + 1];
        pathLength = 0;
        int c = capacity;
        for (int i = n; i >= 1; i--) {
            pathRow[pathLength] = i;
            pathCol[pathLength] = c;
            pathLength++;
            if (best[i][c] != best[i - 1][c]) {               // value changed, so course i was taken
                taken[i - 1] = true;
                c -= courses[i - 1].getCredits();
            }
        }
        totalCredits = 0;
        totalPriority = 0;
        for (int i = 0; i < n; i++) {
            if (taken[i]) {
                totalCredits += courses[i].getCredits();
                totalPriority += priority[i];
            }
        }
    }

    public int getTotalCredits()  { return totalCredits; }
    public int getTotalPriority() { return totalPriority; }
    public boolean isTaken(int i) { return taken[i]; }
    public int cellsComputed()    { return courses.length * (capacity + 1); }

    /** The chosen course codes as a JSON array, in list order. */
    public String chosenJson() {
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (int i = 0; i < courses.length; i++) {
            if (!taken[i]) continue;
            if (!first) sb.append(",");
            sb.append("\"").append(CourseRecord.esc(courses[i].getCode())).append("\"");
            first = false;
        }
        return sb.append("]").toString();
    }

    /** The whole table as JSON rows (row i = after considering the first i courses). */
    public String tableJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < best.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("[");
            for (int c = 0; c < best[i].length; c++) {
                if (c > 0) sb.append(",");
                sb.append(best[i][c]);
            }
            sb.append("]");
        }
        return sb.append("]").toString();
    }

    /** The cells visited while walking back, as [row,col] pairs. */
    public String pathJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int k = 0; k < pathLength; k++) {
            if (k > 0) sb.append(",");
            sb.append("[").append(pathRow[k]).append(",").append(pathCol[k]).append("]");
        }
        return sb.append("]").toString();
    }
}
