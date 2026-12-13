package phase2_hierarchical;

import phase1_linear.CourseRecord;

/**
 * PHASE 2, POINT 2: Performing tree traversals (inorder, preorder, postorder)
 *
 * Works on any tree built from TreeNode, so the same three methods are used
 * for both the binary tree and the binary search tree.
 * Each method returns a JSON array of course codes in visiting order.
 */
public class TreeTraversals {

    /** INORDER: Left, Root, Right */
    public static String inorder(TreeNode root) {
        StringBuilder sb = new StringBuilder("[");
        inorder(root, sb);
        return sb.append("]").toString();
    }

    private static void inorder(TreeNode n, StringBuilder sb) {
        if (n == null) return;
        inorder(n.left, sb);
        visit(n, sb);
        inorder(n.right, sb);
    }

    /** PREORDER: Root, Left, Right */
    public static String preorder(TreeNode root) {
        StringBuilder sb = new StringBuilder("[");
        preorder(root, sb);
        return sb.append("]").toString();
    }

    private static void preorder(TreeNode n, StringBuilder sb) {
        if (n == null) return;
        visit(n, sb);
        preorder(n.left, sb);
        preorder(n.right, sb);
    }

    /** POSTORDER: Left, Right, Root */
    public static String postorder(TreeNode root) {
        StringBuilder sb = new StringBuilder("[");
        postorder(root, sb);
        return sb.append("]").toString();
    }

    private static void postorder(TreeNode n, StringBuilder sb) {
        if (n == null) return;
        postorder(n.left, sb);
        postorder(n.right, sb);
        visit(n, sb);
    }

    private static void visit(TreeNode n, StringBuilder sb) {
        if (sb.length() > 1) sb.append(",");
        sb.append("\"").append(CourseRecord.esc(n.data.getCode())).append("\"");
    }
}
