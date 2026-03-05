

public class LinkedListOfHistory<T> {
    private Node<T> head;
    private Node<T> tail;
    private int size = 0;

    public static class Node<T> {
        T data;
        Node<T> next;
        Node<T> prev;

        Node(T data) {
            this.data = data;
        }
    }

    public Node<T> linkLast(T element) {

        Node<T> newNode = new Node<>(element);

        if (tail == null) {
            head = tail = newNode;
        } else {
            tail.next = newNode;
            newNode.prev = tail;
            tail = newNode;
        }

        size++;
        return newNode;
    }

    public void removeNode (Node<T> node) {

        if (node == null || size == 0) return;

        if (node.prev != null) {
            node.prev.next = node.next;
        } else {
            head = node.next;
        }

        if (node.next != null) {
            node.next.prev = node.prev;
        } else {
            tail = node.prev;
        }

        node.prev = null;
        node.next = null;

        size--;
    }

    public int getSize() {
        return size;
    }

    public Node<T> getHead() {
        return head;
    }
}
