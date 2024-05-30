package com.example.backend.Duell;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Duell {
    private static final int MAX_CARDS_ON_FIELD = 5;
    private static final int MAX_TURN_TIME = 120; // in Sekunden
    private static final int WARNING_TIME = 10; // in Sekunden

    @Getter
    @Id
    @GeneratedValue
    private Long duellId;

    private long benutzerA;
    private long benutzerB;
    private int lifePointsA;
    private int lifePointsB;
    private boolean isRunning;

    protected Duell() {
    }

    public Duell(long userIdA, long userIdB) {
        this.benutzerA = userIdA;
        this.benutzerB = userIdB;
        this.lifePointsA = 50;
        this.lifePointsB = 50;
        this.isRunning = true;
    }


    public boolean isRunning() {
        return isRunning;
    }

    public void setRunning(boolean running) {
        isRunning = running;
    }

}

