package phase3_search_sort;

import phase1_linear.CourseRecord;

/**
 * PHASE 3 - POINT 1: Linear search.
 * Checks the courses one by one from the start until the code matches.
 * Works on any list (sorted or not). Worst case: looks at every course.
 */
public class LinearSearch {

    /** Returns the index of the course, or -1 if it is not in the array. */
    public static int search(CourseRecord[] a, String code, OperationCounter counter) {
        for (int i = 0; i < a.length; i++) {
            counter.visit(a[i].getCode());
            counter.comparisons++;
            if (a[i].getCode().equalsIgnoreCase(code)) return i;
        }
        return -1;
    }
}
