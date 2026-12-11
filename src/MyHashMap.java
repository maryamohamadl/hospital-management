public class MyHashMap<K, V> {
    private static final int SIZE = 16;
    private MyLinkedList<Entry<K, V>>[] buckets;

    public MyHashMap() {
        buckets = new MyLinkedList[SIZE];
        for (int i = 0; i < SIZE; i++) {
            buckets[i] = new MyLinkedList<>();
        }
    }

    public void put(K key, V value) {
        int index = getIndex(key);
        MyLinkedList<Entry<K, V>> bucket = buckets[index];
        if (bucket == null) {
            bucket = new MyLinkedList<>();
            buckets[index] = bucket;
        }
        for (int i = 0; i < bucket.size(); i++) {
            Entry<K, V> entry = bucket.get(i);
            if (entry.key.equals(key)) {
                entry.value = value;
                return;
            }
        }
        bucket.add(new Entry<>(key, value));
    }

    public V get(K key) {
        int index = getIndex(key);
        MyLinkedList<Entry<K, V>> bucket = buckets[index];
        if (bucket != null) {
            for (int i = 0; i < bucket.size(); i++) {
                Entry<K, V> entry = bucket.get(i);
                if (entry.key.equals(key)) {
                    return entry.value;
                }
            }
        }
        return null;
    }

    public void remove(K key) {
        int index = getIndex(key);
        MyLinkedList<Entry<K, V>> bucket = buckets[index];
        if (bucket != null) {
            bucket.removeIf(entry -> entry.key.equals(key));
        }
    }

    public V getOrDefault(K key, V defaultValue) {
        V value = get(key);
        return value != null ? value : defaultValue;
    }

    public void putIfAbsent(K key, V value) {
        if (get(key) == null) {
            put(key, value);
        }
    }

    public MyLinkedList<K> keySet() {
        MyLinkedList<K> keys = new MyLinkedList<>();
        for (MyLinkedList<Entry<K, V>> bucket : buckets) {
            if (bucket != null) {
                for (int i = 0; i < bucket.size(); i++) {
                    keys.add(bucket.get(i).key);
                }
            }
        }
        return keys;
    }

    public MyLinkedList<V> values() {
        MyLinkedList<V> values = new MyLinkedList<>();
        for (MyLinkedList<Entry<K, V>> bucket : buckets) {
            if (bucket != null) {
                for (int i = 0; i < bucket.size(); i++) {
                    values.add(bucket.get(i).value);
                }
            }
        }
        return values;
    }

    private int getIndex(K key) {
        return Math.abs(key.hashCode() % SIZE);
    }

    static class Entry<K, V> {
        K key;
        V value;

        Entry(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }
}
