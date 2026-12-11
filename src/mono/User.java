package mono;
import java.io.Serializable;

public class User implements Serializable {
   private static final long serialVersionUID = 1L;
    private String id;
    private String name;
    private String email;
    private int gamesPlayed;
    private int wins;

    public User(String id, String name, String email) { //when creating new user from main
        this.id = id;
        this.name = name;
        this.email = email;
        this.gamesPlayed = 0;
        this.wins = 0;
    }

    public User(String id, String name, String email, int gamesPlayed, int wins) { //da when getting user from file
        this.id = id;
        this.name = name;
        this.email = email;
        this.gamesPlayed = gamesPlayed;
        this.wins = wins;
    }

//return user info formatted into csv
    public String toCsv() {
        return id + "," + name + "," + email + "," + gamesPlayed + "," + wins;
    }

    public static User fromCsv(String csvLine) { //static method that takes strinig and converts it to user obj
        String[] parts = csvLine.split(","); //everytime there is a , it puts it into a seprate place in the array
        if (parts.length < 5) { //if less than 5 that means something is corrupted or null
            return null;
        }

        
        //calls the user constructor to create a new user object containg everything
        return new User(
            parts[0].trim(),
            parts[1].trim(),
            parts[2].trim(),
            Integer.parseInt(parts[3].trim()),
            Integer.parseInt(parts[4].trim())
        );
    }
    
    
    public void incrementGamesPlayed(){ gamesPlayed++;}
    public void incrementWins() {wins++;}
    
    //setters w getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public int getGamesPlayed() { return gamesPlayed; }
    public int getWins() { return wins; }
    
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    
}
