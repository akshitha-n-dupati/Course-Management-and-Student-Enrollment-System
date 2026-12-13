package phase1_linear;

/**
 * PHASE 1 - Implementing queue using linked list (FIFO)
 * Holds enrollment requests: the first request in is the first one served.
 * enqueue adds at the rear, dequeue removes from the front.
 */
public class CourseQueue {

    private static class QueueNode {
        String data;
        QueueNode next;
        QueueNode(String data) { this.data = data; }
    }

    private QueueNode front;
    private QueueNode rear;
    private int size;

    public void enqueue(String request) {
        QueueNode node = new QueueNode(request);
        if (rear == null) {
            front = rear = node;
        } else {
            rear.next = node;
            rear = node;
        }
        size++;
    }

    /** Removes and returns the front request, or null if the queue is empty. */
    public String dequeue() {
        if (front == null) return null;
        String item = front.data;
        front = front.next;
        if (front == null) rear = null;
        size--;
        return item;
    }

    public String front()    { return front == null ? null : front.data; }
    public boolean isEmpty() { return front == null; }
    public int size()        { return size; }

    /** Requests from front to rear, as a JSON array of strings. */
    public String traverse() {
        StringBuilder sb = new StringBuilder("[");
        QueueNode cur = front;
        while (cur != null) {
            sb.append("\"").append(CourseRecord.esc(cur.data)).append("\"");
            if (cur.next != null) sb.append(",");
            cur = cur.next;
        }
        return sb.append("]").toString();
    }
}
