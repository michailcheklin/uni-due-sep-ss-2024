package com.example.backend.DuellHearausforderungen;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/herausforderung")
public class HerausforderungenController {

    @Autowired
    private HerausforderungenService hs;

    @PostMapping("/senden")
    public ResponseEntity<String> herausfordern(@RequestParam long benutzerAID, @RequestParam long benutzerBID){

        try{
            Herausforderungen herausforderung = hs.herausfordern(benutzerAID, benutzerBID);
            return ResponseEntity.ok("herausforderung gesendet");
        }
        catch(RuntimeException e){
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }

    }

    @PostMapping("/annehmen/{challengeID}")
    public ResponseEntity<String> annehmen(@PathVariable("challengeID")long challengeID){
        
        try{
            hs.annehmen(challengeID);
            return ResponseEntity.ok("Duell angenommen");
        }
        catch(RuntimeException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PostMapping("/ablehnen/{challengeID}")
    public ResponseEntity<String> ablehnen(@PathVariable("challengeID")long challengeID){

        try{
            hs.ablehnen(challengeID);
            return ResponseEntity.ok("Duell abgelehnt");
        }
        catch(RuntimeException e){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }
}
