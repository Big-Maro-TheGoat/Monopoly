package mono;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

public class UserManager {

    private ArrayList<User> users;
    private final String filename;

    public UserManager() {
        this("users.dat");
    }

    public UserManager(String filename) {
        this.filename = filename;
        this.users = loadUsersFromFile();
    }

    @SuppressWarnings("unchecked")
    private ArrayList<User> loadUsersFromFile() {
        File file = new File(filename);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (ArrayList<User>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading users from binary file: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private void saveUsersToFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(users);
        }
    }

    public User findUserById(String id) {
        for (User u : this.users) {
            if (u.getId().equalsIgnoreCase(id)) {
                return u;
            }
        }
        return null;
    }

    public User login(String id, String email) {
        if (id == null || email == null) {
            return null;
        }
        User user = findUserById(id.trim());
        if (user != null && user.getEmail().equalsIgnoreCase(email.trim())) {
            return user;
        }
        return null;
    }

    public boolean addUser(User user) {
        if (findUserById(user.getId()) != null) {
            return false; // User already exists
        }

        users.add(user);
        try {
            saveUsersToFile();
            return true;
        } catch (IOException e) {
            System.out.println("Error saving user: " + e.getMessage());
            users.remove(user);
            return false;
        }
    }

    public boolean deleteUser(String id) {
        User user = findUserById(id);
        if (user == null) {
            return false;
        }

        users.remove(user);
        try {
            saveUsersToFile();
            return true;
        } catch (IOException e) {
            System.out.println("Error deleting user from file: " + e.getMessage());
            users.add(user);
            return false;
        }
    }

    public boolean editUser(String id, String newName, String newEmail) {
        User user = findUserById(id);
        if (user == null) {
            return false;
        }

        String oldName = user.getName();
        String oldEmail = user.getEmail();

        if (newName != null && !newName.trim().isEmpty()) {
            user.setName(newName);
        }
        if (newEmail != null && !newEmail.trim().isEmpty()) {
            user.setEmail(newEmail);
        }

        try {
            saveUsersToFile();
            return true;
        } catch (IOException e) {
            System.out.println("Error updating user file: " + e.getMessage());
            user.setName(oldName);
            user.setEmail(oldEmail);
            return false;
        }
    }

    public void listUsers() {
        if (users.isEmpty()) {
            System.out.println("No users found.");
            return;
        }
        for (User u : users) {
            System.out.println("ID: " + u.getId() + " | Name: " + u.getName()
                    + " | Email: " + u.getEmail() + " | Games: " + u.getGamesPlayed()
                    + " | Wins: " + u.getWins());
        }
    }

    public ArrayList<User> getUsers() {
        return users;
    }

    public void recordMatchResult(Player winner, List<Player> allPlayers) {
        for (Player i : allPlayers) {
            if (i.getUserProfile() != null) {
                i.getUserProfile().incrementGamesPlayed();
            }
        }

        if (winner != null && winner.getUserProfile() != null) {
            winner.getUserProfile().incrementWins();
        }

        try {
            saveUsersToFile();
        } catch (IOException ex) {
            System.out.println("Error saving match stats: " + ex.getMessage());
        }
    }
}