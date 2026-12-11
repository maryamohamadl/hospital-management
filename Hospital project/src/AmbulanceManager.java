import java.text.SimpleDateFormat;

public class AmbulanceManager {
    private MyPriorityQueue<Ambulance> ambulances = new MyPriorityQueue<>();
    private static MyHashMap<String, Ambulance> ambulanceLocations = new MyHashMap<>();
    private static MyHashMap<String, MyLinkedList<String>> ambulanceHistory = new MyHashMap<>();
    private MyHashMap<String, String> ambulanceBaseMap = new MyHashMap<>();

    public void addAmbulance(String id, String location, int priority) {
        if (ambulanceBaseMap.get(id) != null) {
            System.out.println("Ambulance with ID " + id + " already exists.");
            return;
        }

        Ambulance ambulance = new Ambulance(id, location, priority, location);
        ambulances.add(ambulance);
        ambulanceLocations.put(id, ambulance);
        ambulanceBaseMap.put(id, location);

        System.out.println("Ambulance added: ID = " + id + ", location = " + location + ", Priority = " + priority + ", hospital = " + location);
    }


    public boolean removeAmbulance(String id) {
        Ambulance ambulance = ambulanceLocations.get(id);
        if (ambulance != null) {
            ambulances.remove(ambulance);
            ambulanceLocations.remove(id);
            ambulanceHistory.remove(id);
            System.out.println("Ambulance removed: ID = " + id);
            return true;
        } else {
            System.out.println("Ambulance with ID " + id + " not found.");
            return false;
        }
    }

    public void updateAmbulanceLocation(String id, String newLocation) {
        Ambulance ambulance = ambulanceLocations.get(id);
        if (ambulance != null) {
            ambulance.setLocation(newLocation);
        } else {
            System.out.println("Ambulance not found.");
        }
    }

    public void updateAmbulanceHistory(String ambulanceId, String targetLocation, int travelTime) {
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        String timestamp = dateFormat.format(new java.util.Date());

        String historyEntry = "Date: " + timestamp + " | From: " + ambulanceLocations.get(ambulanceId).getLocation()
                + " -> To: " + targetLocation + " | Travel Time: " + travelTime + " mins";

        if (ambulanceHistory.get(ambulanceId) == null) {
            ambulanceHistory.put(ambulanceId, new MyLinkedList<>());
        }

        MyLinkedList<String> historyList = ambulanceHistory.get(ambulanceId);
        if (!historyList.contains(historyEntry)) {
            historyList.add(historyEntry);
            ambulanceLocations.get(ambulanceId).addHistory(historyEntry);
        }
    }

    public static void displayAmbulanceHistory(String ambulanceId) {
        Ambulance ambulance = ambulanceLocations.get(ambulanceId);
        if (ambulance == null) {
            System.out.println("Ambulance not found.");
            return;
        }

        MyLinkedList<String> history = ambulanceHistory.get(ambulanceId);
        if (history != null && history.size() > 0) {
            System.out.println("History for Ambulance ID: " + ambulanceId);
            for (int i = 0; i < history.size(); i++) {
                System.out.println(history.get(i));
            }
        } else {
            System.out.println("No history available for this ambulance.");
        }
    }

    public void displayAmbulanceLocations() {
        MyLinkedList<Ambulance> allAmbulances = ambulances.toList();
        if (allAmbulances.size() > 0) {
            for (int i = 0; i < allAmbulances.size(); i++) {
                Ambulance ambulance = allAmbulances.get(i);
                System.out.println("  - ID: " + ambulance.getId() + ", Location: " + ambulance.getLocation());
            }
        } else {
            System.out.println("No general ambulances available.");
        }
    }

    public Ambulance getAmbulanceById(String id) {
        return ambulanceLocations.get(id);
    }

    public void removeAmbulancesFromHospital(String hospital) {
        MyPriorityQueue<Ambulance> updatedQueue = new MyPriorityQueue<>();
        while (!ambulances.isEmpty()) {
            Ambulance ambulance = ambulances.poll();
            if (!ambulance.getLocation().equals(hospital)) {
                updatedQueue.add(ambulance);
            }
        }
        ambulances = updatedQueue;
    }

    public Ambulance assignNearestAmbulance(String hospital, String targetLocation, CityGraph graph, boolean isEmergency) {
        Ambulance bestAmbulance = null;
        int shortestDistance = Integer.MAX_VALUE;

        if (isEmergency) {
            for (int i = 0; i < ambulances.size(); i++) {
                Ambulance ambulance = ambulances.get(i);
                MyLinkedList<String> path = graph.shortestPath(ambulance.getLocation(), targetLocation);
                int travelDistance = calculatePathDistance(path, graph);

                if (!path.isEmpty() && travelDistance < shortestDistance) {
                    bestAmbulance = ambulance;
                    shortestDistance = travelDistance;
                }
            }
        } else {
            MyLinkedList<String> hospitalAmbulances = ambulanceLocations.get(hospital);
            if (hospitalAmbulances != null && hospitalAmbulances.size() > 0) {
                for (int i = 0; i < hospitalAmbulances.size(); i++) {
                    String ambulanceId = hospitalAmbulances.get(i);
                    Ambulance ambulance = ambulanceLocations.get(ambulanceId);

                    if (ambulance != null) {
                        bestAmbulance = ambulance;
                        break;
                    }
                }
            }

            if (bestAmbulance == null) {
                for (int i = 0; i < ambulances.size(); i++) {
                    Ambulance ambulance = ambulances.get(i);
                    MyLinkedList<String> path = graph.shortestPath(ambulance.getLocation(), targetLocation);
                    int travelDistance = calculatePathDistance(path, graph);

                    if (!path.isEmpty() && travelDistance < shortestDistance) {
                        bestAmbulance = ambulance;
                        shortestDistance = travelDistance;
                    }
                }
            }
        }

        if (bestAmbulance != null) {

            updateAmbulanceLocationOverTime(bestAmbulance.getId(), bestAmbulance.getLocation(), targetLocation);

            updateAmbulanceHistory(bestAmbulance.getId(), targetLocation, shortestDistance);

            bestAmbulance.setLocation(targetLocation);

            return bestAmbulance;
        }
        System.out.println("No available ambulances.");
        return null;
    }

    private int calculatePathDistance(MyLinkedList<String> path, CityGraph graph) {
        int totalDistance = 0;
        for (int i = 0; i < path.size() - 1; i++) {
            int weight = graph.getEdgeWeight(path.get(i), path.get(i + 1));
            if (weight == -1) return Integer.MAX_VALUE;
            totalDistance += weight;
        }
        return totalDistance;
    }

    private void updateAmbulanceLocationOverTime(String ambulanceId, String start, String end) {
        new Thread(() -> {
            try {
                MyLinkedList<String> path = CityGraph.shortestPath(start, end);
                for (int i = 1; i < path.size(); i++) {
                    Thread.sleep(4000);
                    updateAmbulanceLocation(ambulanceId, path.get(i));
                    System.out.println("Ambulance " + ambulanceId + " moved to: " + path.get(i));

                    //                   updateAmbulanceHistory(ambulanceId, end, 4 * (path.size() - 1));
                }
                Ambulance ambulance = ambulanceLocations.get(ambulanceId);
                if (ambulance != null) {
                    ambulance.setLocation(end);
                    System.out.println("Ambulance " + ambulanceId + " has arrived at destination: " + end);
                    updateAmbulanceHistory(ambulanceId, end, 4 * (path.size() - 1));
                }
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }
}