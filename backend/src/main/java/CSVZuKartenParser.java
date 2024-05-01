import com.example.backend.karten.Karte;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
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
    * */
    final Pattern REGEX_FUER_CSV_DATENPFADE = Pattern.compile(".*\\.csv$");


    public List<Karte> parseKartenAusCSV (String pfadZurCSV) throws IOException {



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
        File csvDatei = new File(pfadZurCSV);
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
        *
        * TODO Prüfung, ob die Zeilen valide Karten repräsentieren implementieren
        *
        * */


        return new ArrayList<>();
    }

}
