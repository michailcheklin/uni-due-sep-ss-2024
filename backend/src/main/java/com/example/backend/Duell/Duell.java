package com.example.backend.Duell;

import com.example.backend.karten.Karte;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Transactional
@Entity
public class Duell {
    private static final int MAX_CARDS_ON_FIELD = 5;
    private static final int MAX_TURN_TIME = 120; // in Sekunden
    private static final int WARNING_TIME = 10; // in Sekunden

    public static final int SCHLUESSEL_GEWINNSTATUS = 0;
    public static final int SCHLUESSEL_SEP_COIN_BELOHNUNG = 1;
    public static final int SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG = 2;
    public static final int SCHLUESSEL_SCHADEN_VERURSACHT = 3;
    public static final int SCHLUESSEL_LEGENDAERE_KARTEN_GESPIELT = 4;
    public static final int SCHLUESSEL_SELTENE_KARTEN_GESPIELT = 5;
    public static final int SCHLUESSEL_NORMALE_KARTEN_GESPIELT = 6;
    public static final int SCHLUESSEL_LEGENDAERE_KARTEN_GEOPFERT = 7;
    public static final int SCHLUESSEL_SELTENE_KARTEN_GEOPFERT = 8;
    public static final int SCHLUESSEL_NORMALE_KARTEN_GEOPFERT = 9;

    public static final int GEWINNSTATUS_GEWONNEN = 1;
    public static final int GEWINNSTATUS_VERLOREN = 0;
    public static final int GEWINNSTATUS_AUFGEGEBEN = -1;

    public static final int FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG = 100;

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

    @ManyToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinTable(name = "duell_benutzeraspielfeld",
            joinColumns = @JoinColumn(name = "duell_id"),
            inverseJoinColumns = @JoinColumn(name = "karte_id"))
    private List<Karte> benutzerASpielfeld = new ArrayList<>();

    @ManyToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinTable(name = "duell_benutzerbspielfeld",
            joinColumns = @JoinColumn(name = "duell_id"),
            inverseJoinColumns = @JoinColumn(name = "karte_id"))
    private List<Karte> benutzerBSpielfeld = new ArrayList<>();

    @ManyToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinTable(name = "duell_benutzerahand",
            joinColumns = @JoinColumn(name = "duell_id"),
            inverseJoinColumns = @JoinColumn(name = "karte_id"))
    private List<Karte> benutzerAHand = new ArrayList<>();

    @ManyToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinTable(name = "duell_benutzerbhand",
            joinColumns = @JoinColumn(name = "duell_id"),
            inverseJoinColumns = @JoinColumn(name = "karte_id"))
    private List<Karte> benutzerBHand = new ArrayList<>();

    @Getter
    @Setter
    @ManyToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinTable(name = "duell_benutzeradeck",
            joinColumns = @JoinColumn(name = "duell_id"),
            inverseJoinColumns = @JoinColumn(name = "karte_id"))
    private List<Karte> benutzerADeck = new ArrayList<>();

    @Getter
    @Setter
    @ManyToMany(cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinTable(name = "duell_benutzerbdeck",
            joinColumns = @JoinColumn(name = "duell_id"),
            inverseJoinColumns = @JoinColumn(name = "karte_id"))
    private List<Karte> benutzerBDeck = new ArrayList<>();

    @Setter
    @Getter
    @ElementCollection(fetch = FetchType.EAGER)
    private List<Integer> duellstatistikBenutzerA;

    @Setter
    @Getter
    @ElementCollection(fetch = FetchType.EAGER)
    private List<Integer> duellstatistikBenutzerB;


    protected Duell() {
    }

    public Duell(long userIdA, long userIdB) {
        this.benutzerA = userIdA;
        this.benutzerB = userIdB;
        this.lifePointsA = 50.00;
        this.lifePointsB = 50.00;
        this.isRunning = true;

        /*
        * Die Duellstatistiken werden im Duell gespeichert nach Abwägung verschiedener Lösungen:
        * A - Duellstatistikobjekt mit Variablen für jeden Statistikparameter
        *       Problem: viel zu viele Variablennamen
        * B - Alle Duellstatistikparameter als eine Int-Liste speichern, wobei der Gewinnstatus als Zahl
        *       wie beim Schach (1-0 wenn A gewonnen hat) ausgedrückt wird
        *       Problem: Komplexere Berechnung zur Zuordnung, was zu Benutzer A und was zu Benutzer B gehört
        *
        * Entscheidung für Speicherung der Statistiken pro beteiligten Benutzer (Mittellösung aus A und B)
        * Da hier immer 2 Benutzer an einem Duell beteiligt sind, ist kein 2D-Int-Array nötig
        *
        * Indexe zu Statistikparameter
        * 0 - Gewinnstatus (gewonnen/verloren)
        * 1 - Erhaltene SEP-Coins
        * 2 - Erhaltene Leaderboardpunkte
        * 3 - Schaden verursacht
        * 4 - Legendäre Karten gespielt
        * 5 - Seltene Karten gespielt
        * 6 - Normale Karten gespielt
        * 7 - Legendäre Karten geopfert
        * 8 - Seltene Karten geopfert
        * 9 - Normale Karten geopfert
        *
        * */


        this.duellstatistikBenutzerA = new ArrayList<>();
        this.duellstatistikBenutzerB = new ArrayList<>();

        for(int i=0; i<10; i++){
            this.duellstatistikBenutzerA.add(0);
            this.duellstatistikBenutzerB.add(0);
        }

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