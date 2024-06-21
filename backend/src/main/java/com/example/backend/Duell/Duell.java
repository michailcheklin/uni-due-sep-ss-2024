package com.example.backend.Duell;

import com.example.backend.karten.Karte;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
public class Duell {
    private static final int MAX_CARDS_ON_FIELD = 5;
    private static final int MAX_TURN_TIME = 120; // in Sekunden
    private static final int WARNING_TIME = 10; // in Sekunden

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long duellId;

    private Long benutzerA;
    private Long benutzerB;
    private Long winner;
    private Long loser;
    private double lifePointsA;
    private double lifePointsB;
    private boolean isRunning;

    private int turn = 0; // 0 für Spieler A, 1 für Spieler B

    @OneToMany(fetch = FetchType.EAGER)
    private List<Karte> benutzerASpielfeld = new ArrayList<>();
    @OneToMany(fetch = FetchType.EAGER)
    private List<Karte> benutzerBSpielfeld = new ArrayList<>();
    @OneToMany(fetch = FetchType.EAGER)
    private List<Karte> benutzerAHand = new ArrayList<>();
    @OneToMany(fetch = FetchType.EAGER)
    private List<Karte> benutzerBHand = new ArrayList<>();
    @Getter
    @Setter
    @OneToMany(fetch = FetchType.EAGER)
    private List<Karte> benutzerADeck = new ArrayList<>();
    @Getter
    @Setter
    @OneToMany(fetch = FetchType.EAGER)
    private List<Karte> benutzerBDeck = new ArrayList<>();


    protected Duell() {
    }

    public Duell(long userIdA, long userIdB) {
        this.benutzerA = userIdA;
        this.benutzerB = userIdB;
        this.lifePointsA = 50.00;
        this.lifePointsB = 50.00;
        this.isRunning = true;
    }

    public Long getDuellId() {
        return duellId;
    }

    public void setDuellId(Long duellId) {
        this.duellId = duellId;
    }

    public long getBenutzerA() {
        return benutzerA;
    }

    public void setBenutzerA(long benutzerA) {
        this.benutzerA = benutzerA;
    }

    public long getBenutzerB() {
        return benutzerB;
    }

    public void setBenutzerB(long benutzerB) {
        this.benutzerB = benutzerB;
    }

    public double getLifePointsA() {
        return lifePointsA;
    }

    public void setLifePointsA(double lifePointsA) {
        this.lifePointsA = lifePointsA;
    }

    public double getLifePointsB() {
        return lifePointsB;
    }

    public void setLifePointsB(double lifePointsB) {
        this.lifePointsB = lifePointsB;
    }

    public boolean isRunning() {
        return isRunning;
    }

    public void setRunning(boolean running) {
        isRunning = running;
    }

    public int getTurn() {
        return turn;
    }

    public void setTurn(int turn) {
        this.turn = turn;
    }

    public List<Karte> getBenutzerASpielfeld() {
        return benutzerASpielfeld;
    }

    public void setBenutzerASpielfeld(List<Karte> benutzerASpielfeld) {
        this.benutzerASpielfeld = benutzerASpielfeld;
    }

    public List<Karte> getBenutzerBSpielfeld() {
        return benutzerBSpielfeld;
    }

    public void setBenutzerBSpielfeld(List<Karte> benutzerBSpielfeld) {
        this.benutzerBSpielfeld = benutzerBSpielfeld;
    }

    public List<Karte> getBenutzerAHand() {
        return benutzerAHand;
    }

    public void setBenutzerAHand(List<Karte> benutzerAHand) {
        this.benutzerAHand = benutzerAHand;
    }

    public List<Karte> getBenutzerBHand() {
        return benutzerBHand;
    }

    public void setBenutzerBHand(List<Karte> benutzerBHand) {
        this.benutzerBHand = benutzerBHand;
    }

    public Long getWinner() {
        return this.winner;
    }

    public void setWinner(Long winnerID) {
        this.winner = winnerID;
    }

    public Long getLoser() {
        return this.loser;
    }

    public void setLoser(Long loserID) {
        this.loser = loserID;
    }
}