package mono;

import java.io.IOException;
import java.util.ArrayList;

public class UserManager {

    private ArrayList<user> users;
    private FileHandler fileHandler;    

    public UserManager() {
        this.fileHandler = new FileHandler("users.csv");
        try {
            this.users = fileHandler.loadUsersFromFile();
        } catch (IOException e) {
            System.out.println("Error loading users from file: " + e.getMessage());
            this.users = new ArrayList<>(); //empty list if fails
        }
    }

    public user findUserById(String id) {
        for (user u : this.users) {
            if (u.getId().equalsIgnoreCase(id)) {
                return u;
            }
        }
        return null;
    }

    public boolean addUser(user user) {
        if (findUserById(user.getId()) != null) {
            return false; // User already exists
        }

        users.add(user);
        try {
            fileHandler.saveUsersToFile(users);
            return true;
        } catch (IOException e) {
            System.out.println("Error saving user: " + e.getMessage());
            users.remove(user); 
            return false;
        }
    }

    public boolean deleteUser(String id) {
        user user = findUserById(id);
        if (user == null) {
            return false;
        }

        users.remove(user);
        try {
            fileHandler.saveUsersToFile(users);
            return true;
        } catch (IOException e) {
            System.out.println("Error deleting user from file: " + e.getMessage());
            users.add(user); 
            return false;
        }
    }

    public boolean editUser(String id, String newName, String newEmail) {
        user user = findUserById(id);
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
            fileHandler.saveUsersToFile(users);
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
        for (user u : users) {
            System.out.println("ID: " + u.getId() + " | Name: " + u.getName()
                    + " | Email: " + u.getEmail() + " | Games: " + u.getGamesPlayed()
                    + " | Wins: " + u.getWins());
        }
    }
}
