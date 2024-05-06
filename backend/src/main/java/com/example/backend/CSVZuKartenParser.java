package com.example.backend;

import com.example.backend.karten.Karte;
import com.example.backend.karten.Seltenheit;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public class CSVZuKartenParser {

    /*
    * Regex, um zu prüfen, ob der Pfad auf .csv endet.
    * .* = beliebige Zeichen vorher
    * \. = Ein einzelner Punkt
    *       (Da in Regex der Punkt für ein einzelnes beliebiges Zeichen steht,
    *       muss man einen Backslash davor setzen, um den literalen Punkt auszudrücken;
    *       Da der Regex als Java String steht, muss der Backslash nochmal escaped werden,
    *       da der Backslash selbst ein Escape-Characeter)
    * csv = die Endung CSV
    * $ = Erzwingt das Ende des Strings. So ist der Pfad /beispiel/abc.csv31jijwejjiwjf
    *       nicht gültig
    *
    * Pattern ist case-insensitive, also wird *.CSV (in Großbuchstaben)
    * auch akzeptiert
    * */
    final static Pattern REGEX_FUER_CSV_DATENPFADE = Pattern.compile(".*\\.csv$",  Pattern.CASE_INSENSITIVE);


    public static List<Karte> parseKartenAusCSV (String pfadZurCSV) throws IOException, NumberFormatException {



        /*
        * Hierhin werden die erfolgreich eingelesenen Karten gespeichert.
        * */
        List<Karte> outputList = new ArrayList<>();


        /*
        * Zuerst wird geprüft, ob der Dateipfad auf eine CSV-Datei zeigt.
        * */
        if(!REGEX_FUER_CSV_DATENPFADE.matcher(pfadZurCSV).find()){
            throw new IOException("Falsches Format. Erlaubtes Format: CSV");
        }

        /*
        * Lesevorgang der CSV mit Hilfe von
        * https://www.tutorialspoint.com/how-to-read-the-data-from-a-csv-file-in-java
        * realisiert
        * */

        /*
         * Die Query muss mit /Backend/ beginnen
         * und danach den Pfad zum resources-Ordner,
         * wo das Bild liegt, enthalten, um den korrekten Dateipfad zu erhalten.
         * */

        String berechneterAbsoluterDateipfad =  Paths.get(pfadZurCSV).toAbsolutePath().toString();
        File csvDatei = new File(berechneterAbsoluterDateipfad);
        FileReader fileReader = new FileReader(csvDatei);
        BufferedReader bufferedReader = new BufferedReader(fileReader);

        /*
        * Prüfung des Headers, ob dieser das Format einhält
        * */
        String header = bufferedReader.readLine();
        if(!header.equalsIgnoreCase("Name,Seltenheit,Angriffspunkte,Verteidigungspunkte,Beschreibung,Bild")){
            throw new IOException("Header entspricht nicht dem Format");
        }



        /*
         * Die Zeilennummer wird mitgezählt,
         * um im Fehlerfall in der Fehlermeldung
         * die Zeilennummer angeben zu können
         * */
        int aktuelleZeilenNummer = 2;
        String zeile = "";
        String[] rohdatenDerZeile = null;



        while((zeile = bufferedReader.readLine()) != null){
            try {
                /*
                 * Die CSV wird Zeile für Zeile gelesen.
                 * Dabei liegen die Rohdaten als String aus der Zeile vor
                 * */
                rohdatenDerZeile = zeile.split(",");

                /*
                 * Die Rohdaten werden in die entsprechenden Typen
                 * geparst. Strings werden einfach übernommen
                 */

                String gelesenerKartenname = rohdatenDerZeile[0];

                /* Für die Seltenheit wird case insensitive
                 * geprüft, ob die Seltenheit im String zu einem der Namen im Enum Seltenheit passt.
                 * Wenn nicht, wird standardweise die Seltenheit "normal" eingesetzt
                 * */
                Seltenheit geleseneSeltenheit = switch (rohdatenDerZeile[1].toLowerCase()) {
                    case "selten" -> Seltenheit.SELTEN;
                    /*
                     * Berücksichtigung von ae = ä
                     * */
                    case "legendaer", "legendär" -> Seltenheit.LEGENDAER;
                    default -> Seltenheit.NORMAL;
                };

                /*
                 * Wenn die Doubles nicht geparst werden können,
                 * wird eine NumberFormatException geworfen, die von dem Aufrufer behandelt werden muss
                 * Anders als beim Enum Seltenheit ist es schwerer den gewünschten Wert zu vermuten.
                 * Bei Seltenheit hat der Großteil der Karten die Seltenheit "normal".
                 * Bei Zahlenwerten ist dies nicht so einfach.
                 * */
                double geleseneAngriffspunkte = Double.parseDouble(rohdatenDerZeile[2]);
                double geleseneVerteidigungspunkte = Double.parseDouble(rohdatenDerZeile[3]);

                String geleseneBeschreibung = rohdatenDerZeile[4];

                /*
                 * Im Konstruktor der Karte-Klasse wird versucht,
                 * aus dem Bildpfad ein Bild einzulesen
                 * */
                String gelesenerBildpfad = rohdatenDerZeile[5];

                Karte geleseneKarte = new Karte(
                        gelesenerKartenname, geleseneSeltenheit, geleseneAngriffspunkte, geleseneVerteidigungspunkte, geleseneBeschreibung, gelesenerBildpfad
                );

                outputList.add(geleseneKarte);
                aktuelleZeilenNummer++;

                /*
                *
                * Ich habe herausgefunden, dass das Nesting von Exceptions,
                * um Exceptions Informationen hinzuzufügen
                * eine valide Methode ist
                * (s. https://stackoverflow.com/a/4568048)
                * 
                * - Michail Cheklin
                * */
            } catch (Exception e) {
                throw new IOException(String.format("Fehler in Zeile %d: %s", aktuelleZeilenNummer, e.getMessage()));
            }

        }


        return outputList;
    }

}
