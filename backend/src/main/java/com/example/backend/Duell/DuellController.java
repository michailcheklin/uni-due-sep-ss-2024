package com.example.backend.Duell;

import com.example.backend.Benutzer.Benutzer_Service;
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

    @Autowired
    private Benutzer_Service benutzerService;

    @PostMapping("/start")
    public ResponseEntity<String> startDuell(@RequestParam("userAId") long benutzerAId,
            @RequestParam("userBId") long benutzerBId) {
        try {
            Duell duel = duellService.startNewDuel(benutzerAId, benutzerBId);
            return ResponseEntity.ok("Duell gestartet. Duel-ID: " + duel.getDuellId());
        } catch (IllegalArgumentException | JsonProcessingException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping(value = "/get/{userId}", produces = "application/json")
    public ResponseEntity<?> getDuel(@PathVariable("userId") long userId) {
        Duell duel = duellService.getDuellByUserId(userId);
        if (duel == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(duel);

    }

    @GetMapping("/getByDuellId/{duellId}")
    public ResponseEntity<?> getDuelByDuellId(@PathVariable("duellId") long duellId) {
        Duell duel = duellService.getDuelById(duellId);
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

    // DUELL HERAUSFORDERUNGEN

    // RequestParam:
    // http://localhost:8080/duell/sendDuellRequest?userAId=1&userBId=2
    // PathVariable: http://localhost:8080/duell/end/1
    // RequestBody: http://localhost:8080/duell/sendDuellRequest -> {userAId: 1,
    // userBId: 2}

    // HTTP-POST:
    // URL: http://localhost:8080/duell/sendDuellRequest
    // BODY: JSON, BINARY, TEXT

    @PostMapping("/sendDuellRequest")
    public ResponseEntity<String> sendDuellRequest(@RequestParam("userAId") long benutzerAId,
            @RequestParam("userBId") long benutzerBId) {
        try {
            if (gSocketService.sendDuellRequest(benutzerAId, benutzerBId)) {
                System.out.println();
                return ResponseEntity.ok("Duell angefragt");
            } else {
                return ResponseEntity.badRequest()
                        .body("Der angefragte Benutzer ist offline oder es wurden nicht genug Decks erstellt");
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

    @GetMapping("/get-statistik")
    public ResponseEntity<?> getStatistik(@RequestParam long duellID, @RequestParam String benutzerbuchstabe) {
        /*
         * Prüfe, ob Duell existiert
         */
        Duell duell = duellService.getDuelById(duellID);

        if (duell == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Duell nicht gefunden mit ID " + duellID);
        }

        /*
         * Prüfe, ob man A oder B bei der Auswahl der Spalte eingegeben hat
         */
        if (!"AB".contains(benutzerbuchstabe)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ungültigen Benutzerbuchstaben eingegeben: Gültige Benutzerbuchstaben: A, B");
        }

        List<Integer> duelStats = switch (benutzerbuchstabe) {
            case "A" -> duell.getDuellstatistikBenutzerA();
            case "B" -> duell.getDuellstatistikBenutzerB();
            default -> null;
        };

        return ResponseEntity.ok(duelStats);

    }

    @PostMapping(value = "/update-statistik", consumes = "application/json", produces = "application/json")
    public ResponseEntity<?> updateStatistik(@RequestBody DuellstatistikUpdateAnfrageObjekt duellstatistikUpdateAnfrageObjekt) {
        System.out.println("Received request to update the stats: " + duellstatistikUpdateAnfrageObjekt.toString());
        try {

            /*
             * Prüfe, ob Duell existiert
             */
            long duellID = duellstatistikUpdateAnfrageObjekt.getDuellID();
            Duell duell = duellService.getDuelById(duellID);

            if (duell == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Duell nicht gefunden mit ID " + duellID);
            }

            /*
             * Prüfe, ob man A oder B bei der Auswahl der Spalte eingegeben hat
             */
            String benutzerbuchstabe = duellstatistikUpdateAnfrageObjekt.getBenutzer().toUpperCase().substring(0, 1);
            if (!"AB".contains(benutzerbuchstabe)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Ungültigen Benutzerbuchstaben eingegeben: Gültige Benutzerbuchstaben: A, B");
            }

            /*
             * Prüfe, ob der Index des Schlüssels zwischen 0 und 9 liegt (Pro Nutzer hat die
             * Statistik 10 Items)
             */
            int schluessel = duellstatistikUpdateAnfrageObjekt.getSchluessel();
            if (!(schluessel >= 0 && schluessel <= 10)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Zu aktualisierende Statistik-Item-Nr. muss einen Wert im Bereich 0..9 haben");
            }

            this.duellService.updateStatistik(duellstatistikUpdateAnfrageObjekt);
            return ResponseEntity.ok().body(duellstatistikUpdateAnfrageObjekt);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping(value = "/teilnehmer", produces = "application/json")
    public ResponseEntity<?> getDuellteilnehmer(@RequestParam long duellID) {
        /*
         * Prüfe, ob Duell existiert
         */
        Duell duell = duellService.getDuelById(duellID);
        if (duell == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Duell nicht gefunden mit ID " + duellID);
        }

        return ResponseEntity.ok().body(new long[] { duell.getBenutzerA(), duell.getBenutzerB() });

    }

    @GetMapping(value = "/alle-duelle", produces = "application/json")
    public ResponseEntity<List<Duell>> getAlleDuelle() {
        List<Duell> alleDuelle = this.duellService.getAlleDuelle();
        return new ResponseEntity<>(alleDuelle, HttpStatus.OK);
    }

    @GetMapping(value = "/get-gegner")
    public ResponseEntity<Long> getGegner(@RequestParam long duellID, @RequestParam long benutzerID) {
        Duell duell = duellService.getDuelById(duellID);
        long benutzerA = duell.getBenutzerA();
        long benutzerB = duell.getBenutzerB();

        if (benutzerID == benutzerA) {
            return ResponseEntity.ok().body(benutzerB);
        } else if (benutzerID == benutzerB) {
            return ResponseEntity.ok().body(benutzerA);
        } else {
            return new ResponseEntity<>(-1L, HttpStatus.NOT_FOUND);
        }
    }

    @PostMapping(value = "computerDuell")
    public ResponseEntity<String> startComputerDuell(@RequestBody long benutzerID) {
        try {
            duellService.startNewDuel(benutzerID, -420);
        } catch (JsonProcessingException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        return ResponseEntity.ok().build();
    }

}
