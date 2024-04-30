package com.example.backend.karten;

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
}
