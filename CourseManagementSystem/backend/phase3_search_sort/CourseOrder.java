package phase3_search_sort;

import phase1_linear.CourseRecord;

/**
 * PHASE 3 - helper: how two courses are compared when sorting or searching.
 * field = "code" (A to Z), "name" (A to Z) or "credits" (low to high).
 * Ties are broken by course code so the order is always the same.
 */
public final class CourseOrder {
    private CourseOrder() { }

    public static boolean isValidField(String f) {
        return f.equals("code") || f.equals("name") || f.equals("credits");
    }

    public static int compare(CourseRecord a, CourseRecord b, String field) {
        int r;
        if (field.equals("name")) {
            r = a.getName().compareToIgnoreCase(b.getName());
        } else if (field.equals("credits")) {
            r = Integer.compare(a.getCredits(), b.getCredits());
        } else {
            r = a.getCode().compareToIgnoreCase(b.getCode());
        }
        if (r == 0) r = a.getCode().compareToIgnoreCase(b.getCode());
        return r;
    }

    public static String toJson(CourseRecord[] a) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(a[i].toJson());
        }
        return sb.append("]").toString();
    }

    public static String codesJson(CourseRecord[] a) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < a.length; i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(CourseRecord.esc(a[i].getCode())).append("\"");
        }
        return sb.append("]").toString();
    }
}
