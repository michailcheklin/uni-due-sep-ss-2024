package com.example.backend.karten;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import com.example.backend.CSVZuKartenParser;

@Service
public class KarteService {

    @Autowired
    private KarteRepository karteRepository;

    /*
     * Regex, um zu prüfen, ob der Pfad auf eine Bilddatei zeigt.
     * .* = beliebige Zeichen vorher
     * \. = Ein einzelner Punkt
     *       (Da in Regex der Punkt für ein einzelnes beliebiges Zeichen steht,
     *       muss man einen Backslash davor setzen, um den literalen Punkt auszudrücken;
     *       Da der Regex als Java String steht, muss der Backslash nochmal escaped werden,
     *       da der Backslash selbst ein Escape-Character)
     * (png|jpg|jpeg) = eine der Endungen PNG, JPG oder JPEG
     * $ = Erzwingt das Ende des Strings. So ist der Pfad /beispiel/abc.jpg31jijwejjiwjf
     *       nicht gültig
     *
     * Pattern ist case-insensitive, also wird *.PNG, *.JPG, *.JPEG (in Großbuchstaben)
     * auch akzeptiert
     * */
    final Pattern REGEX_FUER_BILDDATENPFADE = Pattern.compile(".*\\.(png|jpg|jpeg)$", Pattern.CASE_INSENSITIVE);

    public boolean createKarte(String kartenname, Seltenheit seltenheit, double angriffspunkte,
                               double verteidigungspunkte, String beschreibung, String pfadZumKartenbild) {
        Karte karte = new Karte();
        karte.setKartenname(kartenname);
        karte.setSeltenheit(seltenheit);
        karte.setAngriffspunkte(angriffspunkte);
        karte.setVerteidigungspunkte(verteidigungspunkte);
        karte.setBeschreibung(beschreibung);


        try{

            //TODO Besprechen, ob weitere Bildformate neben JPG, PNG oder JPEG angenommen werden sollen

            if(!REGEX_FUER_BILDDATENPFADE.matcher(pfadZumKartenbild).find()){
                throw new IOException("Falsches Format. Erlaubte Formate: PNG, JPG, JPEG");
            }

            /*
            * Die Query muss mit /Backend/ beginnen
            * und danach den Pfad zum resources-Ordner,
            * wo das Bild liegt, enthalten, um den korrekten Dateipfad zu erhalten.
            * */

            String berechneterAbsoluterDateipfad =  Paths.get(pfadZumKartenbild).toAbsolutePath().toString();
            File dateiAmEingegebenenDateipfad = new File(berechneterAbsoluterDateipfad);

            /*
            * Extrahiert das Bildformat, welches durch die Zeichenfolge
            * nach dem letzten Punkt des Dateipfads definiert wird.
            * Das Format wird am Dateinamen bestimmt,
            * um die Methode ImageIO.write mit dem korrekten Format aufzurufen.
            * Durch die Regex-Prüfung gegen die erlaubten Formate
            * am Anfang des Lesevorgangs muss hier nur noch
            * geprüft werden, ob JPG, JPEG oder PNG vorliegt
            * */
            String erkannteDateierweiterung = berechneterAbsoluterDateipfad.substring(berechneterAbsoluterDateipfad.lastIndexOf(".")+1).toLowerCase();

            BufferedImage bild = ImageIO.read(dateiAmEingegebenenDateipfad);
            ByteArrayOutputStream byteStreamDesBildes = new ByteArrayOutputStream();
            ImageIO.write(bild, erkannteDateierweiterung, byteStreamDesBildes);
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
            * ein Response-Entity mit der Fehlermeldung zurückgegeben wird.
            * Da in der Schicht darüber der Fehler mit der JSON-Nachricht
            * behandelt wird, ist ein alleiniges return false; kein "Schlucken von Exceptions"
            *
            * Aus Mensch-Computer-Interaktion lernte ich, dass eine Fehlermeldung die folgenden der 8 goldenen Regeln besser beachtet:
            * Offer informative feedback, damit der Nutzer weiß, was falsch lief
            * Prevent Errors, um eine kaputte Darstellung zu verhindern
            * und Keep Users in Control, dass man ein neues Bild einsetzen kann
            *
            * - Michail Cheklin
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

    public void createKartenAusCSV(String pfadZurCSV) throws IOException, NumberFormatException {
        List<Karte> karteList = CSVZuKartenParser.parseKartenAusCSV(pfadZurCSV);
        this.karteRepository.saveAll(karteList);
    }

    public List<Karte> findAllKarte(){
        Iterable<Karte> alleKarten = this.karteRepository.findAll();
        return StreamSupport.stream(alleKarten.spliterator(), false).collect(Collectors.toList());
    }
}