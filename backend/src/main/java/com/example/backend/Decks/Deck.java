package com.example.backend.Decks;

public class Deck {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name="deckID")
    private long deckID;

    @Column(name="deckname")
    private String deck;
    
}
