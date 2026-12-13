package phase3_search_sort;

import phase1_linear.CourseRecord;

/**
 * PHASE 3 - POINT 3: Comparing performance (basic efficiency).
 * Builds n sample courses in a scrambled order, runs every algorithm on the same data
 * and reports comparisons, moves and time. Comparisons are the fair measure; time
 * depends on the computer.
 */
public class PerformanceComparison {

    public static final int MIN_N = 10;
    public static final int MAX_N = 10000;

    /** n scrambled courses with unique codes like C04821 (same scramble every run). */
    static CourseRecord[] sampleData(int n) {
        int[] ids = new int[n];
        for (int i = 0; i < n; i++) ids[i] = i;
        long seed = 12345;
        for (int i = n - 1; i > 0; i--) {                       // Fisher-Yates shuffle
            seed = (seed * 1103515245L + 12345L) & 0x7fffffffL;
            int j = (int) (seed % (i + 1));
            int t = ids[i]; ids[i] = ids[j]; ids[j] = t;
        }
        CourseRecord[] a = new CourseRecord[n];
        for (int i = 0; i < n; i++) {
            a[i] = new CourseRecord(String.format("C%05d", ids[i]), "Sample course " + ids[i], 1 + ids[i] % 6);
        }
        return a;
    }

    private static CourseRecord[] copy(CourseRecord[] a) {
        CourseRecord[] c = new CourseRecord[a.length];
        System.arraycopy(a, 0, c, 0, a.length);
        return c;
    }

    private static String stats(OperationCounter c, long nanos) {
        return "{\"comparisons\":" + c.comparisons + ",\"moves\":" + c.moves + ",\"nanos\":" + nanos + "}";
    }

    /** Returns JSON with the results of all four algorithms for n courses. */
    public static String run(int n) {
        CourseRecord[] data = sampleData(n);

        // --- sorting by code: insertion sort vs merge sort on the same scrambled data ---
        CourseRecord[] a1 = copy(data);
        OperationCounter c1 = new OperationCounter(false);
        long t = System.nanoTime();
        InsertionSort.sort(a1, "code", c1);
        long insertionNanos = System.nanoTime() - t;

        CourseRecord[] a2 = copy(data);
        OperationCounter c2 = new OperationCounter(false);
        t = System.nanoTime();
        MergeSort.sort(a2, "code", c2);
        long mergeNanos = System.nanoTime() - t;

        // --- searching for the LAST course of the scrambled list (worst case for linear search) ---
        String target = data[n - 1].getCode();

        OperationCounter c3 = new OperationCounter(false);
        t = System.nanoTime();
        int i3 = LinearSearch.search(data, target, c3);
        long linearNanos = System.nanoTime() - t;

        OperationCounter c4 = new OperationCounter(false);
        t = System.nanoTime();
        int i4 = BinarySearch.search(a2, target, c4);           // a2 is sorted by code
        long binaryNanos = System.nanoTime() - t;

        return "{\"n\":" + n
                + ",\"target\":\"" + CourseRecord.esc(target) + "\""
                + ",\"insertion\":" + stats(c1, insertionNanos)
                + ",\"merge\":" + stats(c2, mergeNanos)
                + ",\"linear\":" + stats(c3, linearNanos)
                + ",\"binary\":" + stats(c4, binaryNanos)
                + ",\"foundBoth\":" + (i3 >= 0 && i4 >= 0) + "}";
    }
}
