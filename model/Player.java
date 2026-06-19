package model;

public class Player {
    private String name;
    private boolean ready;

    public Player(String name){
        this.name = name;
        this.ready = false;
    }

    public String getName(){
        return name;
    }

    public boolean isReady(){
        return ready;
    }

    public void setReady(boolean ready){
        this.ready = ready;
    }
}
