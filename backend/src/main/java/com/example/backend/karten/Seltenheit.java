package com.example.backend.karten;

import com.example.backend.Duell.Duell;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum Seltenheit {
    NORMAL, SELTEN, LEGENDAER;

    @Override
    public String toString() {
        return switch (this) {
            case NORMAL -> "Normal";
            case SELTEN -> "Selten";
            case LEGENDAER -> "Legendär";
            /*
            * Da "this" in diesem Enum nur die drei Werte
            * NORMAL, SELTEN und LEGENDAER annehmen kann,
            * entfällt der default Branch im enhanced Switch statement
            * */
        };
    }

    /*
    * Die JsonCreator-Annotation wird verwendet, um
    * einen Parser in die Deserialisierung des JSON-Bodys
    * zwischenzuschalten, um den Wert an einen Datentypen anzupassen
    * */
    @JsonCreator
    public static Seltenheit parse(String input){
        input = input.toLowerCase();

        return switch(input){
            case "normal" -> NORMAL;
            case "selten"-> SELTEN;
            case "legendaer", "legendär" -> LEGENDAER;
            default -> NORMAL;
        };
    }

    public static int schluesselFuerGeopferteKartenStatistik(Seltenheit seltenheit){
        return switch (seltenheit) {
            case NORMAL -> Duell.SCHLUESSEL_NORMALE_KARTEN_GEOPFERT;
            case SELTEN -> Duell.SCHLUESSEL_SELTENE_KARTEN_GEOPFERT;
            case LEGENDAER -> Duell.SCHLUESSEL_LEGENDAERE_KARTEN_GEOPFERT;
        };
    }

    public static int schluesselFuerGespielteKartenStatistik(Seltenheit seltenheit){
        return switch (seltenheit) {
            case NORMAL -> Duell.SCHLUESSEL_NORMALE_KARTEN_GESPIELT;
            case SELTEN -> Duell.SCHLUESSEL_SELTENE_KARTEN_GESPIELT;
            case LEGENDAER -> Duell.SCHLUESSEL_LEGENDAERE_KARTEN_GESPIELT;
        };
    }

}
