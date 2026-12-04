package mono;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static void displayMenu() {
        System.out.println("=== USER MANAGEMENT SYSTEM ===");
        System.out.println("1. Add User");
        System.out.println("2. Edit User");
        System.out.println("3. Delete User");
        System.out.println("4. List All Users");
        System.out.println("5. Exit");
        System.out.println("6. Test Backend Integration (Board + Engine)");
    }

    private static void runBackendTest() {
        System.out.println("\n--- STARTING BACKEND INTEGRATION TEST ---");

        Player p1 = new Player(new User("T1", "Marwan", "marwan@test.com"));
        Player p2 = new Player(new User("T2", "Ali", "ali@test.com"));
        List<Player> players = new ArrayList<>(Arrays.asList(p1, p2));

        // Passing null for UserManager so test matches do not overwrite users.csv
        GameEngine engine = new GameEngine(players, null);
        System.out.println("Init: " + engine.getLastMessage().trim());

        // 1. Turn-skip guard: endTurn() must block before rolling
        engine.endTurn();
        System.out.println("1. Turn Guard: " + engine.getLastMessage().trim());

        // 2. Property buying: place Marwan on Mediterranean Avenue (pos 1)
        p1.setPosition(1);
        System.out.println("2. Can Buy Pos 1: " + engine.canBuyCurrentProperty());
        engine.buyCurrentProperty();
        PropertyTile med = (PropertyTile) engine.getBoard().getTile(1);
        System.out.println("   Buy Result: " + engine.getLastMessage().trim()
                + " | Marwan Balance: $" + p1.getBalance()
                + " | Owned Count: " + p1.getOwnedProperties().size());

        // 3. Property trading: transfer Mediterranean Avenue from Marwan to Ali
        engine.tradeProperty(med, p1, p2);
        System.out.println("3. Trade Result: " + engine.getLastMessage().trim()
                + " | Marwan Props: " + p1.getOwnedProperties().size()
                + " | Ali Props: " + p2.getOwnedProperties().size());

        // 4. Dice roll + tile landing + passing turn to Ali
        while (!engine.hasRolled() && !engine.isGameOver()) {
            engine.rollAndMove();
            System.out.println("4. Marwan Roll: " + engine.getLastMessage().trim());
        }
        engine.endTurn();
        System.out.println("   Next Turn: " + engine.getLastMessage().trim());

        // 5. Bankruptcy + property release + winner detection
        p2.updateBalance(-3000);
        while (!engine.hasRolled() && !engine.isGameOver()) {
            engine.rollAndMove();
            System.out.println("5. Ali Roll (Bankruptcy): " + engine.getLastMessage().trim());
        }
        System.out.println("   Ali Bankrupt: " + p2.isBankrupt()
                + " | Med Still Owned: " + med.isOwned()
                + " | Game Over: " + engine.isGameOver()
                + " | Winner: " + (engine.getWinner() != null ? engine.getWinner().getName() : "None"));

        System.out.println("--- TEST COMPLETE ---\n");
    }

    public static void main(String[] args) {
        UserManager userManager = new UserManager();
        Scanner s = new Scanner(System.in);
        boolean running = true;

        while (running) {
            displayMenu();
            System.out.print("Choose an option: ");
            String choice = s.nextLine().trim();

            switch (choice) {
                case "1":
                    System.out.print("Enter User ID: ");
                    String id = s.nextLine().trim();
                    System.out.print("Enter Name: ");
                    String name = s.nextLine().trim();
                    System.out.print("Enter Email: ");
                    String email = s.nextLine().trim();
                    if (userManager.addUser(new User(id, name, email))) {
                        System.out.println("User added successfully.");
                    } else {
                        System.out.println("Error: User ID already exists or write failed.");
                    }
                    break;

                case "2":
                    System.out.print("Enter User ID to edit: ");
                    String editId = s.nextLine().trim();
                    System.out.print("Enter New Name: ");
                    String newName = s.nextLine().trim();
                    System.out.print("Enter New Email: ");
                    String newEmail = s.nextLine().trim();
                    if (userManager.editUser(editId, newName, newEmail)) {
                        System.out.println("User updated successfully.");
                    } else {
                        System.out.println("Error: User not found.");
                    }
                    break;

                case "3":
                    System.out.print("Enter User ID to delete: ");
                    String deleteId = s.nextLine().trim();
                    if (userManager.deleteUser(deleteId)) {
                        System.out.println("User deleted successfully.");
                    } else {
                        System.out.println("Error: User not found.");
                    }
                    break;

                case "4":
                    userManager.listUsers();
                    break;

                case "5":
                    System.out.println("Exiting application.");
                    running = false;
                    break;

                case "6":
                    runBackendTest();
                    break;

                default:
                    System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }
        s.close();
    }
}