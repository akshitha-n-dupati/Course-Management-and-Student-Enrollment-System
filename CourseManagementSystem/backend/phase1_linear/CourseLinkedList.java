package phase1_linear;

/**
 * PHASE 1 - Implementing linked list for data storage
 *         - Basic operations: insert, delete, traverse (plus search)
 * Singly linked list built with our own Node class (no java.util collections).
 */
public class CourseLinkedList {

    private static class Node {
        CourseRecord data;
        Node next;
        Node(CourseRecord data) { this.data = data; }
    }

    private Node head;
    private int size;

    /** INSERT: adds a course at the end. Returns false if the code already exists. */
    public boolean insert(CourseRecord course) {
        if (search(course.getCode()) != null) return false;
        Node node = new Node(course);
        if (head == null) {
            head = node;
        } else {
            Node cur = head;
            while (cur.next != null) cur = cur.next;
            cur.next = node;
        }
        size++;
        return true;
    }

    /** DELETE: removes the course with this code. Returns false if not found. */
    public boolean delete(String code) {
        if (head == null) return false;
        if (head.data.getCode().equalsIgnoreCase(code)) {
            head = head.next;
            size--;
            return true;
        }
        Node cur = head;
        while (cur.next != null) {
            if (cur.next.data.getCode().equalsIgnoreCase(code)) {
                cur.next = cur.next.next;
                size--;
                return true;
            }
            cur = cur.next;
        }
        return false;
    }

    /** SEARCH: walks the list, returns the course or null. */
    public CourseRecord search(String code) {
        Node cur = head;
        while (cur != null) {
            if (cur.data.getCode().equalsIgnoreCase(code)) return cur.data;
            cur = cur.next;
        }
        return null;
    }

    /** TRAVERSE: visits every node from head to end and returns them as a JSON array. */
    public String traverse() {
        StringBuilder sb = new StringBuilder("[");
        Node cur = head;
        while (cur != null) {
            sb.append(cur.data.toJson());
            if (cur.next != null) sb.append(",");
            cur = cur.next;
        }
        return sb.append("]").toString();
    }

    /** Copies the list into an array (used by the Phase 3 searching and sorting). */
    public CourseRecord[] toArray() {
        CourseRecord[] a = new CourseRecord[size];
        Node cur = head;
        for (int i = 0; cur != null; i++) {
            a[i] = cur.data;
            cur = cur.next;
        }
        return a;
    }

    public int size()        { return size; }
    public boolean isEmpty() { return head == null; }
}
