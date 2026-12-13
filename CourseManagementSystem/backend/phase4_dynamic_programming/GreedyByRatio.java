package phase4_dynamic_programming;

import phase1_linear.CourseRecord;

/**
 * PHASE 4 - Greedy comparison for the same credit-limit problem.
 *
 * Greedy rule: look at the courses with the best priority per credit first and take
 * each one if it still fits. It is fast and simple, but it never goes back, so it can
 * miss the best answer. The page shows it next to the dynamic programming answer.
 */
public class GreedyByRatio {

    private final boolean[] taken;
    private int totalCredits, totalPriority;
    private final CourseRecord[] courses;

    public GreedyByRatio(CourseRecord[] courses, int[] priority, int capacity) {
        this.courses = courses;
        int n = courses.length;
        taken = new boolean[n];

        // order[] = course positions sorted by priority per credit, highest first
        int[] order = new int[n];
        for (int i = 0; i < n; i++) order[i] = i;
        for (int i = 1; i < n; i++) {                          // insertion sort on the ratio
            int key = order[i];
            int j = i - 1;
            while (j >= 0 && better(key, order[j], courses, priority)) {
                order[j + 1] = order[j];
                j--;
            }
            order[j + 1] = key;
        }

        int left = capacity;
        for (int k = 0; k < n; k++) {
            int i = order[k];
            int w = courses[i].getCredits();
            if (w <= left) {                                   // take it if it fits, never undo
                taken[i] = true;
                left -= w;
                totalCredits += w;
                totalPriority += priority[i];
            }
        }
    }

    /** true if course a has a higher priority-per-credit than course b (ties: smaller code first). */
    private static boolean better(int a, int b, CourseRecord[] c, int[] p) {
        long left = (long) p[a] * c[b].getCredits();           // compares p[a]/credits[a] with p[b]/credits[b]
        long right = (long) p[b] * c[a].getCredits();          // without using decimals
        if (left != right) return left > right;
        return c[a].getCode().compareToIgnoreCase(c[b].getCode()) < 0;
    }

    public int getTotalCredits()  { return totalCredits; }
    public int getTotalPriority() { return totalPriority; }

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
}
