package com.example.backend.Decks;


import com.example.backend.karten.Karte;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Deck {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Deck ID")
    private Long id;

    @Column(nullable = false, name = "Deckname")
    private String name;

    @ManyToMany
    @JoinTable(
            name = "deck_karte",
            joinColumns = @JoinColumn(name = "deck_id"),
            inverseJoinColumns = @JoinColumn(name = "karte_id")
    )
    //@JoinColumn(name = "deck_id")
    private List<Karte> deck = new ArrayList<>();

    @JoinColumn(name = "benutzer_id", nullable = false)
    private Long benutzerID;

    public Deck() {
        deck = new ArrayList<>(); // Initialisierung mit leerer Liste
    }

    public Deck(String name, Long benutzerID) {
        this(); // Aufruf des leeren Konstruktors zur Initialisierung der Liste
        this.name = name;
        this.benutzerID = benutzerID;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Karte> getKarten() {
        return deck;
    }

    public Long getBenutzerID() {
        return benutzerID;
    }

    public void setBenutzerID(Long benutzerID) {
        this.benutzerID = benutzerID;
    }


    /*
    * Diese Methode wird für den KarteService benötigt,
    * um bei der Löschung eines Kartentyps den entsprechenden
    * Kartentyp aus allen Decks anhand seiner Karten-ID auszufiltern.
    * */
    public void setKarten(List<Karte> karten) {
        this.deck = karten;
    }

}





