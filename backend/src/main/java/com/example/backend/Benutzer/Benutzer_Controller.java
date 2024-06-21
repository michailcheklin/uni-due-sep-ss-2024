package com.example.backend.Benutzer;


import com.example.backend.Decks.Deck_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/benutzer")
public class Benutzer_Controller {
    @Autowired
    private Benutzer_Service benutzerService;
    @Autowired
    AuthentificationService authenticationService;
    @Autowired
    private Deck_Service deck_Service;


    @PostMapping(path = "/registrieren", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> registriereBenutzer(@RequestBody Benutzer benutzer) {
        try {
            Benutzer registrierterBenutzer = benutzerService.registriereBenutzer(benutzer);
            return ResponseEntity.status(HttpStatus.CREATED).body(registrierterBenutzer);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping(path = "/login", produces = "application/json")
    public ResponseEntity<?> loginUser(@RequestParam String benutzername, @RequestParam String passwort) {
        try {
            Benutzer authentifizierterBenutzer = benutzerService.loginUser(benutzername, passwort);

            // two factor authentication
             authenticationService.newValidation(authentifizierterBenutzer.getEmail(), authentifizierterBenutzer.getPasswort());
           // return checkTwoFactor(authentifizierterBenutzer.getId(), authentifizierterBenutzer.getVerificationCode());
            return ResponseEntity.status(HttpStatus.OK).body(authentifizierterBenutzer.getId());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
        }
    }

    @PostMapping("/User/verify/")
    public ResponseEntity<Map<String, String>> checkTwoFactor(@RequestParam("userId") Long userId, @RequestParam("verificationCode") int verificationCode) {
        Benutzer user = benutzerService.findeBenutzerById(userId);
        if (this.authenticationService.validateUser(user.getEmail(), user.getPasswort(), verificationCode)) {
            this.authenticationService.createSession(user.getEmail(), user.getPasswort());
            Map<String, String> response = new HashMap<>();
            response.put("userId", "" + userId);
            return ResponseEntity.ok(response);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping(path ="/suchen/{id}", produces = "application/json")
    public ResponseEntity<?> findeBenutzerById(@PathVariable("id") Long id) {
        try {
            Benutzer benutzer = benutzerService.findeBenutzerById(id);
            return ResponseEntity.ok(benutzer);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @GetMapping(path ="/alle", produces = "application/json")
    public ResponseEntity<?> alleBenutzer() {
        List<Benutzer> benutzerListe = benutzerService.alleBenutzer();
        return ResponseEntity.ok(benutzerListe);
    }

    @PostMapping(path = "/profilbild/{id}", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> profilbild(@RequestParam String profilBildPfad, @PathVariable("id") long id) {
        try {
            benutzerService.profilbild(profilBildPfad, id);
            System.out.println("Profilbild wurde geändert");
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping(path = "/setze-benutzeronlinestatus/{id}", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> setzeBenutzerOnlineStatus(@RequestParam String neuerStatus, @PathVariable("id") long id) {
        try {
            OnlineStatus onlineStatus = OnlineStatus.parse(neuerStatus);
            this.benutzerService.setzeBenutzerOnlineStatus(onlineStatus, id);
            System.out.println("Onlinestatus wurde geändert: " + onlineStatus + " bei User ID: " + id);
            return ResponseEntity.ok("");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping(path="/gebe-leaderboard-punkte/", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> gebeLeaderboardpunkte(@RequestBody BelohnungsAnfrageObjekt belohnungsAnfrageObjekt){
        try {
            long empfaengerId = belohnungsAnfrageObjekt.getEmpfaengerId();
            int hoeheDerBelohnung = belohnungsAnfrageObjekt.getHoeheDerBelohnung();

            this.benutzerService.gebeLeaderboardpunkte(empfaengerId, hoeheDerBelohnung);
            return ResponseEntity.status(HttpStatus.CREATED).body("Belohnung erfolgreich vergeben");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping(path="/gebe-sepcoins/", produces = "application/json", consumes = "application/json")
    public ResponseEntity<?> gebeSEPCoins(@RequestBody BelohnungsAnfrageObjekt belohnungsAnfrageObjekt){
        try {
            long empfaengerId = belohnungsAnfrageObjekt.getEmpfaengerId();
            int hoeheDerBelohnung = belohnungsAnfrageObjekt.getHoeheDerBelohnung();

            this.benutzerService.gebeSEPCoins(empfaengerId, hoeheDerBelohnung);
            return ResponseEntity.status(HttpStatus.CREATED).body("Belohnung erfolgreich vergeben");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}

