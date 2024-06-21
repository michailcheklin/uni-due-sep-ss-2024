package com.example.backend;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;
import com.example.backend.Decks.Deck;
import com.example.backend.Decks.Deck_Repository;
import com.example.backend.karten.Karte;
import com.example.backend.karten.KarteRepository;
import com.example.backend.karten.Seltenheit;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;

import static java.lang.Double.POSITIVE_INFINITY;

@Component
public class DataLoader implements CommandLineRunner {

    private final String gedicht = "O Deus Klaus, tu es stella noctis,\nTuum risum splendorem habet lunae argenteae.\nIn oculis tuis flamma lucet,\nMagica, quae me captivat sine resistendo.";

    private final Benutzer_Repository benutzerRepository;
    private final KarteRepository karteRepository;
    private final Deck_Repository deckRepository;
    //private final Deck_Service deckService;

    public DataLoader(Benutzer_Repository benutzerRepository, KarteRepository karteRepository, Deck_Repository deckRepository) {
        this.benutzerRepository = benutzerRepository;
        this.karteRepository = karteRepository;
        this.deckRepository = deckRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Load initial data into the database
        // Benutzer und Freundschaften
        Benutzer benutzerA = new Benutzer("TestUser1", "Test", "User", "test@gibts.nicht", LocalDate.now(), "1", false, "");
        Benutzer benutzerB = new Benutzer("Admin", "Admin", "Admin", "admin@gibts.nicht", LocalDate.now(), "1", true, "");
        benutzerRepository.save(benutzerA);
        benutzerRepository.save(benutzerB);
        benutzerA.getFriendList().add(benutzerB);
        benutzerB.getFriendList().add(benutzerA);
        benutzerRepository.save(benutzerA);
        benutzerRepository.save(benutzerB);

        // Karten
        Karte oDeus = new Karte("O Deus Klaus", Seltenheit.LEGENDAER, POSITIVE_INFINITY, 0, gedicht, "ODeusKlaus.jpg");
        Karte mage = new Karte("Die Magierin", Seltenheit.LEGENDAER, 5, 3, "Nach dem Triumph des Befleckten über Radagon von der Goldenen Ordnung läutete sie das Zeitalter der Sterne ein", "Witch.jpg");
        Karte knight = new Karte("Der Befleckte", Seltenheit.SELTEN, 3, 1, "Von den Zwischenlanden verstoßen und ohne Gnade, waren sie auf der Suche, die Splitter nach der Zertrümmerung zu vereinen", "Knight.jpg");
        Karte peasant = new Karte("Bauer von Sturmschleier", Seltenheit.NORMAL, 1, 0, "Wohl kaum mehr als ein Stolperstein im Weg des Befleckten, dazu verdammt in Godrick verpflanzt zu werden", "Peasant.jpg");
        karteRepository.save(oDeus);
        karteRepository.save(mage);
        karteRepository.save(knight);
        karteRepository.save(peasant);

        // Decks
        Deck deck = new Deck();
        deck.setBenutzerID(benutzerA.getId());
        deck.setName("TestDeck");
        deck.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant));
        Deck deck2 = new Deck();
        deck2.setBenutzerID(benutzerB.getId());
        deck2.setName("TestDeck2");
        deck2.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant));
        Deck deck3 = new Deck();
        deck3.setBenutzerID(benutzerA.getId());
        deck3.setName("TestDeck3");
        deck3.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant));
        Deck deck4 = new Deck();
        deck4.setBenutzerID(benutzerB.getId());
        deck4.setName("TestDeck4");
        deck4.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant));
        deckRepository.save(deck);
        deckRepository.save(deck2);
        deckRepository.save(deck3);
        deckRepository.save(deck4);
    }
}
