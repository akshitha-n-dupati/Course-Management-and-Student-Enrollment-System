package phase3_search_sort;

import phase1_linear.CourseRecord;

/**
 * PHASE 3 - POINT 2: Merge sort.
 * Splits the list into halves, sorts each half, then merges the two sorted halves.
 * Needs about n*log2(n) comparisons, so it stays fast on big lists.
 */
public class MergeSort {

    /** Sorts the array in place by the given field (code, name or credits). */
    public static void sort(CourseRecord[] a, String field, OperationCounter counter) {
        if (a.length < 2) return;
        CourseRecord[] temp = new CourseRecord[a.length];
        split(a, temp, 0, a.length - 1, field, counter);
    }

    private static void split(CourseRecord[] a, CourseRecord[] temp, int low, int high,
                              String field, OperationCounter counter) {
        if (low >= high) return;
        int mid = (low + high) >>> 1;
        split(a, temp, low, mid, field, counter);
        split(a, temp, mid + 1, high, field, counter);
        merge(a, temp, low, mid, high, field, counter);
    }

    private static void merge(CourseRecord[] a, CourseRecord[] temp, int low, int mid, int high,
                              String field, OperationCounter counter) {
        int i = low, j = mid + 1, k = low;
        while (i <= mid && j <= high) {
            counter.comparisons++;
            if (CourseOrder.compare(a[i], a[j], field) <= 0) temp[k++] = a[i++];
            else temp[k++] = a[j++];
            counter.moves++;
        }
        while (i <= mid)  { temp[k++] = a[i++]; counter.moves++; }
        while (j <= high) { temp[k++] = a[j++]; counter.moves++; }
        for (int x = low; x <= high; x++) a[x] = temp[x];
    }
}
