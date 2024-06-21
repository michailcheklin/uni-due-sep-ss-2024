package com.example.backend.Duell;

import com.example.backend.Decks.Deck_Service;
import com.example.backend.GenericWebSocket.GSocketService;
import com.example.backend.karten.Karte;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/duell")
@CrossOrigin(origins = "http://localhost:4200")
public class DuellController {

    @Autowired
    private DuellService duellService;

    @Autowired
    private GSocketService gSocketService;

    @Autowired
    private Deck_Service deckService;

    @PostMapping("/start")
    public ResponseEntity<String> startDuell(@RequestParam("userAId") long benutzerAId, @RequestParam("userBId") long benutzerBId) {
        try {
            Duell duel = duellService.startNewDuel(benutzerAId, benutzerBId);
            return ResponseEntity.ok("Duell gestartet. Duel-ID: " + duel.getDuellId());
        } catch (IllegalArgumentException | JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/get/{userId}")
    public ResponseEntity<?> getDuel(@PathVariable("userId") long userId) {
        Duell duel = duellService.getDuellByUserId(userId);
        if (duel == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(duel);

    }

    @PostMapping("/end/{duelId}")
    public ResponseEntity<String> endDuel(@PathVariable("duelId") long duelId) {
        try {
            duellService.endDuel(duelId);
            return ResponseEntity.ok("Duell beendet");
        } catch (IllegalArgumentException | JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/selectDeck/{userID}")
    public ResponseEntity<String> selectDeck(@PathVariable("userID") long userID, @RequestBody long deckID) {
        List<Karte> deck = new ArrayList<Karte>(deckService.findeDeckById(deckID).getKarten());
        if (duellService.setUserDeck(userID, deck)) {
            return ResponseEntity.status(HttpStatus.OK).body("Erfolgreich Deck erstellt");
        } else {
            return ResponseEntity.notFound().build();
        }
    }

//DUELL HERAUSFORDERUNGEN

    //RequestParam: http://localhost:8080/duell/sendDuellRequest?userAId=1&userBId=2
    //PathVariable: http://localhost:8080/duell/end/1
    //RequestBody: http://localhost:8080/duell/sendDuellRequest     -> {userAId: 1, userBId: 2}

    //HTTP-POST:
    //URL: http://localhost:8080/duell/sendDuellRequest
    //BODY: JSON, BINARY, TEXT

    @PostMapping("/sendDuellRequest")
    public ResponseEntity<String> sendDuellRequest(@RequestParam("userAId") long benutzerAId, @RequestParam("userBId") long benutzerBId) {
        try {
            if (gSocketService.sendDuellRequest(benutzerAId, benutzerBId)) {
                System.out.println();
                return ResponseEntity.ok("Duell angefragt");
            } else {
                return ResponseEntity.badRequest().body("Der angefragte Benutzer ist offline oder es wurden nicht genug Decks erstellt");
            }

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


    @GetMapping("/running/{userID}")
    public ResponseEntity<String> isDuellRunning(@PathVariable("userID") long userID) {
        Duell duell = duellService.getDuellByUserId(userID);
        if (duell == null) {
            return ResponseEntity.ok("false");
        }
        List<Karte> deck;
        if (duell.getBenutzerA() == userID) {
            deck = duell.getBenutzerADeck();
        } else {
            deck = duell.getBenutzerBDeck();
        }
        if (deck.size() == 0) {
            return ResponseEntity.ok("false");
        }
        return ResponseEntity.ok("true");
    }

    @GetMapping("/turn/{userID}")
    public ResponseEntity<Long> turn(@PathVariable("userID") long userID) {
        Duell duell = duellService.getDuellByUserId(userID);
        if (duell.getTurn() == 0) {
            return ResponseEntity.ok(duell.getBenutzerA());
        }
        return ResponseEntity.ok(duell.getBenutzerB());

    }
}

