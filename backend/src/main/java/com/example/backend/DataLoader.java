package com.example.backend;

import static java.lang.Double.POSITIVE_INFINITY;
import java.time.LocalDate;
import java.util.Arrays;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;
import com.example.backend.Decks.Deck;
import com.example.backend.Decks.Deck_Repository;
import com.example.backend.karten.Karte;
import com.example.backend.karten.KarteRepository;
import com.example.backend.karten.Seltenheit;

@Component
public class DataLoader implements CommandLineRunner {

    private final String gedicht = "O Deus Klaus, tu es stella noctis,\nTuum risum splendorem habet lunae argenteae.\nIn oculis tuis flamma lucet,\nMagica, quae me captivat sine resistendo.";

    private final Benutzer_Repository benutzerRepository;
    private final KarteRepository karteRepository;
    private final Deck_Repository deckRepository;

    public DataLoader(Benutzer_Repository benutzerRepository, KarteRepository karteRepository, Deck_Repository deckRepository) {
        this.benutzerRepository = benutzerRepository;
        this.karteRepository = karteRepository;
        this.deckRepository = deckRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Benutzer und Freundschaften
        Benutzer benutzerA = new Benutzer("TestUser1", "Test", "User", "test@gibts.nicht", LocalDate.now(), "1", false, "");
        Benutzer benutzerB = new Benutzer("TestUser2", "Test", "User", "test1@gibts.nicht", LocalDate.now(), "1", false, "");
        Benutzer benutzerC = new Benutzer("TestUser3", "Test", "User", "test2@gibts.nicht", LocalDate.now(), "1", false, "");
        Benutzer benutzerD = new Benutzer("Admin", "Admin", "Admin", "admin@gibts.nicht", LocalDate.now(), "1", true, "");

        benutzerRepository.save(benutzerA);
        benutzerRepository.save(benutzerB);
        benutzerRepository.save(benutzerC);
        benutzerRepository.save(benutzerD);
        benutzerA.getFriendList().add(benutzerB);
        benutzerB.getFriendList().add(benutzerA);
        benutzerA.getFriendList().add(benutzerC);
        benutzerC.getFriendList().add(benutzerA);
        benutzerRepository.save(benutzerA);
        benutzerRepository.save(benutzerB);
        benutzerRepository.save(benutzerC);

        // Karten
        Karte oDeus = new Karte("O Deus Klaus", Seltenheit.LEGENDAER, POSITIVE_INFINITY, 0, gedicht, "ODeusKlaus.jpg");
        Karte mage = new Karte("Die Magierin", Seltenheit.LEGENDAER, 5, 3, "Nach dem Triumph des Befleckten über Radagon von der Goldenen Ordnung läutete sie das Zeitalter der Sterne ein", "Witch.jpg");
        Karte knight = new Karte("Der Befleckte", Seltenheit.SELTEN, 3, 1, "Von den Zwischenlanden verstoßen und ohne Gnade, waren sie auf der Suche, die Splitter nach der Zertrümmerung zu vereinen", "Knight.jpg");
        Karte peasant = new Karte("Bauer von Sturmschleier", Seltenheit.NORMAL, 1, 0, "Wohl kaum mehr als ein Stolperstein im Weg des Befleckten, dazu verdammt in Godrick verpflanzt zu werden", "Peasant.jpg");

        Karte card5 = new Karte("Karte 5", Seltenheit.NORMAL, 2, 1, "Beschreibung 5", "Peasant.jpg");
        Karte card6 = new Karte("Karte 6", Seltenheit.SELTEN, 4, 2, "Beschreibung 6", "Knight.jpg");
        Karte card7 = new Karte("Karte 7", Seltenheit.LEGENDAER, 6, 3, "Beschreibung 7", "Witch.jpg");
        Karte card8 = new Karte("Karte 8", Seltenheit.NORMAL, 2, 1, "Beschreibung 8", "Peasant.jpg");
        Karte card9 = new Karte("Karte 9", Seltenheit.SELTEN, 4, 2, "Beschreibung 9", "Knight.jpg");
        Karte card10 = new Karte("Karte 10", Seltenheit.LEGENDAER, 6, 3, "Beschreibung 10", "Witch.jpg");
        Karte card11 = new Karte("Karte 11", Seltenheit.NORMAL, 2, 1, "Beschreibung 11", "Peasant.jpg");
        Karte card12 = new Karte("Karte 12", Seltenheit.SELTEN, 4, 2, "Beschreibung 12", "Knight.jpg");
        Karte card13 = new Karte("Karte 13", Seltenheit.LEGENDAER, 6, 3, "Beschreibung 13", "Witch.jpg");
        Karte card14 = new Karte("Karte 14", Seltenheit.NORMAL, 2, 1, "Beschreibung 14", "Peasant.jpg");
        Karte card15 = new Karte("Karte 15", Seltenheit.SELTEN, 4, 2, "Beschreibung 15", "Knight.jpg");
        Karte card16 = new Karte("Karte 16", Seltenheit.LEGENDAER, 6, 3, "Beschreibung 16", "Witch.jpg");
        Karte card17 = new Karte("Karte 17", Seltenheit.NORMAL, 2, 1, "Beschreibung 17", "Peasant.jpg");
        Karte card18 = new Karte("Karte 18", Seltenheit.SELTEN, 4, 2, "Beschreibung 18", "Knight.jpg");
        Karte card19 = new Karte("Karte 19", Seltenheit.LEGENDAER, 6, 3, "Beschreibung 19", "Witch.jpg");
        Karte card20 = new Karte("Karte 20", Seltenheit.NORMAL, 2, 1, "Beschreibung 20", "Peasant.jpg");
        Karte card21 = new Karte("Karte 21", Seltenheit.SELTEN, 4, 2, "Beschreibung 21", "Knight.jpg");
        Karte card22 = new Karte("Karte 22", Seltenheit.LEGENDAER, 6, 3, "Beschreibung 22", "Witch.jpg");
        Karte card23 = new Karte("Karte 23", Seltenheit.NORMAL, 2, 1, "Beschreibung 23", "Peasant.jpg");
        Karte card24 = new Karte("Karte 24", Seltenheit.SELTEN, 4, 2, "Beschreibung 24", "Knight.jpg");
        Karte card25 = new Karte("Karte 25", Seltenheit.LEGENDAER, 6, 3, "Beschreibung 25", "Witch.jpg");
        Karte card26 = new Karte("Karte 26", Seltenheit.NORMAL, 2, 1, "Beschreibung 26", "Peasant.jpg");
        Karte card27 = new Karte("Karte 27", Seltenheit.NORMAL, 299, 1, "Beschreibung 27", "Knight.jpg");

        karteRepository.saveAll(Arrays.asList(oDeus, mage, knight, peasant, card5, card6, card7, card8, card9, card10,
                card11, card12, card13, card14, card15, card16, card17, card18, card19, card20, card21, card22, card23,
                card24, card25, card26, card27));

        // Decks
        Deck deck = new Deck();
        deck.setBenutzerID(benutzerA.getId());
        deck.setName("TestDeck");
        deck.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card5, card6, card7, card8, card9, card10, card27));
        Deck deck2 = new Deck();
        deck2.setBenutzerID(benutzerB.getId());
        deck2.setName("TestDeck2");
        deck2.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card11, card12, card13, card14, card15, card16, card27));
        Deck deck3 = new Deck();
        deck3.setBenutzerID(benutzerA.getId());
        deck3.setName("TestDeck3");
        deck3.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card17, card18, card19, card20, card21, card11, card27));
        Deck deck4 = new Deck();
        deck4.setBenutzerID(benutzerB.getId());
        deck4.setName("TestDeck4");
        deck4.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card23, card24, card25, card26, card22, card7, card27));
        Deck computerDeck = new Deck();
        computerDeck.setBenutzerID((long) -420);
        computerDeck.setName("Computerdeck");
        computerDeck.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card5, card6, card7, card8, card9, card10, card11, card12, card13, card14, card15, card16, card17, card18, card19, card20));

        deckRepository.save(deck);
        deckRepository.save(deck2);
        deckRepository.save(deck3);
        deckRepository.save(deck4);
        deckRepository.save(computerDeck);
    }
}
