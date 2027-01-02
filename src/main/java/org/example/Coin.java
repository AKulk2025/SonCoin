package org.example;

public class Coin {
    private String owner;
    private long worth;

    public Coin(String owner, long worth) {
        this.owner = owner;
        this.worth = worth;
    }

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public long getWorth() {
        return worth;
    }

    public void setWorth(long worth) {
        this.worth = worth;
    }
}
