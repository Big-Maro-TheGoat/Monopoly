package mono;

import java.util.List;
import java.util.ArrayList;

   //mestane ali y3ml 7agto.... uncommented!


public class Player {
    private String name;
    private int position;
    private double balance;
    private boolean inJail;
    private User userProfile;
    private int jailTurns;
    private boolean bankrupt;
    private List<PropertyTile> ownedProperties;
    
            
    public Player(User userProfile) { //constructor converting from user to player obj and initlizes the player
       this.userProfile=userProfile;
       this.name=userProfile.getName();
       this.balance=1500.0;
       this.inJail=false;
       this.position=0;
       this.jailTurns=0;
       this.bankrupt=false;
       this.ownedProperties= new ArrayList<>();
    }

    public void move(int steps) { //steps comes from gameengine which comes from dice roll moves player and checks if they passed go
        
        if (  (this.position+steps)>=40  ) updateBalance(200.0);
         this.position = (this.position+steps)%40;
    }
    
    public void updateBalance(double amount) { //updates balance from any transaction
       this.balance += amount;
    }

    public void addProperty(PropertyTile tile){
        if(tile!=null&& !ownedProperties.contains(tile) ) ownedProperties.add(tile);
    }

    public void removeProperty(PropertyTile tile){
        ownedProperties.remove(tile);
    }
    
//getters and setters
    
    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }

    public double getBalance() {
        return balance;
    }

    public boolean isInJail() {
        return inJail;
    }

    public void setInJail(boolean inJail) {
        this.inJail = inJail;
    }

    public User getUserProfile() {
        return userProfile;
    }
    
    public void setPosition(int position){
        this.position=position;
    }
    
    public boolean isBankrupt() {
        return this.bankrupt;
    }

    public void declareBankrupt() { 
        this.bankrupt = true;
        for (PropertyTile tile : ownedProperties) {
            tile.setOwner(null);
        }
        ownedProperties.clear();
    }
    
    public int getJailTurns(){
        return this.jailTurns;
    }
    
    public void setJailTurns(int jailTurns){
        this.jailTurns=jailTurns;
    }
    
    public List<PropertyTile> getOwnedProperties(){
        return ownedProperties;
    }
    
}