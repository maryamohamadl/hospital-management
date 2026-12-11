public class CityGraph {
    private static MyHashMap<String, MyLinkedList<Edge>> adjacencyList = new MyHashMap<>();

    public void addNode(String node) {
        adjacencyList.putIfAbsent(node, new MyLinkedList<>());
    }

    public void removeNode(String node) {
        adjacencyList.remove(node);
        MyLinkedList<MyLinkedList<Edge>> allEdges = adjacencyList.values();
        for (int i = 0; i < allEdges.size(); i++) {
            MyLinkedList<Edge> edges = allEdges.get(i);
            edges.removeIf(edge -> edge.target.equals(node));
        }
    }

    public void addEdge(String source, String target, int weight) {
        adjacencyList.putIfAbsent(source, new MyLinkedList<>());
        adjacencyList.putIfAbsent(target, new MyLinkedList<>());
        adjacencyList.get(source).add(new Edge(target, weight));
    }

    public void removeEdge(String source, String target) {
        MyLinkedList<Edge> edges = adjacencyList.get(source);
        if (edges != null) {
            edges.removeIf(edge -> edge.target.equals(target));
        }
    }

    public int getEdgeWeight(String source, String target) {
        if (adjacencyList.get(source) == null) {
            System.out.println("Source node does not exist.");
            return -1;
        }

        MyLinkedList<Edge> edges = adjacencyList.get(source);
        for (int i = 0; i < edges.size(); i++) {
            Edge edge = edges.get(i);
            if (edge.target.equals(target)) {
                return edge.weight;
            }
        }

        System.out.println("No edge exists between " + source + " and " + target);
        return -1;
    }

    public MyHashMap<String, MyLinkedList<Edge>> getAdjacencyList() {
        return adjacencyList;
    }

    public static MyLinkedList<String> shortestPath(String start, String end) {
        MyHashMap<String, Integer> distances = new MyHashMap<>();
        MyHashMap<String, String> previous = new MyHashMap<>();
        MyPriorityQueue<Node> queue = new MyPriorityQueue<>();

        MyLinkedList<String> nodes = adjacencyList.keySet();
        for (int i = 0; i < nodes.size(); i++) {
            String node = nodes.get(i);
            distances.put(node, Integer.MAX_VALUE);
            previous.put(node, null);
        }
        distances.put(start, 0);
        queue.add(new Node(start, 0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            if (current.name.equals(end)) {
                break;
            }

            MyLinkedList<Edge> neighbors = adjacencyList.getOrDefault(current.name, new MyLinkedList<>());
            for (int i = 0; i < neighbors.size(); i++) {
                Edge edge = neighbors.get(i);
                int newDist = distances.get(current.name) + edge.weight;
                if (newDist < distances.get(edge.target)) {
                    distances.put(edge.target, newDist);
                    previous.put(edge.target, current.name);
                    queue.add(new Node(edge.target, newDist));
                }
            }
        }

        MyLinkedList<String> path = new MyLinkedList<>();
        for (String at = end; at != null; at = previous.get(at)) {
            path.addFirst(at);
        }
        return path.isEmpty() || !path.get(0).equals(start) ? new MyLinkedList<>() : path;
    }

    static class Edge {
        String target;
        int weight;

        Edge(String target, int weight) {
            this.target = target;
            this.weight = weight;
        }
    }

    static class Node implements Comparable<Node> {
        String name;
        int distance;

        Node(String name, int distance) {
            this.name = name;
            this.distance = distance;
        }

        @Override
        public int compareTo(Node other) {
            return Integer.compare(this.distance, other.distance);
        }
    }
}
