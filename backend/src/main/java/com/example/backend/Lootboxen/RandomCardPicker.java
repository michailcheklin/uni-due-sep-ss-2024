package com.example.backend.Lootboxen;

import java.util.List;
import java.util.Random;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.backend.karten.Karte;
import com.example.backend.karten.KarteRepository;
import com.example.backend.karten.Seltenheit;

@Service
public class RandomCardPicker {

    @Autowired
    private KarteRepository karteRepository;

    public Karte getRandomCard(String seltenheitStr) {
        Seltenheit seltenheit;
        try {
            seltenheit = Seltenheit.valueOf(seltenheitStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid card rarity: " + seltenheitStr);
        }

        List<Karte> cards = karteRepository.findBySeltenheit(seltenheit);
        if (cards.isEmpty()) {
            throw new RuntimeException("No cards of rarity: " + seltenheit);
        }
        Random rand = new Random();
        return cards.get(rand.nextInt(cards.size()));
    }
}