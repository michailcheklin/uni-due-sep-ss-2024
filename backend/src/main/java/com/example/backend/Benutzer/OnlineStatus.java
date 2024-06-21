package com.example.backend.Benutzer;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum OnlineStatus {
    ONLINE, IM_DUELL, OFFLINE;

    @Override
    public String toString() {
        return switch (this) {
            case ONLINE -> "Online";
            case IM_DUELL -> "Im Duell";
            case OFFLINE -> "Offline";
            /*
             * Da "this" in diesem Enum nur die oben spezifizierte Werte annehmen kann,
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
    public static OnlineStatus parse(String input){
        input = input.toLowerCase();

        return switch(input){
            case "online" -> ONLINE;
            case "im duell" , "im_duell" -> IM_DUELL;
            case "offline" -> OFFLINE;
            default -> OFFLINE;
        };
    }
}
