package phase3_search_sort;

import phase1_linear.CourseRecord;

/**
 * PHASE 3 - POINT 2: Insertion sort.
 * Takes the next course and slides it left past every larger course until it fits,
 * like sorting playing cards in your hand.
 * Simple, but needs about n*n/4 comparisons on average (slow for big lists).
 */
public class InsertionSort {

    /** Sorts the array in place by the given field (code, name or credits). */
    public static void sort(CourseRecord[] a, String field, OperationCounter counter) {
        for (int i = 1; i < a.length; i++) {
            CourseRecord key = a[i];
            int j = i - 1;
            while (j >= 0) {
                counter.comparisons++;
                if (CourseOrder.compare(a[j], key, field) > 0) {
                    a[j + 1] = a[j];            // shift the larger course to the right
                    counter.moves++;
                    j--;
                } else {
                    break;
                }
            }
            if (j + 1 != i) {
                a[j + 1] = key;
                counter.moves++;
            }
        }
    }
}
