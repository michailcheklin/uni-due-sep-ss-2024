package com.example.backend.karten;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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


    //TODO Presentation Layer für die Abfrage einer bestimmten Karte implementieren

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
}