public class Ambulance extends MyLinkedList<String> implements Comparable<Ambulance> {
    private String id;
    private String location;
    private String hospital;
    private int priority;
    private MyLinkedList<String> history;

    Ambulance(String id, String location, int priority, String hospital) {
        this.id = id;
        this.location = location;
        this.hospital = hospital;
        this.priority = priority;
        this.history = new MyLinkedList<>();
    }

    public String getId() {
        return id;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public int getPriority() {
        return priority;
    }

    public void addHistory(String entry) {
        history.add(entry);
    }

    public MyLinkedList<String> getHistory() {
        return history;
    }

    @Override
    public int compareTo(Ambulance other) {
        return Integer.compare(this.priority, other.priority);
    }

    @Override
    public String toString() {
        return "Ambulance ID: " + id + ", Location: " + location + ", Priority: " + priority + ", History: " + history + ", Hospital: " + hospital;
    }

    public String getHospital() {
        return hospital;
    }
}
