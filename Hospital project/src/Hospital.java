import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class Hospital {

    private MyLinkedList<String> AccountLog = new MyLinkedList<>();
    private static MyLinkedList<String> clinics = new MyLinkedList<>();
    private MyQueue<Hospital> emergencyQueue = new MyQueue<>();
    private MyStack<String> prescriptions = new MyStack<>();
    private static MyLinkedList<Hospital> accounts = new MyLinkedList<>();
    private MyQueue<Hospital> patientsQueue = new MyQueue<>();
    private String FullName;
    private String NationalCode;
    private String Age;
    private String Role;
    private String Password;
    private int triageCode;
    private String clinicName;

    public Hospital(String FullName, String NationalCode, String Age, String Role, String Password) {
        this.FullName = FullName;
        this.NationalCode = NationalCode;
        this.Age = Age;
        this.Role = Role;
        this.Password = Password;
        Hospital.accounts = this.accounts;
    }

    public static String[] getClinics() {
        return null;
    }

    public void printAccountLog() {
        for (int i = 0; i < AccountLog.size(); i++) {
            System.out.println(AccountLog.get(i));
        }
    }

    public MyLinkedList<String> getAccountLog() {
        return AccountLog;
    }

    public void addAccountLog(String date, String log) {
        AccountLog.add(date + " | " + FullName + " | " + log);
        saveAccountLogInFile();
    }

    public void saveAccountLogInFile() {
        try {
            File Account = new File(" Log.txt");
            FileWriter fileWriter = new FileWriter(Account);
            if (!Account.exists()) {
                Account.createNewFile();
            }
            for (int i = 0; i < AccountLog.size(); i++) {
                fileWriter.write(AccountLog.get(i));
                if (i < AccountLog.size() - 1) {
                    fileWriter.write("\n");
                }
            }
            fileWriter.close();
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("IOException, " + e.getMessage());
        }
    }

    public String getFullName() {
        return FullName;
    }

    public String getNationalCode() {
        return NationalCode;
    }

    public String getAge() {
        return Age;
    }

    public String getRole() {
        return Role;
    }

    public static boolean removeClinic(String clinicName) {
        for (int i = 0; i < clinics.size(); i++) {
            if (clinics.get(i).equals(clinicName)) {
                clinics.remove(clinicName);
                return true;
            }
        }
        return false;
    }

    public static void addClinic(String clinicName) {
        clinics.add(clinicName);
    }

    public static void listClinics() {
        for (int i = 0; i < clinics.size(); i++) {
            System.out.println("- " + clinics.get(i));
        }
    }

    public static boolean findClinic(String clinicName) {
        return clinics.contains(clinicName);
    }

    public String getClinicName() {
        return clinicName;
    }

    public void setClinicName(String clinicName) {
        this.clinicName = clinicName;
    }

    public String getPassword() {
        return Password;
    }

    public boolean checkPassword(String Password) {
        return this.Password.hashCode() == Password.hashCode();
    }

    public void setPassword(String newPassword) {
        this.Password = newPassword;
    }

    public void setPrescriptions(MyStack<String> prescriptions) {
        this.prescriptions = prescriptions;
    }

    public MyStack<String> getPrescriptions() {
        return prescriptions;
    }

    public void setTriageCode(int triageCode) {
        this.triageCode = triageCode;
    }

    public int getTriageCode() {
        return this.triageCode;
    }

    public void addToQueue(Hospital patient) {
        patientsQueue.enqueue(patient);
    }

    public boolean removeFromQueue(Hospital patient) {
        MyQueue<Hospital> tempQueue = new MyQueue<>();
        boolean found = false;

        while (!patientsQueue.isEmpty()) {
            Hospital current = patientsQueue.dequeue();
            if (current.equals(patient)) {
                found = true;
                continue;
            }
            tempQueue.enqueue(current);
        }
        patientsQueue = tempQueue;
        return found;
    }

    public Hospital nextPatient() {
        return patientsQueue.dequeue();
    }

    public boolean isQueueEmpty() {
        return patientsQueue.isEmpty();
    }

    public void addEmergencyPatient(Hospital patient) {
        emergencyQueue.enqueue(patient);
    }

    public Hospital nextEmergencyPatient() {
        return emergencyQueue.dequeue();
    }

    public boolean isEmergencyQueueEmpty() {
        return emergencyQueue.isEmpty();
    }

    @Override
    public String toString() {
        return "Name: " + FullName + " | National Code: " + NationalCode + "| Age:" + Age + " | Role: " + Role;
    }
}
