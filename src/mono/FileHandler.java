package mono;

import java.io.*; //for i/o
import java.util.ArrayList;
import java.util.List; 

public class FileHandler {
    private String filePath; //this records the file path 

    public FileHandler(String filePath) {  //constructor to get the file path
        this.filePath = filePath;
    }

public void saveUsersToFile(List<User> users) throws IOException { //list of users and throws ioe to handle the exception later
    BufferedWriter writer = new BufferedWriter(new FileWriter(filePath)); // creates a stream with the actual filepath on the disk buffer is faster and more dynamic than standerd writer
    
    for (int i = 0; i < users.size(); i++) { //iterates over user size
        User u = users.get(i);  //gets user object at i
        writer.write(u.toCsv()); //converts the current user to csv format and writes into stream 
        writer.newLine();
    }
    writer.close();
}

public ArrayList<User> loadUsersFromFile() throws IOException {
    ArrayList<User> users = new ArrayList<>(); //createes new user list
    File file = new File(filePath); //carries the curr file path
    
    if (!file.exists()) { //if not exist then return empty list this is to avoid a crash
        return users;
    }

    BufferedReader reader = new BufferedReader(new FileReader(file));  //opens the file from the disk
    String line;

    while ((line = reader.readLine()) != null) { //reads the entirefile 
        
        if (!line.trim().isEmpty()) { //skips empty spaces
            User u = User.fromCsv(line); //converts from csv to normal obj
            if (u != null) { 
                users.add(u);//adds to list
            }
        }
    }

    reader.close();
    return users; //return the user list
}
}
