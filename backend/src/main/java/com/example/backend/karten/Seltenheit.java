package com.example.backend.karten;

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
}
