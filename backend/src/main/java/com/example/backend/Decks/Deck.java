package com.example.backend.Decks;

import jakarta.persistence.*;

@Entity
public class Deck {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name="deckID")
    private long deckID;

    @Column(name="deckname")
    private String deckname;

    protected Deck () {}

    public Deck (String deckname){
        this.deckname = deckname;
    }

     public long getDeckID() {
        return deckID;
     }

     public void setDeckID(long deckID) {
        this.deckID = deckID;
     }

     public String getDeckname() {
        return deckname;
     }

     public void setDeckname(String deckname) {
        this.deckname = deckname;
     }
}
