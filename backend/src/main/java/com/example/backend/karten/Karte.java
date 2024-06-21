package com.example.backend.karten;

import jakarta.persistence.*;

@Entity
public class Karte {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "karteID")
    private long karteID;

    @Column(name = "kartenname")
    private String kartenname;

    @Column(name = "seltenheit")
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
    @Column(name = "angriffspunkte")
    private double angriffspunkte;

    /*
     * Analog zu der Karte aus der Aufgabenstellung
     * erscheint es logisch, dass es theoretisch eine Karte geben kann,
     * die dadurch, dass sie unendlich Verteidigung hat,
     * nicht getötet werden kann.
     * */
    @Column(name = "verteidigungspunkte")
    private double verteidigungspunkte;

    @Column(name = "beschreibung")
    private String beschreibung;

    @Lob
    @Column(name = "dateiname")
    private String dateiname;

    protected Karte() {
    }

    public Karte(String kartenname, Seltenheit seltenheit, double angriffspunkte,
                 double verteidigungspunkte, String beschreibung, String dateiname) {

        this.kartenname = kartenname;
        this.seltenheit = seltenheit;
        this.angriffspunkte = angriffspunkte;
        this.verteidigungspunkte = verteidigungspunkte;
        this.beschreibung = beschreibung;
        this.dateiname = dateiname;

    }

    public Karte clone() {
        try {
            return (Karte) super.clone();
        } catch (CloneNotSupportedException e) {
            System.out.println(e.getMessage());
        }
        return null;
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

    public String getDateiname() {
        return this.dateiname;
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

    public void setDateiname(String dateiname) {
        this.dateiname = dateiname;
    }


    @Override
    public String toString() {
        return String.format("Karte [ID:%d, Name:%s, Seltenheit:%s, Angriffspunkte:%.0f, Verteidigungspunkte:%.0f, Beschreibung:%s, Ort des Bilds im Server:%s]",
                this.karteID, this.kartenname, this.seltenheit,
                this.angriffspunkte, this.verteidigungspunkte, this.beschreibung,
                this.dateiname);
    }


    /*
     * Zwei Karten sind gleich, wenn alle ihre Parameter übereinstimmen.
     * */
    @Override
    public boolean equals(Object andereKarte) {

        /*
         * Definition: Kein Objekt ist gleich der NULL-Referenz
         * */
        if (andereKarte == null) {
            return false;
        }

        /*
         * Eine Karte kann niemals gleich einem nicht-Karte-Objekt sein
         * */
        if (!(andereKarte instanceof Karte)) {
            return false;
        }

        /*
         * Da hier nun ausgeschlossen ist, dass das andere Objekt keine Karte ist
         * können die Karte-Getter benutzt werden, um die Werte zu vergleichen
         * Primitive Dateitypen (hier: double) werden mit == verglichen,
         * während Referenztypen (hier: String und Seltenheit-Enum) mit der equals-Methode verglichen werden
         * */
        return this.kartenname.equals(((Karte) andereKarte).getKartenname()) &&
                this.seltenheit.equals(((Karte) andereKarte).getSeltenheit()) &&
                this.verteidigungspunkte == ((Karte) andereKarte).getVerteidigungspunkte() &&
                this.angriffspunkte == ((Karte) andereKarte).getAngriffspunkte() &&
                this.beschreibung.equals(((Karte) andereKarte).getBeschreibung()) &&
                this.dateiname.equals(((Karte) andereKarte).getDateiname());


    }

}
