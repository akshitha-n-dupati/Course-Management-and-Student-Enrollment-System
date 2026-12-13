package phase2_hierarchical;

import phase1_linear.CourseRecord;

/**
 * PHASE 2, POINT 1: Implementing binary tree for structured data storage
 *
 * A plain binary tree (no ordering rule). New courses fill the tree level by
 * level, left to right, so the tree stays complete: 1st course = root,
 * 2nd = root's left child, 3rd = root's right child, and so on.
 * (Traversals are in TreeTraversals.java.)
 */
public class BinaryTreeStorage {

    private TreeNode root;
    private int size;

    /** INSERT: places the course in the next free spot (level order). False if code exists. */
    public boolean insert(CourseRecord course) {
        if (contains(root, course.getCode())) return false;
        TreeNode node = new TreeNode(course);
        size++;
        if (root == null) {
            root = node;
            return true;
        }
        // The new node's position number is "size" (root = 1). Its binary digits after
        // the leading 1 are the path from the root: 0 = go left, 1 = go right.
        int steps = 31 - Integer.numberOfLeadingZeros(size);
        TreeNode cur = root;
        for (int i = steps - 1; i >= 1; i--) {
            cur = (((size >> i) & 1) == 0) ? cur.left : cur.right;
        }
        if ((size & 1) == 0) cur.left = node; else cur.right = node;
        return true;
    }

    private boolean contains(TreeNode n, String code) {
        if (n == null) return false;
        if (n.data.getCode().equalsIgnoreCase(code)) return true;
        return contains(n.left, code) || contains(n.right, code);
    }

    public TreeNode getRoot() { return root; }
    public int size()         { return size; }
    public int height()       { return TreeNode.height(root); }
    public String toJson()    { return TreeNode.toJson(root); }

    public void clear() {
        root = null;
        size = 0;
    }
}
