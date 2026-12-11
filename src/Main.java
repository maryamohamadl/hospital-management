import com.google.gson.Gson;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.regex.Pattern;

public class Main {
    static Scanner input = new Scanner(System.in);
    private static final DrugTree DrugTree = new DrugTree();
    private static final DrugTrie DrugTrie = new DrugTrie();
    Random random = new Random(new Date().getTime());
    MyLinkedList<Hospital> accounts = new MyLinkedList<>();
    static MyHashMap<String, String> nodeTypes = new MyHashMap<>();
    private MyHashMap<String, String> ambulanceHistory = new MyHashMap<>();
    private static CityGraph cityGraph = new CityGraph();
    private static AmbulanceManager AmbulanceManager = new AmbulanceManager();
    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");

    public static void main(String[] args) {
        new Main();
    }

    private Main() {
        loadAccounts();
        while (true) {
            System.out.println("Welcome\n1. Create Account\n2. Login\n3. Exit");
            switch (getChoice(1, 4)) {
                case -1:
                    System.out.println("cannot return from First menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    System.out.println("-------------------");
                    CreateAccount();
                    break;
                case 2:
                    System.out.println("-------------------");
                    Login();
                    break;
                case 3:
                    saveAccounts();
                    System.exit(0);
            }
        }
    }

    private void CreateAccount() {

        String FullName;
        while (true) {
            System.out.println("Enter your Full Name (separated by space)(Enter B to return):");
            FullName = input.nextLine();
            if (FullName.equalsIgnoreCase("b"))
                return;
            else if (FullName.trim().contains(" "))
                break;
            else {
                System.out.println("Invalid entry.");
                System.out.println("-------------------");
            }
        }

        String NationalCode;
        while (true) {
            System.out.println("Enter your National Code (Enter B to return):");
            NationalCode = input.nextLine();
            if (NationalCode.equalsIgnoreCase("b"))
                return;
            else if (NationalCode.matches("\\d{10}"))
                break;
            else {
                System.out.println("Invalid entry.");
                System.out.println("-------------------");
            }
        }

        String Age;
        while (true) {
            System.out.println("Enter your Age (Enter B to return):");
            Age = input.nextLine();
            if (Age.equalsIgnoreCase("b"))
                return;
            else if (Age.matches("\\d+") && Integer.parseInt(Age) > 0) {
                break;
            } else {
                System.out.println("Invalid entry.");
                System.out.println("-------------------");
            }
        }

        String Role;
        while (true) {
            System.out.println("Enter your Role \n[1] Management\n[2] Ambulance Management\n[3] Clinic Doctor\n[4] Emergency Doctor\n[5] Patient\n[6] Pharmacy\n[7] Triage\n (Enter B to return):");
            Role = input.nextLine();
            if (Role.equalsIgnoreCase("b"))
                return;
            else if (Role.matches("[1-6]")) {
                Role = switch (Role) {
                    case "1" -> "Management";
                    case "2" -> "Ambulance Management";
                    case "3" -> "Clinic Doctor";
                    case "4" -> "Emergency Doctor";
                    case "5" -> "Patient";
                    case "6" -> "Pharmacy";
                    case "7" -> "Triage";
                    default -> null;
                };
                break;
            } else {
                System.out.println("Invalid entry.");
                System.out.println("-------------------");
            }
        }

        String Password;
        while (true) {
            System.out.println("Enter your Password: (including at least a letter and a number)(Enter B to return):");
            Password = input.nextLine();
            if (Password.equalsIgnoreCase("b"))
                return;
            else if (Pattern.compile(".*[a-zA-Z].*[0-9].*").matcher(Password).matches()) {
                break;
            } else {
                System.out.println("Invalid entry");
                System.out.println("-------------------");
            }
        }

        System.out.println("Account created successfully!");
        accounts.add(new Hospital(FullName, NationalCode, Age, Role, Password));
        saveAccounts();
    }

    private void Login() {

        Hospital LoggedinAccount = null;
        String Username;
        while (true) {
            System.out.println("Enter your Username (First Name + Last Name with space) (Enter B to return):");
            Username = input.nextLine();
            switch (Username) {
                case "b":
                case "B":
                    return;
            }
            for (int i = 0; i < accounts.size(); i++) {
                Hospital account = accounts.get(i);
                String fullName = account.getFullName();
                if (fullName.equalsIgnoreCase(Username)) {
                    LoggedinAccount = account;
                    break;
                }
            }
            if (LoggedinAccount != null) {
                break;
            } else {
                System.out.println("Username not found! Try again.");
                System.out.println("-------------------");
            }
        }

        String Password;
        PasswordLabel:
        while (true) {
            System.out.println("Enter your Account Password (Enter B to return):");
            Password = input.nextLine();
            switch (Password) {
                case "b":
                case "B":
                    return;
                default:
                    if (LoggedinAccount.checkPassword(Password)) {
                        break PasswordLabel;
                    } else {
                        System.out.println("Wrong Password!");
                        System.out.println("-------------------");
                    }
            }
        }
        System.out.println("-------------------");
        LoggedinAccount.addAccountLog(dateFormat.format(new Date()), "Logged into Account.");
        saveAccounts();
        switch (LoggedinAccount.getRole()) {
            case "Patient" -> PatientMenu(LoggedinAccount);
            case "Clinic Doctor", "Emergency Doctor" -> DoctorMenu(LoggedinAccount);
            case "Pharmacy" -> PharmacyMenu(LoggedinAccount);
            case "Triage" -> TriageMenu(LoggedinAccount);
            case "Management" -> ManagementMenu(LoggedinAccount);
            case "Ambulance Management" -> AmbulanceManagement(LoggedinAccount);
        }
    }

    private void AmbulanceManagement(Hospital loggedinAccount) {
        AccountMenu:
        while (true) {
            System.out.println("Welcome to Ambulance Management menu:");
            System.out.println("1. Add Node (Hospital, House, Access Point)\n2. Remove Node\n3. Add Edge\n4. Remove Edge\n5. Add Ambulance\n6. Remove Ambulance\n7. Ambulance Location\n8. Assign Ambulance\n9. Display Shortest Path\n10. Ambulance History\n11. Emergency\n12. Log out");

            switch (getChoice(1, 12)) {
                case -1:
                    System.out.println("cannot return account menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    addNode();
                    System.out.println("-------------------");
                    break;
                case 2:
                    removeNode();
                    System.out.println("-------------------");
                    break;
                case 3:
                    addEdge();
                    System.out.println("-------------------");
                    break;
                case 4:
                    removeEdge();
                    System.out.println("-------------------");
                    break;
                case 5:
                    addAmbulance();
                    System.out.println("-------------------");
                    break;
                case 6:
                    removeAmbulance();
                    System.out.println("-------------------");
                    break;
                case 7:
                    displayAmbulanceLocation(loggedinAccount);
                    System.out.println("-------------------");
                    break;
                case 8:
                    assignAmbulance();
                    System.out.println("-------------------");
                    break;
                case 9:
                    displayShortestPath();
                    System.out.println("-------------------");
                    break;
                case 10:
                    displayAmbulanceHistory();
                    System.out.println("-------------------");
                    break;
                case 11:
                    handleEmergency();
                    System.out.println("-------------------");
                    break;
                case 12:
                    loggedinAccount.addAccountLog(dateFormat.format(new Date()), "logged out from account.");
                    saveAccounts();
                    return;

            }
        }
    }

    private static void addNode() {
        System.out.println("Enter node name (or 'B' to return): ");
        String name = input.nextLine().trim();
        if (name.equalsIgnoreCase("B")) return;

        if (name.isEmpty() || nodeTypes.get(name) != null) {
            System.out.println("Invalid entry. Node already exists or input is empty.");
            return;
        }

        System.out.println("Enter node type (Hospital, House, Access Point): ");
        String type = input.nextLine().trim();
        if (type.equalsIgnoreCase("B")) return;

        if (!type.equalsIgnoreCase("Hospital") && !type.equalsIgnoreCase("House") && !type.equalsIgnoreCase("Access Point")) {
            System.out.println("Invalid node type. Must be 'Hospital', 'House' or 'Access Point'.");
            return;
        }

        cityGraph.addNode(name);
        nodeTypes.put(name, type);
        System.out.println(type + " added successfully: " + name);
    }

    private static void removeNode() {
        System.out.println("Enter node name to remove (or 'B' to return): ");
        String name = input.nextLine().trim();
        if (name.equalsIgnoreCase("B")) return;

        String nodeType = nodeTypes.get(name);
        if (nodeType == null) {
            System.out.println("Node does not exist.");
            return;
        }

        if (nodeTypes.get(name).equals("Hospital")) {
            AmbulanceManager.removeAmbulancesFromHospital(name);
        }
        cityGraph.removeNode(name);
        nodeTypes.remove(name);
        System.out.println("Node removed successfully: " + name);
    }

    private static void addEdge() {
        System.out.println("Enter source node (or 'B' to return): ");
        String source = input.nextLine().trim();
        if (source.equalsIgnoreCase("B")) return;

        System.out.println("Enter target node (or 'B' to return): ");
        String target = input.nextLine().trim();
        if (target.equalsIgnoreCase("B")) return;

        if (nodeTypes.get(source) == null || nodeTypes.get(target) == null) {
            System.out.println("Invalid nodes. One or both nodes do not exist.");
            return;
        }

        System.out.println("Enter edge weight (positive integer): ");
        if (!input.hasNextInt()) {
            System.out.println("Invalid weight. Must be a positive integer.");
            input.next();
            return;
        }

        int weight = input.nextInt();
        input.nextLine();
        if (weight <= 0) {
            System.out.println("Invalid weight. Must be greater than 0.");
            return;
        }

        cityGraph.addEdge(source, target, weight);
        System.out.println("Edge added successfully.");
    }

    private static void removeEdge() {
        System.out.println("Enter source node (or 'B' to return): ");
        String source = input.nextLine().trim();
        if (source.equalsIgnoreCase("B")) return;

        System.out.println("Enter target node (or 'B' to return): ");
        String target = input.nextLine().trim();
        if (target.equalsIgnoreCase("B")) return;

        if (nodeTypes.get(source) == null || nodeTypes.get(target) == null) {
            System.out.println("Invalid nodes. One or both nodes do not exist.");
            return;
        }

        cityGraph.removeEdge(source, target);
        System.out.println("Edge removed successfully.");
    }

    private void addAmbulance() {
        System.out.println("Enter ambulance ID (or 'B' to return): ");
        String id = input.nextLine().trim();
        if (id.equalsIgnoreCase("B")) return;

        System.out.println("Enter location name (or 'B' to return): ");
        String location = input.nextLine().trim();
        if (location.equalsIgnoreCase("B")) return;

        if (Main.nodeTypes.get(location) == null ||
                (!Main.nodeTypes.get(location).equalsIgnoreCase("Hospital") && !Main.nodeTypes.get(location).equalsIgnoreCase("Access Point"))) {
            System.out.println("Invalid base location. Must be a 'Hospital' or 'Access Point'.");
            return;
        }

        System.out.println("Enter ambulance priority (positive integer): ");
        if (!input.hasNextInt()) {
            System.out.println("Invalid priority. Must be a positive integer.");
            input.next();
            return;
        }

        int priority = input.nextInt();
        input.nextLine();
        if (priority <= 0) {
            System.out.println("Invalid priority. Must be greater than 0.");
            return;
        }

        AmbulanceManager.addAmbulance(id, location, priority);
        System.out.println("Ambulance added successfully.");
    }

    private void removeAmbulance() {
        System.out.println("Enter ambulance ID to remove (or 'B' to return): ");
        String id = input.nextLine().trim();
        if (id.equalsIgnoreCase("B")) return;

        if (AmbulanceManager.getAmbulanceById(id) == null) {
            System.out.println("Ambulance not found.");
            return;
        }

        AmbulanceManager.removeAmbulance(id);
        System.out.println("Ambulance removed successfully.");
    }

    private void displayAmbulanceLocation(Hospital loggedinAccount) {
        while (true) {
            System.out.println("-------------------");
            System.out.println("Enter your choice: ");
            System.out.println("1. View all ambulance locations");
            System.out.println("2. View a specific ambulance location");
            System.out.println("3. Return to main menu");

            switch (getChoice(1, 3)) {
                case -1:
                    System.out.println("cannot return account menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    System.out.println("-------------------");
                    System.out.println("Displaying all ambulance locations:");
                    AmbulanceManager.displayAmbulanceLocations();
                    break;
                case 2:
                    System.out.println("-------------------");
                    System.out.println("Enter the ambulance ID: ");
                    String id = input.nextLine();
                    Ambulance ambulance = AmbulanceManager.getAmbulanceById(id);
                    if (ambulance != null) {
                        System.out.println("Ambulance ID: " + ambulance.getId() + ", Location: " + ambulance.getLocation());
                    } else {
                        System.out.println("Ambulance not found.");
                    }
                    break;
                case 3:
                    AmbulanceManagement(loggedinAccount);
                    break;
            }
        }
    }

    private static void assignAmbulance() {
        System.out.println("Enter hospital you want to call (or 'B' to return): ");
        String hospital = input.nextLine().trim();
        if (hospital.equalsIgnoreCase("B")) return;

        System.out.println("Enter target location (or 'B' to return): ");
        String targetLocation = input.nextLine().trim();
        if (targetLocation.equalsIgnoreCase("B")) return;

        if (nodeTypes.get(targetLocation) == null || nodeTypes.get(hospital) == null) {
            System.out.println("Invalid location. The specified node does not exist.");
            return;
        }

        Ambulance nearestAmbulance = AmbulanceManager.assignNearestAmbulance(hospital, targetLocation, cityGraph, false);
        if (nearestAmbulance != null) {
            System.out.println("Assigned Ambulance: " + nearestAmbulance.getId());

            String startLocation = nearestAmbulance.getLocation();
            int travelTime = cityGraph.shortestPath(startLocation, targetLocation).size();

            System.out.println("Ambulance " + nearestAmbulance.getId() + " dispatched from " + hospital + " to " + targetLocation);

            AmbulanceManager.updateAmbulanceHistory(nearestAmbulance.getId(), targetLocation, travelTime);
            AmbulanceManager.updateAmbulanceLocation(nearestAmbulance.getId(), targetLocation);
        }
    }

    private static void displayShortestPath() {
        System.out.println("Enter start node (or 'B' to return): ");
        String start = input.nextLine().trim();
        if (start.equalsIgnoreCase("B")) return;

        System.out.println("Enter end node (or 'B' to return): ");
        String end = input.nextLine().trim();
        if (end.equalsIgnoreCase("B")) return;

        if (nodeTypes.get(start) == null || nodeTypes.get(end) == null) {
            System.out.println("Invalid nodes. One or both nodes do not exist.");
            return;
        }

        MyLinkedList<String> path = cityGraph.shortestPath(start, end);
        if (path.size() > 0) {
            System.out.println("Shortest Path from " + start + " to " + end + ":");
            int totalDistance = 0;
            for (int i = 0; i < path.size() - 1; i++) {
                String current = path.get(i);
                String next = path.get(i + 1);
                int distance = cityGraph.getEdgeWeight(current, next);

                if (distance == -1) {
                    System.out.println("Error retrieving edge weight.");
                    return;
                }
                totalDistance += distance;
                System.out.println(current + " -> " + next + " (Distance: " + distance + ")");
            }
            System.out.println("Total Distance: " + totalDistance);
        } else {
            System.out.println("No path found.");
        }
    }

    public void displayAmbulanceHistory() {
        System.out.println("Enter ambulance ID to view history (or 'B' to return): ");
        String id = input.nextLine().trim();
        if (id.equalsIgnoreCase("B")) return;

        if (AmbulanceManager.getAmbulanceById(id) == null) {
            System.out.println("Ambulance not found.");
            return;
        }

        AmbulanceManager.displayAmbulanceHistory(id);
    }

    private void handleEmergency() {
        System.out.println("Enter patient location (house name) or 'B' to return: ");
        String houseName = input.nextLine().trim();
        if (houseName.equalsIgnoreCase("B")) return;

        System.out.println("Enter hospital you want to call (or 'B' to return): ");
        String hospital = input.nextLine().trim();
        if (hospital.equalsIgnoreCase("B")) return;

        if (nodeTypes.get(houseName) == null || !nodeTypes.get(houseName).equalsIgnoreCase("House") || nodeTypes.get(hospital) == null) {
            System.out.println("The specified house does not exist in the city graph.");
            return;
        }

        assignEmergencyAmbulance(houseName, hospital);
    }

    public void assignEmergencyAmbulance(String houseName, String hospital) {
        if (nodeTypes.get(houseName) == null) {
            System.out.println("Invalid house location.");
            return;
        }

        Ambulance nearestAmbulance = AmbulanceManager.assignNearestAmbulance(hospital, houseName, cityGraph, true);
        if (nearestAmbulance != null) {
            System.out.println("Emergency Ambulance Assigned: " + nearestAmbulance.getId());

            String startLocation = nearestAmbulance.getLocation();
            int travelTime = cityGraph.shortestPath(startLocation, houseName).size();

            System.out.println("Emergency response initiated from " + hospital + " to " + houseName);

            System.out.println("Ambulance " + nearestAmbulance.getId() + " dispatched from " + hospital + " to " + houseName);

            AmbulanceManager.updateAmbulanceHistory(nearestAmbulance.getId(), houseName, travelTime);
            AmbulanceManager.updateAmbulanceLocation(nearestAmbulance.getId(), houseName);
        } else {
            System.out.println("No available ambulances.");
        }
    }

    private void PatientMenu(Hospital loggedinAccount) {

        AccountMenu:
        while (true) {
            System.out.println("Welcome to patient menu:");
            System.out.println("1. Book Appointment\n2. Cancel Appointment\n3. show Drugs\n4. View/Edit Account\n5. Account Log\n6. Delete Account\n7. Logout");
            switch (getChoice(1, 7)) {
                case -1:
                    System.out.println("cannot return account menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    BookAppointment(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 2:
                    CancelAppointment(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 3:
                    showMedicine(loggedinAccount);
                    break;
                case 4:
                    ViewEditAccount(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 5:
                    loggedinAccount.printAccountLog();
                    System.out.println("------------------------");
                    break;
                case 6:
                    if (!(DeleteAccount(loggedinAccount)))
                        break;
                    else return;
                case 7:
                    loggedinAccount.addAccountLog(dateFormat.format(new Date()), "logged out from account.");
                    saveAccounts();
                    return;
            }
        }
    }

    public Hospital findPatientByNationalCode(String nationalCode) {
        for (int i = 0; i < accounts.size(); i++) {
            Hospital patient = accounts.get(i);
            if (patient.getRole().equalsIgnoreCase("Patient") && patient.getNationalCode().equals(nationalCode)) {
                return patient;
            }
        }
        return null;
    }

    public Hospital findDoctorByName(String doctorName) {
        for (int i = 0; i < accounts.size(); i++) {
            Hospital doctor = accounts.get(i);
            if ((doctor.getRole().equalsIgnoreCase("Clinic Doctor") || doctor.getRole().equalsIgnoreCase("Emergency Doctor")) && doctor.getFullName().equalsIgnoreCase(doctorName)) {
                return doctor;
            }
        }
        return null;
    }

    private void BookAppointment(Hospital loggedinAccount) {
        System.out.println("Enter your National Code:");
        String nationalCode = input.nextLine();
        Hospital patient = findPatientByNationalCode(nationalCode);
        if (patient == null) {
            System.out.println("Patient not found. Cannot proceed with booking.");
            return;
        }

        System.out.println("Available Clinics:");
        Hospital.listClinics();
        System.out.println("Choose a clinic (Enter name):");
        String clinicName = input.nextLine();
        if (!Hospital.findClinic(clinicName)) {
            System.out.println("Clinic not found!");
            return;
        }

        System.out.println("Available doctors in this clinic:");
        for (int i = 0; i < accounts.size(); i++) {
            Hospital doctor = accounts.get(i);
            if ((doctor.getRole().equalsIgnoreCase("Clinic Doctor") || doctor.getRole().equalsIgnoreCase("Emergency Doctor")) && doctor.getClinicName().equalsIgnoreCase(clinicName)) {
                System.out.println("- Dr. " + doctor.getFullName());
            }
        }
        System.out.println("Enter doctor's name:");
        String doctorName = input.nextLine();

        Hospital doctor = findDoctorByName(doctorName);
        if (doctor == null) {
            System.out.println("Doctor not found!");
            return;
        }

        doctor.addToQueue(loggedinAccount);
        System.out.println("Appointment booked with Dr. " + doctorName + " at " + clinicName);
    }

    private void CancelAppointment(Hospital loggedinAccount) {
        System.out.println("Enter your National Code:");
        String nationalCode = input.nextLine();
        Hospital patient = findPatientByNationalCode(nationalCode);
        if (patient == null) {
            System.out.println("Patient not found. Cannot proceed with booking.");
            return;
        }

        System.out.println("Enter clinic name:");
        String clinicName = input.nextLine();
        if (!Hospital.findClinic(clinicName)) {
            System.out.println("Clinic not found!");
            return;
        }
        System.out.println("Enter doctor name:");
        String doctorName = input.nextLine();
        Hospital doctor = findDoctorByName(doctorName);
        if (doctor == null) {
            System.out.println("Doctor not found!");
            return;
        }
        if (doctor.removeFromQueue(loggedinAccount)) {
            System.out.println("Appointment cancelled successfully.");
        } else {
            System.out.println("You were not in the queue.");
        }
    }

    private void showMedicine(Hospital loggedinAccount) {
        System.out.println("Enter your national code:");
        String nationalCode = input.nextLine();
        Hospital patient = findPatientByNationalCode(nationalCode);
        if (patient == null || patient.getPrescriptions().isEmpty()) {
            System.out.println("No medicine found.");
            return;
        }
        System.out.println("medicines:");
        MyStack<String> prescriptions = patient.getPrescriptions();
    }

    private void DoctorMenu(Hospital loggedinAccount) {

        AccountMenu:
        while (true) {
            System.out.println("Welcome to doctor menu:");
            System.out.println("1. View Patients\n2. Start Consultation\n3. View/Edit Account\n4. Account Log\n5. Delete Account\n6. Logout");
            switch (getChoice(1, 6)) {
                case -1:
                    System.out.println("cannot return account menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    viewPatients(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 2:
                    startConsultation(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 3:
                    ViewEditAccount(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 4:
                    loggedinAccount.printAccountLog();
                    System.out.println("------------------------");
                    break;
                case 5:
                    if (!(DeleteAccount(loggedinAccount)))
                        break;
                    else return;
                case 6:
                    loggedinAccount.addAccountLog(dateFormat.format(new Date()), "logged out from account.");
                    saveAccounts();
                    return;
            }
        }
    }

    private void viewPatients(Hospital loggedinAccount) {
        if (loggedinAccount.isQueueEmpty()) {
            System.out.println("No patients in the queue.");
            return;
        }
        System.out.println("List of patients in the queue:");
        int i = 1;
        while (!loggedinAccount.isQueueEmpty()) {
            Hospital patient = loggedinAccount.nextPatient();
            System.out.println(i + ". " + patient.getFullName() + " | Age: " + patient.getAge() + " | National Code: " + patient.getNationalCode());
            i++;
        }
    }

    private void startConsultation(Hospital loggedinAccount) {
        if (loggedinAccount.isQueueEmpty()) {
            System.out.println("No patients in the queue.");
            return;
        }
        Hospital patient = loggedinAccount.nextPatient();
        System.out.println("Consulting with: " + patient);
        MyStack<String> prescriptions = new MyStack<>();
        System.out.println("Enter prescribed medicines (type 'done' to finish):");
        while (true) {
            String medicine = input.nextLine();
            if (medicine.equalsIgnoreCase("done")) break;
            prescriptions.push(medicine);
        }
        patient.setPrescriptions(prescriptions);
        System.out.println("Consultation finished. Patient's prescriptions saved.");
    }

    private void PharmacyMenu(Hospital loggedinAccount) {

        AccountMenu:
        while (true) {
            System.out.println("Welcome to pharmacy menu:");
            System.out.println("1. Add Drug\n2. Delete Drug\n3. Search Drug\n4. Display All Drugs\n5. Calculate Total Stock\n6. Find Cheapest and Most Expensive Drugs\n7. Calculate Tree Depth\n8. Autocomplete Drug Name\n9. Display Category\n10. Add Category\n11. Delete Category\n12. Dispense Medicines\n13. View/Edit Account\n14. Account Log\n15. Delete Account\n16. Logout");
            switch (getChoice(1, 16)) {
                case -1:
                    System.out.println("cannot return account menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    addDrug();
                    System.out.println("------------------------");
                    break;
                case 2:
                    deleteDrug();
                    System.out.println("------------------------");
                    break;
                case 3:
                    searchDrug();
                    System.out.println("------------------------");
                    break;
                case 4:
                    DrugTree.displayAllDrugs();
                    System.out.println("------------------------");
                    break;
                case 5:
                    System.out.println("Total Stock: " + DrugTree.calculateTotalStock());
                    System.out.println("------------------------");
                    break;
                case 6:
                    displayCheapestAndMostExpensive();
                    System.out.println("------------------------");
                    break;
                case 7:
                    System.out.println("Tree Depth: " + DrugTree.calculateDepth());
                    System.out.println("------------------------");
                    break;
                case 8:
                    autocompleteDrugName();
                    System.out.println("------------------------");
                    break;
                case 9:
                    displayCategory();
                    System.out.println("------------------------");
                    break;
                case 10:
                    addCategory();
                    System.out.println("------------------------");
                    break;
                case 11:
                    deleteCategory();
                    System.out.println("------------------------");
                    break;
                case 12:
                    dispenseMedicines();
                    System.out.println("------------------------");
                    break;
                case 13:
                    ViewEditAccount(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 14:
                    loggedinAccount.printAccountLog();
                    System.out.println("------------------------");
                    break;
                case 15:
                    if (!(DeleteAccount(loggedinAccount)))
                        break;
                    else return;
                case 16:
                    loggedinAccount.addAccountLog(dateFormat.format(new Date()), "logged out from account.");
                    saveAccounts();
                    return;
            }
        }
    }

    private void dispenseMedicines() {
        System.out.println("Enter patient's national code:");
        String nationalCode = input.nextLine();
        Hospital patient = findPatientByNationalCode(nationalCode);
        if (patient == null || patient.getPrescriptions().isEmpty()) {
            System.out.println("No prescriptions found for this patient.");
            return;
        }
        System.out.println("Dispensing medicines:");
        MyStack<String> prescriptions = patient.getPrescriptions();
        while (!prescriptions.isEmpty()) {
            System.out.println("Dispensed: " + prescriptions.pop());
        }
        System.out.println("All medicines dispensed.");
    }

    private static void addDrug() {
        try {
            System.out.println("Enter Drug ID:");
            int id = Integer.parseInt(input.nextLine());
            if (id <= 0) {
                System.out.println("Error: Drug ID must be a positive integer.");
                return;
            }

            System.out.println("Enter Drug Name:");
            String name = input.nextLine().trim();
            if (!name.matches("[a-zA-Z\\s]+")) {
                System.out.println("Error: Drug name must only contain English letters and whitespace.");
                return;
            }

            System.out.println("Enter Drug Price:");
            double price = input.nextDouble();
            if (price <= 0) {
                System.out.println("Error: Price must be greater than 0.");
                return;
            }

            System.out.println("Enter Drug Stock:");
            int stock = input.nextInt();
            input.nextLine();
            if (stock < 0) {
                System.out.println("Error: Stock cannot be negative.");
                return;
            }

            System.out.println("Enter Drug Category:");
            String category = input.nextLine();

            Drug drug = new Drug(id, name, price, stock, category);
            DrugTree.addDrug(drug);
            DrugTrie.insert(name);
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid input format.");
        }
    }

    private static void deleteDrug() {
        System.out.println("Enter Drug ID to delete:");
        int id = input.nextInt();
        if (DrugTree.deleteDrug(id)) {
            System.out.println("Drug deleted successfully.");
        } else {
            System.out.println("Drug not found.");
        }
    }

    private static void searchDrug() {
        System.out.println("1. Search by ID");
        System.out.println("2. Search by Price Range");
        int choice = input.nextInt();

        if (choice == 1) {
            System.out.println("Enter Drug ID:");
            int id = input.nextInt();
            Drug drug = DrugTree.searchDrugById(id);
            if (drug != null) {
                System.out.println(drug);
            } else {
                System.out.println("Drug not found.");
            }
        } else if (choice == 2) {
            System.out.println("Enter Minimum Price:");
            double minPrice = input.nextDouble();

            System.out.println("Enter Maximum Price:");
            double maxPrice = input.nextDouble();

            Drug[] drugsInRange = DrugTree.searchDrugsByPriceRange(minPrice, maxPrice);
            if (drugsInRange.length == 0) {
                System.out.println("No drugs found in the specified price range.");
            } else {
                System.out.println("Drugs in Price Range:");
                for (Drug drug : drugsInRange) {
                    System.out.println(drug);
                }
            }
        } else {
            System.out.println("Invalid choice.");
        }
    }

    private static void displayCheapestAndMostExpensive() {
        Drug cheapest = DrugTree.findCheapestDrug();
        Drug mostExpensive = DrugTree.findMostExpensiveDrug();

        if (cheapest != null) {
            System.out.println("Cheapest Drug: " + cheapest);
        } else {
            System.out.println("No drugs available.");
        }

        if (mostExpensive != null) {
            System.out.println("Most Expensive Drug: " + mostExpensive);
        } else {
            System.out.println("No drugs available.");
        }
    }

    private static void autocompleteDrugName() {
        System.out.println("Enter Drug Name Prefix:");
        String prefix = input.nextLine();
        String[] suggestions = DrugTrie.search(prefix);

        if (suggestions.length == 0) {
            System.out.println("No suggestions found.");
        } else {
            System.out.println("Suggestions:");
            for (String suggestion : suggestions) {
                System.out.println(suggestion);
            }
        }
    }

    private static void displayCategory() {
        DrugTree.displayCategory();
    }

    private static void addCategory() {
        System.out.println("Enter New Category Name:");
        String category = input.nextLine();
        DrugTree.addCategory(category);
    }

    private static void deleteCategory() {
        System.out.println("Enter Category Name to delete:");
        String category = input.nextLine();
        DrugTree.deleteCategory(category);
    }

    private void TriageMenu(Hospital loggedinAccount) {

        AccountMenu:
        while (true) {
            System.out.println("Welcome to Triage menu:");
            System.out.println("1. Assign Code to Patient\n2. View/Edit Account\n3. Account Log\n4. Delete Account\n5. Logout");
            switch (getChoice(1, 5)) {
                case -1:
                    System.out.println("cannot return account menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    assignTriageCode(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 2:
                    ViewEditAccount(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 3:
                    loggedinAccount.printAccountLog();
                    System.out.println("------------------------");
                    break;
                case 4:
                    if (!(DeleteAccount(loggedinAccount)))
                        break;
                    else return;
                case 5:
                    loggedinAccount.addAccountLog(dateFormat.format(new Date()), "logged out from account.");
                    saveAccounts();
                    return;
            }
        }
    }

    private void assignTriageCode(Hospital loggedinAccount) {
        System.out.println("Enter patient's national code:");
        String nationalCode = input.nextLine();
        Hospital patient = findPatientByNationalCode(nationalCode);
        if (patient == null) {
            System.out.println("Patient not found. Creating new account:");
            CreateAccount();
        }

        System.out.println("Available Clinics:");
        Hospital.listClinics();
        System.out.println("Choose a clinic (Enter name):");
        String clinicName = input.nextLine();
        if (!Hospital.findClinic(clinicName)) {
            System.out.println("Clinic not found!");
            return;
        }

        System.out.println("Available doctors in this clinic:");
        for (int i = 0; i < accounts.size(); i++) {
            Hospital doctor = accounts.get(i);
            if ((doctor.getRole().equalsIgnoreCase("Clinic Doctor") || doctor.getRole().equalsIgnoreCase("Emergency Doctor")) && doctor.getClinicName().equalsIgnoreCase(clinicName)) {
                System.out.println("- Dr. " + doctor.getFullName());
            }
        }
        System.out.println("Enter doctor's name:");
        String doctorName = input.nextLine();

        Hospital doctor = findDoctorByName(doctorName);
        if (doctor == null) {
            System.out.println("Doctor not found!");
            return;
        }

        System.out.println("Enter triage code (lower number = higher priority):");
        int triageCode = input.nextInt();
        patient.setTriageCode(triageCode);
        System.out.println("Triage code assigned: " + triageCode);

        doctor.addToQueue(loggedinAccount);
        System.out.println("Appointment booked with Dr. " + doctorName + " at " + clinicName);
    }

    private void ManagementMenu(Hospital loggedinAccount) {

        AccountMenu:
        while (true) {
            System.out.println("Welcome to management menu:");
            System.out.println("1. Add User\n2. Add Clinic\n3. add Doctor to clinic\n4. Remove User\n5. Remove Clinic\n6. Remove Doctor from clinic\n7. Search User\n8. View/Edit Account\n9. Account Log\n10. Delete Account\n11. Logout");
            switch (getChoice(1, 11)) {
                case -1:
                    System.out.println("cannot return account menu.");
                    System.out.println("-------------------");
                    break;
                case 1:
                    addUser();
                    System.out.println("------------------------");
                    break;
                case 2:
                    addClinic();
                    System.out.println("------------------------");
                    break;
                case 3:
                    assignDoctorToClinic();
                    System.out.println("------------------------");
                    break;
                case 4:
                    removeUser();
                    System.out.println("------------------------");
                    break;
                case 5:
                    removeClinic();
                    System.out.println("------------------------");
                    break;
                case 6:
                    removeDoctorFromClinic();
                    System.out.println("------------------------");
                    break;
                case 7:
                    searchUser();
                    System.out.println("------------------------");
                    break;
                case 8:
                    ViewEditAccount(loggedinAccount);
                    System.out.println("------------------------");
                    break;
                case 9:
                    loggedinAccount.printAccountLog();
                    System.out.println("------------------------");
                    break;
                case 10:
                    if (!(DeleteAccount(loggedinAccount)))
                        break;
                    else return;
                case 11:
                    loggedinAccount.addAccountLog(dateFormat.format(new Date()), "logged out from account.");
                    saveAccounts();
                    return;
            }
        }
    }

    private void addUser() {
        CreateAccount();
    }

    private void addClinic() {
        System.out.println("Enter the name of the new Clinic:");
        String clinicName = input.nextLine();
        Hospital.addClinic(clinicName);
        System.out.println("Clinic | " + clinicName + " | added successfully.");
    }

    private void assignDoctorToClinic() {
        System.out.println("Enter the full name of the doctor:");
        String fullName = input.nextLine();

        Hospital doctor = findDoctorByName(fullName);
        if (doctor == null) {
            System.out.println("Doctor not found or invalid role!");
            return;
        }

        if (doctor.getClinicName() != null) {
            System.out.println("Doctor is already assigned to a clinic: " + doctor.getClinicName());
            return;
        }

        System.out.println("Available Clinics:");
        Hospital.listClinics();
        System.out.println("Enter the clinic name to assign the doctor:");
        String clinicName = input.nextLine();

        if (!Hospital.findClinic(clinicName)) {
            System.out.println("Clinic not found!");
            return;
        }

        doctor.setClinicName(clinicName);
        System.out.println("Doctor " + doctor.getFullName() + " has been assigned to clinic " + clinicName + ".");
    }

    private void removeUser() {
        System.out.println("Enter the National Code of the user to remove:");
        String nationalCode = input.nextLine();

        boolean removed = false;
        for (int i = 0; i < accounts.size(); i++) {
            Hospital account = accounts.get(i);
            if (account.getNationalCode().equals(nationalCode)) {
                accounts.remove(account);
                removed = true;
                break;
            }
        }

        if (removed) {
            System.out.println("User removed successfully.");
        } else {
            System.out.println("User not found.");
        }
    }

    private void removeClinic() {
        System.out.println("Enter the name of the Clinic to be removed:");
        String clinicName = input.nextLine();
        if (Hospital.removeClinic(clinicName)) {
            System.out.println("Clinic | " + clinicName + " | removed successfully.");
        } else {
            System.out.println("Clinic not found.");
        }
    }

    private void removeDoctorFromClinic() {
        System.out.println("Enter the full name of the doctor to remove from a clinic:");
        String fullName = input.nextLine();

        Hospital doctor = findDoctorByName(fullName);
        if (doctor == null) {
            System.out.println("Doctor not found or invalid role!");
            return;
        }

        if (doctor.getClinicName() == null) {
            System.out.println("Doctor " + doctor.getFullName() + " is not assigned to any clinic.");
            return;
        }

        System.out.println("Doctor " + doctor.getFullName() + " is currently assigned to clinic: " + doctor.getClinicName());
        System.out.println("Are you sure you want to remove this doctor from the clinic? (yes/no)");
        String confirmation = input.nextLine();

        if (confirmation.equalsIgnoreCase("yes")) {
            doctor.setClinicName(null);
            System.out.println("Doctor " + doctor.getFullName() + " has been successfully removed from the clinic.");
        } else {
            System.out.println("Operation cancelled.");
        }
    }

    private void searchUser() {
        System.out.println("Enter the National Code or Full Name of the user to search:");
        String query = input.nextLine();
        for (int i = 0; i < accounts.size(); i++) {
            Hospital account = accounts.get(i);
            if (account.getFullName().equalsIgnoreCase(query) || account.getNationalCode().equals(query)) {
                System.out.println("User found:");
                System.out.println(account);
                return;
            }
        }
        System.out.println("User not found.");
    }

    private void ViewEditAccount(Hospital loggedinAccount) {

        while (true) {
            System.out.println("Name: " + loggedinAccount.getFullName() + " | Age: " + loggedinAccount.getAge() + " | National Code: " + loggedinAccount.getNationalCode());
            System.out.println("1. Change Password\n2. Return to menu");
            int choice = getChoice(1, 4);
            switch (choice) {
                case 1:
                    System.out.println("Enter your new Password (including at least a letter and a number):");
                    String newPassword = input.nextLine();
                    if (Pattern.compile(".*[a-zA-Z].*[0-9].*").matcher(newPassword).matches()) {
                        loggedinAccount.setPassword(newPassword);
                        System.out.println("Password updated successfully!");
                    } else {
                        System.out.println("Invalid Password format.");
                    }
                    break;
                case 2:
                    return;
            }
            saveAccounts();
        }
    }

    private boolean DeleteAccount(Hospital loggedinAccount) {

        while (true) {
            System.out.println("Enter your Password to Delete Account (Enter b to return): ");
            String Password = input.nextLine();
            if (Password.equalsIgnoreCase("b"))
                return false;
            else if (loggedinAccount.checkPassword(Password)) {
                System.out.println("your Account has been successfully deleted. you will be redirected to Create account Menu");
                new File(" Log.txt").delete();
                accounts.remove(loggedinAccount);
                saveAccounts();
                return true;
            } else {
                System.out.println("Wrong password.");
                System.out.println("-------------------");
            }
        }
    }

    private int getChoice(int min, int max) {
        int choice;
        while (true) {
            try {
                String Choice = input.nextLine();
                if (Choice.equalsIgnoreCase("b"))
                    return -1;
                choice = Integer.parseInt(Choice);
                if (!(choice >= min && choice <= max)) {
                    System.out.println("Error, input must be between " + min + " and " + max);
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Error, Enter a valid number.");
                System.out.println("-------------------");
            }
        }
        return choice;
    }

    private void saveAccounts() {
        try {
            File File = new File("Hospital.txt");
            Gson gson = new Gson();
            FileWriter fileWriter = new FileWriter(File);
            if (!File.exists())
                File.createNewFile();

            for (int i = 0; i < accounts.size(); i++) {
                fileWriter.write(gson.toJson(accounts.get(i)));
                if (i < accounts.size() - 1) {
                    fileWriter.write("\n");
                }
            }
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("IOException, " + e.getMessage());
        }
    }

    private void loadAccounts() {
        try {
            File File = new File("Hospital.txt");
            Gson gson = new Gson();

            if (File.exists()) {
                Scanner fileReader = new Scanner(File);
                accounts = new MyLinkedList<>();
                while (fileReader.hasNextLine()) {
                    accounts.add(gson.fromJson(fileReader.nextLine(), Hospital.class));
                }
                fileReader.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("IOException, " + e.getMessage());
        }
    }

}