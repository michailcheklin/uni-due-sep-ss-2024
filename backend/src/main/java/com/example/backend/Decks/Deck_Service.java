package com.example.backend.Decks;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import com.example.backend.karten.Karte;
import com.example.backend.karten.KarteService;

@Service
public class Deck_Service {

    @Autowired
    private Deck_Repository deckRepository;

    @Autowired
    private KarteService karteService;


    public Deck erstelleDeck(String name, long userId) {
        Deck deck = new Deck();
        deck.setBenutzerID(userId);
        deck.setName(name);

        return deckRepository.save(deck);
    }

    public List<Deck> userDecks(long userId) {
        List<Deck> userDecks = deckRepository.findByBenutzerID(userId);
        if (userDecks.isEmpty()) {
            System.out.println("Kein Deck gefunden");
            throw new RuntimeException("Kein Deck gefunden");
        }
        return userDecks;
    }


    public Deck findeDeckById(long id) {
        return deckRepository.findById(id)
              .orElseThrow(() -> new RuntimeException("Deck nicht gefunden"));
    }

    public void fuegeKarteZuDeckHinzu(long deckId, long kartenId) {
        try {
            // Finden des Decks mit Optional-Behandlung
            Optional<Deck> optionalDeck = deckRepository.findById(deckId);
            if (!optionalDeck.isPresent()) {
                System.out.println("Deck nicht gefunden");
                throw new IllegalArgumentException("Deck nicht gefunden");
            }
            Deck deck = optionalDeck.get();

            // Finden der Karte mit null-Prüfung
            Karte karte = karteService.findKarteByID(kartenId);
            if (karte == null) {
                System.out.println("Karte nicht gefunden");
                throw new IllegalArgumentException("Karte nicht gefunden");
            }

            // Prüfung der Kartenzahl im Deck
            if (deck.getKarten().size() >= 30) {
                System.out.println("Deck darf nicht mehr als 30 Karten haben");
                throw new IllegalArgumentException("Deck darf nicht mehr als 30 Karten haben");
            }

            // Füge Karte hinzu
            System.out.println("Füge Karte zum Deck hinzu");
            deck.getKarten().add(karte);
            deckRepository.save(deck);
        } catch (IllegalArgumentException e) {
            System.out.println("IllegalArgumentException: " + e.getMessage());
            throw e; // Weitergeben der spezifischen IllegalArgumentException
        } catch (Exception e) {
            System.out.println("Allgemeine Ausnahme: " + e.getMessage());
            throw new IllegalArgumentException("Fehler beim Hinzufügen der Karte zum Deck");
        }
    }

    public void entferneKarteAusDeck(Deck deck, long karteId) {
        deck.getKarten().removeIf(karte -> karte.getKarteID() == karteId);
        deckRepository.save(deck);
    }

    public void loescheDeck(long id) {
            Optional<Deck> optionalDeck = deckRepository.findById(id);
            if (optionalDeck.isPresent()) {
                Deck deck = optionalDeck.get();
                deckRepository.delete(deck);
                System.out.println("Deck wurde erfolgreich gelöscht");
            }
            else {
                throw new RuntimeException("Deck nicht gefunden");
            }
    }
}

