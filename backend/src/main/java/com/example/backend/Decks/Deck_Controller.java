package com.example.backend.Decks;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.DeleteMapping;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/decks")
@CrossOrigin(origins = "http://localhost:4200")
public class Deck_Controller {
    @Autowired
    private Deck_Service deckService;

    @PostMapping(path = "/erstellen/{userId}", produces = "application/json", consumes = "application/json")
    public ResponseEntity<Deck> erstelleDeck(@RequestBody Map<String, String> jsonbody, @PathVariable("userId") long userId) {
        String name = jsonbody.get("name");
        if( name != null) {
            Deck erstelltesDeck = deckService.erstelleDeck(name, userId);
            return ResponseEntity.status(HttpStatus.CREATED).body(erstelltesDeck);
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }



    @GetMapping(path = "/UserDecks/{userId}", produces = "application/json")
    public ResponseEntity<List<Deck>> userDecks(@PathVariable("userId") long userId) {
        try {
            List<Deck> userDecks = deckService.userDecks(userId);
            return ResponseEntity.status(HttpStatus.OK).body(userDecks);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }


    @GetMapping(path = "/finde/{deckId}", produces = "application/json")
    public ResponseEntity<Deck> findeDeckById(@PathVariable("deckId") long id) {
        try {
            Deck deck = deckService.findeDeckById(id);
            System.out.println("Das Deck" + deck.getName() + " wurde gefunden");
            return ResponseEntity.ok(deck);
        } catch (Exception e) {
            Deck deck2 = new Deck();
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(deck2);
        }
    }


    @PostMapping(path = "/hinzufuegen/{deckId}/{kartenId}", produces = "application/json")
    public ResponseEntity<?> fuegeKarteZuDeckHinzu(@PathVariable("deckId") long deckId, @PathVariable("kartenId") long karteId) {
        try {
            deckService.fuegeKarteZuDeckHinzu(deckId, karteId);
            System.out.println("Karte erfolgreich hinzugefügt");
                return ResponseEntity.ok().build();
        } catch (IllegalArgumentException e) {
            System.out.println("Fehler im Controller: " + e.getMessage());
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @DeleteMapping(path = "/entfernen/{deckId}/{kartenId}", produces = "application/json")
    public ResponseEntity<?> entferneKarteAusDeck(@PathVariable("deckId") long deckId, @PathVariable("kartenId") long kartenId) {
       try {
        Deck deck = deckService.findeDeckById(deckId);
        deckService.entferneKarteAusDeck(deck, kartenId);
        System.out.println("Karte erfolgreich gelöscht");
        return ResponseEntity.ok().build();
       }
       catch (IllegalArgumentException e) {
           System.out.println("Karte wurde nicht gefunden");
           return ResponseEntity.badRequest().body(e.getMessage());
       }
    }

    @DeleteMapping(path = "/loescheDeck/{deckId}", produces = "application/json")
    public ResponseEntity<?> loescheDeck(@PathVariable("deckId") long deckId) {
        try {
            deckService.loescheDeck(deckId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
