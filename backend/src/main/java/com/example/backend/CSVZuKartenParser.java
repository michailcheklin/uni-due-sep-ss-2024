package com.example.backend;

import com.example.backend.karten.Karte;
import com.example.backend.karten.Seltenheit;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CSVZuKartenParser {

    public static List<Karte> parseKartenAusCSV(String inhaltDerCSV) throws IOException, NumberFormatException {

        /*
         * Hierhin werden die erfolgreich eingelesenen Karten gespeichert.
         * */
        List<Karte> outputList = new ArrayList<>();


        /*
         * Der Inhalt der CSV wird an den Zeilenumbrüchen aufgeteilt
         * und als String-Liste gespeichert.
         * Annahme: Es gibt keinen Header,
         * in Zeile 1 ist die erste Karte
         *
         * Die in Java 11 eingeführte Methode String.lines() erkennt Zeilenumbrüche unabhängig von der Plattform:
         * Mehr Infos dazu:
         * https://www.baeldung.com/java-string-split-by-newline#5-split-string-by-newline-in-java-11
         * https://www.geeksforgeeks.org/java-string-class-lines-method-with-examples/
         * Der resultierende Stream wird in eine Liste überführt, um Header von den Kartendaten zu unterscheiden
         */


        List<String> zeilen = new ArrayList<>(inhaltDerCSV.lines().toList());

        /*
         * Die Zeilennummer wird mitgezählt,
         * um im Fehlerfall in der Fehlermeldung
         * die Zeilennummer angeben zu können
         * */
        int aktuelleZeilenNummer = 1;

        for (String zeile : zeilen) {
            try {
                /*
                 * Die CSV wird Zeile für Zeile gelesen.
                 * Dabei liegen die Rohdaten als String aus der Zeile vor
                 * */
                String[] rohdatenDerZeile = zeile.split(",");


                /*
                * Führende und nachgestellte Whitespace-Zeichen
                * werden eliminiert, da es sein kann, dass instinktiv beim
                * Erstellen der CSV-Datei man nach einem Komma ein Leerzeichen einsetzt
                * */
                for (int i = 0; i < rohdatenDerZeile.length; i++) {
                    rohdatenDerZeile[i] = rohdatenDerZeile[i].trim();
                }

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
                 * wird eine NumberFormatException geworfen.
                 * Diese NumberFormatException wird in eine IOException umgewandelt,
                 * bestückt mit der betroffenen Zeile der CSV, wo der Fehler auftrat.
                 *
                 * Die Umwandlung in IOException geschieht, weil der Fehler bei Dateioperationen
                 * (hier: Einlesen einer Datei) passiert.
                 *
                 * Anders als beim Enum Seltenheit ist es schwerer den gewünschten Wert zu vermuten.
                 * Bei Seltenheit hat der Großteil der Karten die Seltenheit "normal".
                 * Bei Zahlenwerten ist dies nicht so einfach.
                 * */
                double geleseneAngriffspunkte = Double.parseDouble(rohdatenDerZeile[2]);
                double geleseneVerteidigungspunkte = Double.parseDouble(rohdatenDerZeile[3]);

                String geleseneBeschreibung = rohdatenDerZeile[4];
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
                throw new IOException(String.format("Fehler in Zeile %d: \n %s", aktuelleZeilenNummer, e.getMessage()));
            }

        }


        return outputList;
    }

}
