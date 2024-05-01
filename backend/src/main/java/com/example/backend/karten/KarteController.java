package com.example.backend.karten;


import com.example.backend.CSVZuKartenParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RequestMapping("/karte")
@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class KarteController{

    @Autowired
    private KarteService karteService;

    @PostMapping(path = "/create", produces = "application/json", consumes = "application/json")
    public ResponseEntity<String> createKarte(@RequestBody Karte karte, @RequestBody String pfadZumKartenbild){
        if(this.karteService.createKarte(karte.getKartenname(), karte.getSeltenheit(),
                karte.getAngriffspunkte(), karte.getVerteidigungspunkte(), karte.getBeschreibung(), pfadZumKartenbild)){
            return new ResponseEntity<>(String.format("Karte %s wurde erstellt", karte.toString()), HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Karte konnte nicht erstellt werden", HttpStatus.BAD_REQUEST);
        }
    }


    @DeleteMapping(path = "/delete", produces = "application/json", consumes = "application/json")
    public ResponseEntity<String> deleteKarteByID(@RequestBody long karteID){
        Karte zuLoeschendeKarte = this.karteService.findKarteByID(karteID);
        if( zuLoeschendeKarte != null) {
            this.karteService.deleteKarteByID(karteID);
            return new ResponseEntity<>(String.format("Karte %s wurde gelöscht", zuLoeschendeKarte.toString()), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Die zu löschende Karte existiert nicht", HttpStatus.BAD_REQUEST);
        }

    }


    @GetMapping(path = "/get", produces = "application/json")
    public ResponseEntity<String> getKarteByID(@RequestBody long karteID){
        if(this.karteService.findKarteByID(karteID) != null) {
            return new ResponseEntity<>(String.format("Karte mit der ID %d: %s", karteID, this.karteService.findKarteByID(karteID).toString()), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(String.format("Karte mit der ID %d wurde nicht gefunden", karteID), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping(path = "/create-from-csv", produces = "application/json", consumes = "application/json")
    public ResponseEntity<String> createKartenAusCSV(@RequestBody String pfadZurCSV){


        try {
            this.karteService.createKartenAusCSV(pfadZurCSV);
        } catch (IOException e) {
            return new ResponseEntity<>(String.format("Fehler beim Einlesen der CSV: %s", e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (NumberFormatException e) {
            return new ResponseEntity<>("Fehler beim Einlesen der Zahlenwerte", HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>("Die CSV-Datei wurde erfolgreich geparst", HttpStatus.OK);

    }
}