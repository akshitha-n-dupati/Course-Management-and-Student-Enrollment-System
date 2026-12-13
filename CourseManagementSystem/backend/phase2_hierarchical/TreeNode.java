package phase2_hierarchical;

import phase1_linear.CourseRecord;

/**
 * Shared building block for Phase 2 trees (used by BinaryTreeStorage,
 * BinarySearchTree and TreeTraversals): one course plus two child links.
 */
public class TreeNode {
    CourseRecord data;
    TreeNode left;
    TreeNode right;

    TreeNode(CourseRecord data) {
        this.data = data;
    }

    /** The node and everything below it as nested JSON, so the page can draw the tree. */
    static String toJson(TreeNode n) {
        if (n == null) return "null";
        return "{\"code\":\"" + CourseRecord.esc(n.data.getCode())
                + "\",\"name\":\"" + CourseRecord.esc(n.data.getName())
                + "\",\"left\":" + toJson(n.left)
                + ",\"right\":" + toJson(n.right) + "}";
    }

    static int height(TreeNode n) {
        if (n == null) return 0;
        return 1 + Math.max(height(n.left), height(n.right));
    }
}
