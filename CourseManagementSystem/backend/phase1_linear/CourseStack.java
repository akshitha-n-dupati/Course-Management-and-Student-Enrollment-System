package phase1_linear;

/**
 * PHASE 1 - Implementing stack using linked list (LIFO)
 * Used for: (1) "Undo last enrollment"  (2) expression handling.
 * Each push adds a node at the head, each pop removes the head.
 */
public class CourseStack {

    private static class StackNode {
        Object data;
        StackNode next;
        StackNode(Object data, StackNode next) { this.data = data; this.next = next; }
    }

    private StackNode top;
    private int size;

    public void push(Object item) {
        top = new StackNode(item, top);
        size++;
    }

    /** Removes and returns the top item, or null if the stack is empty. */
    public Object pop() {
        if (top == null) return null;
        Object item = top.data;
        top = top.next;
        size--;
        return item;
    }

    /** Looks at the top item without removing it. */
    public Object peek() {
        return top == null ? null : top.data;
    }

    public boolean isEmpty() { return top == null; }
    public int size()        { return size; }

    /** Items from top to bottom, as a JSON array of strings. */
    public String traverse() {
        StringBuilder sb = new StringBuilder("[");
        StackNode cur = top;
        while (cur != null) {
            sb.append("\"").append(CourseRecord.esc(String.valueOf(cur.data))).append("\"");
            if (cur.next != null) sb.append(",");
            cur = cur.next;
        }
        return sb.append("]").toString();
    }
}
