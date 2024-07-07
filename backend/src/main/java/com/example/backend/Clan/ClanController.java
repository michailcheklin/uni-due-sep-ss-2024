package com.example.backend.Clan;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/clan")
public class ClanController {

    @Autowired
    private ClanService clanService;

    @PostMapping(path = "/erstelleClan", produces = "application/json")
    public ResponseEntity<?> erstelleClan(@RequestParam String clanName) {
        try {
            clanService.erstelleClan(clanName);
            System.out.println("Clan wurde erfolgreich erstellt");
            return ResponseEntity.status(HttpStatus.CREATED).body("Clan erstellt");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @PostMapping(path = "/benutzerHinzufuegen", produces = "application/json")
    public ResponseEntity<?> benutzerHinzufuegen(@RequestParam long userId, @RequestParam long clandId) {
        try {
            clanService.benutzerHinzufuegen(userId, clandId);
            System.out.println("Benutzer wurde dem Clan hinzugefügt");
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping(path = "/alleClans", produces = "application/json")
    public ResponseEntity<List<Clan>> alleClans() {
            try {
                List<Clan> clans = clanService.alleClans();
                return ResponseEntity.status(HttpStatus.OK).body(clans);
            }
            catch (RuntimeException e) {
                List<Clan> clan = new ArrayList<>();
                System.out.println(e.getMessage());
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(clan);
            }
    }

    @GetMapping(path = "/clanById", produces= "application/json") 
    public ResponseEntity<Clan> clandById(@RequestParam long clanId) {
        try {
            Clan clan = clanService.clanById(clanId);
            return ResponseEntity.status(HttpStatus.OK).body(clan);
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping(path = "/clanByName", produces= "application/json") 
    public ResponseEntity<Clan> clandByName(@RequestParam String clanName) {
        try {
            Clan clan = clanService.clanByName(clanName);
            return ResponseEntity.status(HttpStatus.OK).body(clan);
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PostMapping(path = "chat", produces = "application/json")
    public ResponseEntity<?> chatClan(@RequestParam long chatId,@RequestParam long clanId) {
        try {
            clanService.chatClan(chatId, clanId);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
