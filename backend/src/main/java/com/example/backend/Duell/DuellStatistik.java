package com.example.backend.Duell;

import com.example.backend.karten.Karte;
import com.example.backend.karten.Seltenheit;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;


public class DuellStatistik {
    @Getter
    @Setter
    double damageDealt;
    List<Karte> sacrificedCards;
    List<Karte> playedCards;

    public DuellStatistik() {
        this.damageDealt = 0;
        this.sacrificedCards = new ArrayList<>();
        this.playedCards = new ArrayList<>();
    }

    public void addToPlayed(Karte card) {
        this.playedCards.add(card);
    }

    public void addToSacrificed(Karte card) {
        this.sacrificedCards.add(card);
    }

    public List<Seltenheit> getSacrificedCards() {
        return new ArrayList<>();
    }
}
