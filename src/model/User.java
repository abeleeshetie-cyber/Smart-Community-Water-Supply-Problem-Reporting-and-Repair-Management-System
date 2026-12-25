package model;

public abstract class User implements Notifiable {
    private final String id;
    private final String name;
    private final String phoneNumber;
    private String passwordHash;

    public User(String id, String name, String phoneNumber, String password) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID is required");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Password is required");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.phoneNumber = phoneNumber == null ? "" : phoneNumber.trim();
        this.passwordHash = PasswordUtil.hash(password);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhoneNumber() { return phoneNumber; }

    // Returns the stored (hashed) password. The database layer saves this value.
    public String getPassword() { return passwordHash; }

    // Used only by the database layer when it loads a saved user.
    public void restorePasswordHash(String hash) {
        this.passwordHash = hash;
    }

    public boolean checkPassword(String input) {
        return input != null && passwordHash.equals(PasswordUtil.hash(input));
    }

    // Returns false if the old password is wrong. The new password is stored as a hash.
    public boolean changePassword(String oldPassword, String newPassword) {
        if (!checkPassword(oldPassword)) {
            return false;
        }
        if (newPassword == null || newPassword.length() < 4) {
            throw new IllegalArgumentException("The new password must have at least 4 characters");
        }
        this.passwordHash = PasswordUtil.hash(newPassword);
        return true;
    }

    @Override
    public void notifyUser(String message) {
        System.out.println("Notification for " + name + ": " + message);
    }

    // RESIDENT, ADMIN or WORKER (saved in the database)
    public abstract String getRole();

    // Each role writes its own menu (polymorphism)
    public abstract void showMenu();
}
