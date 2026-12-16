package service;
import model.Administrator;
import model.RepairWorker;
import model.Resident;
import model.User;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
public class UserManager {
    // HashMap: key = user id, value = the user. Login finds a user in one step.
    private final Map<String, User> users = new LinkedHashMap<>();
    // returns false if the ID already exists
    public boolean addUser(User user) {
        if (users.containsKey(user.getId())) {
            return false;
        }
        users.put(user.getId(), user);
        return true;
    }
    public User findById(String id) {
        return id == null ? null : users.get(id.trim());
    }
    public List<User> getAllUsers() {
        return new ArrayList<>(users.values());
    }
    public List<RepairWorker> getWorkers() {
        List<RepairWorker> result = new ArrayList<>();
        for (User u : users.values()) {
            if (u instanceof RepairWorker) {
                result.add((RepairWorker) u);
            }
        }
        return result;
    }
    // returns the user if ID and password are correct, otherwise null
    public User login(String id, String password) {
        User user = findById(id);
        if (user != null && user.checkPassword(password)) {
            return user;
        }
        return null;
    }
    // next free ID for a prefix, for example R003 or W002
    public String generateId(String prefix) {
        int max = 0;
        for (String id : users.keySet()) {
            if (id.startsWith(prefix)) {
                try {
                    max = Math.max(max, Integer.parseInt(id.substring(prefix.length())));
                } catch (NumberFormatException ignored) {
                    // an ID like "ADMIN" has no number: skip it
                }
            }
        }
        return prefix + String.format("%03d", max + 1);
    }
    private void checkBasics(String name, String phone, String password) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (phone == null || phone.trim().isEmpty()) {
            throw new IllegalArgumentException("Phone number is required");
        }
        if (password == null || password.length() < 4) {
            throw new IllegalArgumentException("Password must have at least 4 characters");
        }
    }
    public Resident registerResident(String name, String phone, String password, String address) {
        checkBasics(name, phone, password);
        if (address == null || address.trim().isEmpty()) {
            throw new IllegalArgumentException("Address is required");
        }
        Resident resident = new Resident(generateId("R"), name, phone, password, address);
        addUser(resident);
        return resident;
    }
    public RepairWorker registerWorker(String name, String phone, String password, String trade) {
        checkBasics(name, phone, password);
        if (trade == null || trade.trim().isEmpty()) {
            throw new IllegalArgumentException("Trade is required");
        }
        RepairWorker worker = new RepairWorker(generateId("W"), name, phone, password, trade);
        addUser(worker);
        return worker;
    }
    public Administrator registerAdministrator(String name, String phone, String password) {
        checkBasics(name, phone, password);
        Administrator admin = new Administrator(generateId("A"), name, phone, password);
        addUser(admin);
        return admin;
    }
}
