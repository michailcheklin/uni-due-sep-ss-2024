package com.example.backend.karten;

import jakarta.persistence.Lob;

import javax.imageio.ImageIO;
import jakarta.persistence.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;


@Entity
public class Karte{

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name="karteID")
    private long karteID;

    @Column(name="kartenname")
    private String kartenname;

    @Column(name="seltenheit")
    private Seltenheit seltenheit;

    /*
    * Das Attribut Angriffspunkte ist hier ein Double,
    * obwohl im Frontend nur ganzzahlige Werte stehen,
    * da wir in der Aufgabenstellung
    * einen Kartentyp nach
    * "Zudem muss jedes System einen speziellen Kartentyp mit den folgenden Attributen enthalten:
    * Name – „O Deus Klaus“
    * Seltenheit: legendär
    * Angriffspunkte – unendlich"
    * implementieren müssen, der unendlich Angriffspunkte hat.
    *
    * In Java lässt sich der Wert unendlich nur in Double oder alternativ Float,
    * also die beiden Kommazahlentypen speichern, nicht in Integer.
    * Integer.MAX_VALUE (=+2147483647) ist immer noch ein endlicher Wert.
    * */
    @Column(name="angriffspunkte")
    private double angriffspunkte;

    /*
    * Analog zu der Karte aus der Aufgabenstellung
    * erscheint es logisch, dass es theoretisch eine Karte geben kann,
    * die dadurch, dass sie unendlich Verteidigung hat,
    * nicht getötet werden kann.
    * //TODO In der Gruppe einigen, ob auch die Verteidigung einen
    *    Wert "unendlich" aufnehmen können soll
    * */
    @Column(name="verteidigungspunkte")
    private double verteidigungspunkte;

    @Column(name="beschreibung")
    private String beschreibung;


    /*
    * Die Annotation Lob (LOng Binary object) kennzeichnet bei einem Attribut,
    * dass dieses aus binären Daten (hier: Bild) besteht.
    *
    * Das Attribut selbst wird entgegen des Klassendiagramms
    * Zyklus 1, Artefakt 5.3 nicht als java.awt.BufferedImage direkt gespeichert,
    * sondern eingelesen und in ein Byte-Array übersetzt.
    *
    * //TODO Setter mit Übersetzung eines Bildes java.awt.image.BufferedImage
    *    in byte[] implementieren
    *
    * Info über generelles Speichern von Dateien in Datenbanken mittels Java und zur Lob-Annotation:
    * https://www.javaguides.net/2020/10/lob-jpa-annotation-with-example.html
    * */
    @Lob
    @Column(name="kartenbild")
    private byte[] kartenbild;

    protected Karte(){}

    public Karte(String kartenname, Seltenheit seltenheit, double angriffspunkte,
                 double verteidigungspunkte, String beschreibung, String pfadZumKartenbild){

        /*TODO Prüfen, ob dieser Konstruktor benötigt wird oder die Karte nur
           über KarteService.java befüllt wird

           Info: Als ich das Backend-Arbeitspaket vor dem Modellieren bearbeitete
           und sowohl einen vollständigen Konstruktor hatte als auch in KartenService das Befüllen,
           wurde dies in der Besprechung der Arbeitspakete nicht beanstandet.
        * */

        this.kartenname = kartenname;
        this.seltenheit = seltenheit;
        this.angriffspunkte = angriffspunkte;
        this.verteidigungspunkte = verteidigungspunkte;
        this.beschreibung = beschreibung;

        try{

            //TODO Prüfung des Pfades, ob er auf *.jpg, *.png oder *.jpeg endet implementieren
            //TODO Besprechen, ob weitere Bildformate neben JPG, PNG oder JPEG angenommen werden sollen

            BufferedImage bild = ImageIO.read(new File(pfadZumKartenbild));
            ByteArrayOutputStream byteStreamDesBildes = new ByteArrayOutputStream();
            ImageIO.write(bild, "png", byteStreamDesBildes);
            this.kartenbild = byteStreamDesBildes.toByteArray();

        } catch (IOException ioException){

            /*
            * TODO Fallback-Verhalten implementieren für den Fall, dass beim Einlesen des Bildes etwas schief läuft
            * TODO Besprechen, was als Fallback-Verhalten genommen werden soll
            *     Möglichkeit 1: Es wird ein durchsichtiges 1x1 PNG eingesetzt
            *     Möglichkeit 2: Es wird ein Ersatzbild, was den Programmdateien beiliegt, eingesetzt
            *     Möglichkeit 3: Es wird eine Fehlermeldung des Types "Bild konnte nicht eingelesen werden" produziert
            * */


        }

    }


    public long getKarteID() {
        return this.karteID;
    }

    public String getKartenname() {
        return this.kartenname;
    }

    public Seltenheit getSeltenheit() {
        return this.seltenheit;
    }

    public double getAngriffspunkte() {
        return this.angriffspunkte;
    }

    public double getVerteidigungspunkte() {
        return this.verteidigungspunkte;
    }

    public String getBeschreibung() {
        return this.beschreibung;
    }

    /*
    * Achtung: Diese Methode gibt die Bytes des Bilds als Byte-Array zurück
    * */
    public byte[] getKartenbild() {
        return this.kartenbild;
    }


    public void setKartenname(String kartenname) {
        this.kartenname = kartenname;
    }

    public void setSeltenheit(Seltenheit seltenheit) {
        this.seltenheit = seltenheit;
    }

    public void setAngriffspunkte(double angriffspunkte) {
        this.angriffspunkte = angriffspunkte;
    }

    public void setVerteidigungspunkte(double verteidigungspunkte) {
        this.verteidigungspunkte = verteidigungspunkte;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    /*
    * Achtung: diese Methode nimmt das durch IO Streams umgewandelte Bild
    * als Byte-Array an, nicht direkt das BufferedImage.
    * Wenn von außen diese Methode aufgerufen wird, muss man das Bild vorher in einen Byte-Array umgewandelt haben.
    * */
    public void setKartenbild(byte[] kartenbild) {
        this.kartenbild = kartenbild;
    }


    @Override
    public String toString(){
        return String.format("Karte [ID:%d, Name:%s, Seltenheit:%s, Angriffspunkte:%.0f, Verteidigungspunkte:%.0f, Beschreibung:%s]",
               this.karteID,  this.kartenname, this.seltenheit, this.angriffspunkte, this.verteidigungspunkte, this.beschreibung);
    }


    /*
    * Zwei Karten sind gleich, wenn alle ihre Parameter übereinstimmen.
    * */
    @Override
    public boolean equals(Object andereKarte){

        /*
        * Definition: Kein Objekt ist gleich der NULL-Referenz
        * */
        if (andereKarte == null){
            return false;
        }

        /*
        * Eine Karte kann niemals gleich einem nicht-Karte-Objekt sein
        * */
        if(!(andereKarte instanceof Karte)){
            return false;
        }

        /*
        * Da hier nun ausgeschlossen ist, dass das andere Objekt keine Karte ist
        * können die Karte-Getter benutzt werden, um die Werte zu vergleichen
        * */
        return

                /*
                * Referenztypen wie String werden mit der equals-Methode verglichen
                * */
                this.kartenname.equals(((Karte) andereKarte).getKartenname()) &&
                this.seltenheit.equals(((Karte) andereKarte).getSeltenheit()) &&

                /*
                * Doubles können mit "==" verglichen werden
                * */
                this.verteidigungspunkte == ((Karte) andereKarte).getVerteidigungspunkte() &&
                this.angriffspunkte == ((Karte) andereKarte).getAngriffspunkte() &&
                this.beschreibung.equals(((Karte) andereKarte).getBeschreibung()) &&

                /*
                * Die Byte-Arrays für die Bilder werden mit Arrays.equals(ArrayA, ArrayB) verglichen
                * */
                Arrays.equals(this.kartenbild, ((Karte) andereKarte).getKartenbild());



    }

}
