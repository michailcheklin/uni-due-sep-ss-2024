package com.example.backend.karten;

import com.example.backend.Decks.Deck;
import com.example.backend.Decks.Deck_Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import com.example.backend.CSVZuKartenParser;

@Service
public class KarteService {

    @Autowired
    private KarteRepository karteRepository;

    @Autowired
    private Deck_Repository deck_Repository;

    public boolean createKarte(String kartenname, Seltenheit seltenheit, double angriffspunkte,
                               double verteidigungspunkte, String beschreibung, String dateiname) {
            Karte karte = new Karte();
            karte.setKartenname(kartenname);
            karte.setSeltenheit(seltenheit);
            karte.setAngriffspunkte(angriffspunkte);
            karte.setVerteidigungspunkte(verteidigungspunkte);
            karte.setBeschreibung(beschreibung);
            karte.setDateiname(dateiname);
            this.karteRepository.save(karte);
            return true;
    }

    public void deleteKarteByID(long karteID) {



        /*
        * Bei allen Decks der Datenbank werden nur die Karten belassen,
        * die nicht gleich der gelöschten Karte entsprechen (anhand des Primary Key der ID)
        * */
        List<Deck> alleDecks = deck_Repository.findAll();
        for(Deck deck : alleDecks){
            List<Karte> aktuelleKartenDesDecks = deck.getKarten();
            List<Karte> gefilterteKarten = aktuelleKartenDesDecks.stream().filter(karte -> karte.getKarteID() != karteID).collect(Collectors.toList());
            deck.setKarten(gefilterteKarten);
        }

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

    public void createKartenAusCSV(String inhaltDerCSV) throws IOException, NumberFormatException {
        List<Karte> karteList = CSVZuKartenParser.parseKartenAusCSV(inhaltDerCSV);
        this.karteRepository.saveAll(karteList);
    }

    public List<Karte> findAllKarte(){
        Iterable<Karte> alleKarten = this.karteRepository.findAll();
        return StreamSupport.stream(alleKarten.spliterator(), false).collect(Collectors.toList());
    }
}