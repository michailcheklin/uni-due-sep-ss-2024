package com.example.backend.Duell;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/duell")
public class DuellController {

    @Autowired
    private DuellService duellService;

    @PostMapping("/start")
    public ResponseEntity<String> startDuell(@RequestParam("userAId") long benutzerAId, @RequestParam("userBId") long benutzerBId) {
        try {
            Duell duel = duellService.startNewDuel(benutzerAId, benutzerBId);
            return ResponseEntity.ok("Duell gestartet. Duel-ID: " + duel.getDuellId());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping("/get/{duelId}")
    public ResponseEntity<?> getDuel(@PathVariable("duelId") long duelId) {
        Duell duel = duellService.getDuelById(duelId);
        if (duel != null) {
            return ResponseEntity.ok(duel);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Duell nicht gefunden");
        }
    }

    @PostMapping("/end/{duelId}")
    public ResponseEntity<String> endDuel(@PathVariable("duelId") long duelId) {
        try {
            duellService.endDuel(duelId);
            return ResponseEntity.ok("Duell beendet");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // Weitere Controller-Methoden für das Duellmanagement
}

