package phase3_search_sort;

import phase1_linear.CourseRecord;

/**
 * PHASE 3 - POINT 1: Binary search.
 * The array MUST already be sorted by course code.
 * Looks at the middle course, then throws away the half that cannot contain the code,
 * and repeats. Worst case: about log2(n) checks.
 */
public class BinarySearch {

    /** Returns the index of the course, or -1 if it is not in the array. */
    public static int search(CourseRecord[] a, String code, OperationCounter counter) {
        int low = 0, high = a.length - 1;
        while (low <= high) {
            int mid = (low + high) >>> 1;
            counter.visit(a[mid].getCode());
            counter.comparisons++;
            int r = code.compareToIgnoreCase(a[mid].getCode());
            if (r == 0) return mid;
            if (r < 0) high = mid - 1;      // code is smaller: keep the left half
            else low = mid + 1;             // code is larger: keep the right half
        }
        return -1;
    }
}
