package mono;



import java.util.Scanner;

public class Main {

    private static void displayMenu() {
        System.out.println("=== USER MANAGEMENT SYSTEM ===");
        System.out.println("1. Add User");
        System.out.println("2. Edit User");
        System.out.println("3. Delete User");
        System.out.println("4. List All Users");
        System.out.println("5. Exit");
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

                default:
                    System.out.println("Invalid option. Please try again.");
            }
            System.out.println();
        }
        s.close();
    }
}
