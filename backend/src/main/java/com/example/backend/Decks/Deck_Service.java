package com.example.backend.Decks;


import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import java.util.List;


@Service
public class Deck_Service {

    @Autowired
    private final Deck_Repository deckRepository;

    public Deck_Service(Deck_Repository deckRepository) {
        this.deckRepository = deckRepository;}


}
