package com.example.backend.karten;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RequestMapping("/karte")
@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class KarteController {

    @Autowired
    private KarteService karteService;

    @PostMapping(path = "/create", produces = "application/json", consumes = "application/json")
    public ResponseEntity<String> createKarte(@RequestBody Karte karte) {
        if (this.karteService.createKarte(
                karte.getKartenname(), karte.getSeltenheit(), karte.getAngriffspunkte(),
                karte.getVerteidigungspunkte(), karte.getBeschreibung(), karte.getDateiname())) {
            return new ResponseEntity<>("Karte wurde erstellt", HttpStatus.CREATED);
        } else {
            return new ResponseEntity<>("Karte konnte nicht erstellt werden", HttpStatus.BAD_REQUEST);
        }
    }

    @DeleteMapping(path = "/delete", produces = "application/json")
    public ResponseEntity<String> deleteKarteByID(@RequestParam long karteID) {
        Karte zuLoeschendeKarte = this.karteService.findKarteByID(karteID);
        if (zuLoeschendeKarte != null) {
            this.karteService.deleteKarteByID(karteID);
            return new ResponseEntity<>(String.format("Karte %s wurde gelöscht", zuLoeschendeKarte.toString()), HttpStatus.OK);
        } else {
            return new ResponseEntity<>("Die zu löschende Karte existiert nicht", HttpStatus.BAD_REQUEST);
        }

    }

    @GetMapping(path = "/get", produces = "application/json")
    public ResponseEntity<String> getKarteByID(@RequestParam long karteID) {
        if (this.karteService.findKarteByID(karteID) != null) {
            return new ResponseEntity<>(String.format("Karte mit der ID %d: %s", karteID, this.karteService.findKarteByID(karteID).toString()), HttpStatus.OK);
        } else {
            return new ResponseEntity<>(String.format("Karte mit der ID %d wurde nicht gefunden", karteID), HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping(path = "/create-from-csv", produces = "application/json")
    public ResponseEntity<String> createKartenAusCSV(@RequestBody Map<String, String> requestBodyDesInhaltsDerCSV) {

        /*
        * Wird versucht, aus dem JSON-Body einen für JSON primitiven Typ auszulesen
        * (string, boolean, number), so muss der Request-Body in eine Java-Map überführt werden
        * und der gewünschte Wert (hier ein String) ausgelesen werden.
        *
        * Wird in den Methodenparametern @RequestBody String inhaltDerCSV
        * benutzt, so würde das Programm auch Zeichen des JSON-Bodys,
        * die sich außerhalb des Strings mit dem CSV-Inhalt befinden, mit einlesen.
        * Das Extrahieren des CSV-Inhalts aus dem gesamten rohen JSON (inkl. {, }, Key, ...)
        * hätte ansonsten komplexeren und unwartbareren Code produziert, da Felder wie die Kartenbeschreibung
        * auch die JSON-Spezialzeichen enthalten können
        * */

        String inhaltDerCSV = requestBodyDesInhaltsDerCSV.get("inhaltDerCSV");
        if (inhaltDerCSV == null || inhaltDerCSV.isEmpty()) {
            return new ResponseEntity<>("Keine CSV-Daten wurden angegeben.", HttpStatus.BAD_REQUEST);
        }

        try {
            this.karteService.createKartenAusCSV(inhaltDerCSV);
        } catch (IOException e) {
            return new ResponseEntity<>(String.format("Fehler beim Einlesen der CSV: %s", e.getMessage()), HttpStatus.BAD_REQUEST);
        } catch (NumberFormatException e) {
            return new ResponseEntity<>("Fehler beim Einlesen der Zahlenwerte", HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>("Die CSV-Datei wurde erfolgreich geparst", HttpStatus.OK);
    }

    @GetMapping(path = "/get-all-cards", produces = "application/json")
    public ResponseEntity<List<Karte>> findAllKarte() {
        return new ResponseEntity<>(this.karteService.findAllKarte(), HttpStatus.OK);
    }
}