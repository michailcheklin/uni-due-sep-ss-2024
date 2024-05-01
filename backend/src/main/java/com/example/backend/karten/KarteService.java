package com.example.backend.karten;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

@Service
public class KarteService {

    @Autowired
    private KarteRepository karteRepository;

    public boolean createKarte(String kartenname, Seltenheit seltenheit, double angriffspunkte,
                               double verteidigungspunkte, String beschreibung, String pfadZumKartenbild) {
        Karte karte = new Karte();
        karte.setKartenname(kartenname);
        karte.setSeltenheit(seltenheit);
        karte.setAngriffspunkte(angriffspunkte);
        karte.setVerteidigungspunkte(verteidigungspunkte);
        karte.setBeschreibung(beschreibung);


        try{

            //TODO Prüfung des Pfades, ob er auf *.jpg, *.png oder *.jpeg endet implementieren
            //TODO Besprechen, ob weitere Bildformate neben JPG, PNG oder JPEG angenommen werden sollen

            BufferedImage bild = ImageIO.read(new File(pfadZumKartenbild));
            ByteArrayOutputStream byteStreamDesBildes = new ByteArrayOutputStream();
            ImageIO.write(bild, "png", byteStreamDesBildes);
            karte.setKartenbild(byteStreamDesBildes.toByteArray());

            this.karteRepository.save(karte);
            return true;

        } catch (IOException ioException){

            /*
            * Da ein Fehler beim Einlesen des Kartenbildes auftrat,
            * war das Erstellen der Karte nicht erfolgreich.
            * Deswegen wird false zurückgegeben.
            *
            * Dieses false sorgt dafür, dass im Presentation Layer
            * ein Response-Entity mit der Fehlermeldung zurückgegeben wird
            *
            * Aus Mensch-Computer-Interaktion lernte ich, dass eine Fehlermeldung die folgenden der 8 goldenen Regeln besser beachtet:
            * Offer informative feedback, damit der Nutzer weiß, was falsch lief
            * Prevent Errors, um eine kaputte Darstellung zu verhindern
            * und Keep Users in Control, dass man ein neues Bild einsetzen kann
            *
            * */
            return false;

        }

    }

    public void deleteKarteByID(long karteID) {

        /*
        * TODO Implementieren, dass wenn eine Karte aus der Datenbank löscht,
        *  sich die Karte aus allen Decks aller Spieler löscht
         * */
        if(this.karteRepository.findById(karteID).isPresent()){
            this.karteRepository.deleteById(karteID);
        }
    }

    public Karte findKarteByID(long karteID) {
        if(this.karteRepository.findById(karteID).isPresent()){
            return this.karteRepository.findById(karteID).get();
        } else {
            return null;
        }
    }

}