public class MyStack<T> {
    private MyLinkedList<T> list;

    public MyStack() {
        this.list = new MyLinkedList<>();
    }

    public void push(T data) {
        list.add(data);
    }

    public T pop() {
        if (list.size() == 0) throw new IllegalStateException("Stack is empty");
        T data = list.get(list.size() - 1);
        list.remove(data);
        return data;
    }

    public boolean isEmpty() {
        return list.size() == 0;
    }
}