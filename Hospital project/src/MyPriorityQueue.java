public class MyPriorityQueue<T extends Comparable<T>> {
    private MyLinkedList<T> elements;

    public MyPriorityQueue() {
        elements = new MyLinkedList<>();
    }

    public void add(T element) {
        if (elements.isEmpty()) {
            elements.add(element);
        } else {
            int index = 0;
            for (int i = 0; i < elements.size(); i++) {
                if (elements.get(i).compareTo(element) > 0) {
                    break;
                }
                index++;
            }
            elements.add(element);
        }
    }

    public T poll() {
        if (elements.isEmpty()) {
            return null;
        }
        T first = elements.get(0);
        elements.removeIf(e -> e.equals(first));
        return first;
    }

    public boolean remove(T element) {
        return elements.removeIf(e -> e.equals(element));
    }

    public int size() {
        return elements.size();
    }

    public T get(int index) {
        return elements.get(index);
    }

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    public MyLinkedList<T> toList() {
        return elements;
    }
}