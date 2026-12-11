public class MyQueue<T> {
    private MyLinkedList<T> list;

    public MyQueue() {
        this.list = new MyLinkedList<>();
    }

    public void enqueue(T data) {
        list.add(data);
    }

    public T dequeue() {
        if (list.size() == 0) throw new IllegalStateException("Queue is empty");
        T data = list.get(0);
        list.remove(data);
        return data;
    }

    public boolean isEmpty() {
        return list.size() == 0;
    }
}