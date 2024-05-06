package com.example.backend.Decks;

import jakarta.persistence.*;

@Entity
public class Deck {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name="deckID")
    private long deckID;

    @Column(name="deckname")
    private String deck;
    
}
