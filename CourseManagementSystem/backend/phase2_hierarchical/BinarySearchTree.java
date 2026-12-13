package phase2_hierarchical;

import phase1_linear.CourseRecord;

/**
 * PHASE 2, POINT 3: Implementing binary search tree for efficient data access
 *
 * Ordered by course code: smaller codes go to the left, larger codes to the right.
 * Searching skips half of the remaining tree at every step, and an INORDER
 * traversal (TreeTraversals.inorder) prints the courses already sorted by code.
 */
public class BinarySearchTree {

    private TreeNode root;
    private int size;
    private String lastPath = "[]";
    private int lastPathLength = 0;

    /** INSERT: walks down comparing codes. Returns false if the code already exists. */
    public boolean insert(CourseRecord course) {
        TreeNode node = new TreeNode(course);
        if (root == null) {
            root = node;
            size++;
            return true;
        }
        TreeNode cur = root;
        while (true) {
            int cmp = course.getCode().compareToIgnoreCase(cur.data.getCode());
            if (cmp == 0) return false;
            if (cmp < 0) {
                if (cur.left == null) { cur.left = node; break; }
                cur = cur.left;
            } else {
                if (cur.right == null) { cur.right = node; break; }
                cur = cur.right;
            }
        }
        size++;
        return true;
    }

    /** SEARCH: returns the course or null. The codes visited are saved in pathJson(). */
    public CourseRecord search(String code) {
        StringBuilder path = new StringBuilder("[");
        int steps = 0;
        CourseRecord found = null;
        TreeNode cur = root;
        while (cur != null) {
            if (steps > 0) path.append(",");
            path.append("\"").append(CourseRecord.esc(cur.data.getCode())).append("\"");
            steps++;
            int cmp = code.compareToIgnoreCase(cur.data.getCode());
            if (cmp == 0) {
                found = cur.data;
                break;
            }
            cur = (cmp < 0) ? cur.left : cur.right;
        }
        lastPath = path.append("]").toString();
        lastPathLength = steps;
        return found;
    }

    /** Codes visited during the last search, in order, as a JSON array. */
    public String pathJson() { return lastPath; }

    /** How many nodes the last search had to look at. */
    public int pathLength() { return lastPathLength; }

    public TreeNode getRoot() { return root; }
    public int size()         { return size; }
    public int height()       { return TreeNode.height(root); }
    public String toJson()    { return TreeNode.toJson(root); }

    public void clear() {
        root = null;
        size = 0;
        lastPath = "[]";
        lastPathLength = 0;
    }
}
