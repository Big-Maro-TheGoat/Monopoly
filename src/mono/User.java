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
    
    @Override
    
    public String toString(){
        return name;
    }
   
}
