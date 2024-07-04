package com.example.backend;

import static java.lang.Double.POSITIVE_INFINITY;
import java.time.LocalDate;
import java.util.Arrays;

import com.example.backend.Duell.Duell;
import com.example.backend.Duell.DuellRepository;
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
    private final DuellRepository duellRepository;

    public DataLoader(Benutzer_Repository benutzerRepository, KarteRepository karteRepository, Deck_Repository deckRepository,
                      DuellRepository duellRepository) {
        this.benutzerRepository = benutzerRepository;
        this.karteRepository = karteRepository;
        this.deckRepository = deckRepository;
        this.duellRepository = duellRepository;

    }

    @Override
    public void run(String... args) throws Exception {
        // Benutzer und Freundschaften
        Benutzer benutzerA = new Benutzer("TestUser1", "Test", "User", "test@gibts.nicht", LocalDate.now(), "1", false, "");
        Benutzer benutzerB = new Benutzer("Admin", "Admin", "Admin", "admin@gibts.nicht", LocalDate.now(), "1", true, "");
        Benutzer benutzerC = new Benutzer("Joe82", "Joe", "Doe", "joe@gibts.nicht", LocalDate.now(), "1", false, "");
        Benutzer benutzerD = new Benutzer("S_Snape_4711", "Peter", "Doe", "peterdoe@gibts.nicht", LocalDate.now(), "1", false, "");

        benutzerRepository.save(benutzerA);
        benutzerRepository.save(benutzerB);
        benutzerRepository.save(benutzerC);
        benutzerRepository.save(benutzerD);

        benutzerA.getFriendList().add(benutzerB);
        benutzerB.getFriendList().add(benutzerA);
        benutzerA.getFriendList().add(benutzerC);
        benutzerC.getFriendList().add(benutzerA);
        benutzerD.getFriendList().add(benutzerB);
        benutzerB.getFriendList().add(benutzerD);

        benutzerRepository.save(benutzerA);
        benutzerRepository.save(benutzerB);
        benutzerRepository.save(benutzerC);
        benutzerRepository.save(benutzerD);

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
     
        karteRepository.saveAll(Arrays.asList(oDeus, mage, knight, peasant, card5, card6, card7, card8, card9, card10, 
            card11, card12, card13, card14, card15, card16, card17, card18, card19, card20, card21, card22, card23, 
            card24, card25, card26));

        // Decks
        Deck deck = new Deck();
        deck.setBenutzerID(benutzerA.getId());
        deck.setName("TestDeck");
        deck.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card5, card6, card7, card8, card9, card10));
        Deck deck2 = new Deck();
        deck2.setBenutzerID(benutzerB.getId());
        deck2.setName("TestDeck2");
        deck2.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card11, card12, card13, card14, card15, card16));
        Deck deck3 = new Deck();
        deck3.setBenutzerID(benutzerA.getId());
        deck3.setName("TestDeck3");
        deck3.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card17, card18, card19, card20, card21,card11));
        Deck deck4 = new Deck();
        deck4.setBenutzerID(benutzerB.getId());
        deck4.setName("TestDeck4");
        deck4.getKarten().addAll(Arrays.asList(oDeus, mage, knight, peasant, card23, card24, card25, card26,card22,card7));

        deckRepository.save(deck);
        deckRepository.save(deck2);
        deckRepository.save(deck3);
        deckRepository.save(deck4);



        Duell duellA = new Duell(benutzerA.getId(), benutzerC.getId());
        Duell duellB = new Duell(benutzerB.getId(), benutzerC.getId());
        Duell duellC = new Duell(benutzerC.getId(), benutzerD.getId());
        Duell duellD = new Duell(benutzerB.getId(), benutzerA.getId());
        Duell duellE = new Duell(benutzerC.getId(), benutzerB.getId());
        Duell duellF = new Duell(benutzerD.getId(), benutzerA.getId());
        Duell duellG = new Duell(benutzerC.getId(), benutzerA.getId());
        Duell duellH = new Duell(benutzerD.getId(), benutzerC.getId());
        Duell duellI = new Duell(benutzerD.getId(), benutzerB.getId());
        Duell duellJ = new Duell(benutzerD.getId(), benutzerA.getId());

        duellRepository.save(duellA);
        duellRepository.save(duellB);
        duellRepository.save(duellC);
        duellRepository.save(duellD);
        duellRepository.save(duellE);
        duellRepository.save(duellF);
        duellRepository.save(duellG);
        duellRepository.save(duellH);
        duellRepository.save(duellI);
        duellRepository.save(duellJ);



        duellA.setWinner(duellA.getBenutzerA());
        duellA.setLoser(duellA.getBenutzerB());
        duellA.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
        duellA.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_VERLOREN);
        duellA.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, 150);
        duellA.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, -75);
        duellA.setRunning(false);

        duellB.setWinner(duellA.getBenutzerA());
        duellB.setLoser(duellA.getBenutzerB());
        duellB.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
        duellB.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_VERLOREN);
        duellB.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, 120);
        duellB.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, -60);
        duellB.setRunning(false);

        duellD.setWinner(duellA.getBenutzerB());
        duellD.setLoser(duellA.getBenutzerA());
        duellD.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_VERLOREN);
        duellD.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
        duellD.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, -80);
        duellD.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, 160);
        duellD.setRunning(false);

        duellG.setWinner(duellA.getBenutzerA());
        duellG.setLoser(duellA.getBenutzerB());
        duellG.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
        duellG.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_VERLOREN);
        duellG.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, 100);
        duellG.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, -50);
        duellG.setRunning(false);

        duellI.setWinner(duellA.getBenutzerB());
        duellI.setLoser(duellA.getBenutzerA());
        duellI.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_VERLOREN);
        duellI.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
        duellI.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, -70);
        duellI.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, 140);
        duellI.setRunning(false);

        duellRepository.save(duellA);
        duellRepository.save(duellB);
        duellRepository.save(duellC);
        duellRepository.save(duellD);
        duellRepository.save(duellE);
        duellRepository.save(duellF);
        duellRepository.save(duellG);
        duellRepository.save(duellH);
        duellRepository.save(duellI);
        duellRepository.save(duellJ);

        for(int i=0; i<10; i++){

            Benutzer gegner = switch(i%3){
                case 0 -> benutzerC;
                case 1 -> benutzerD;
                case 2 -> benutzerA;

                /* Dies wird nie ausgewählt durch die Natur des Modulo-Operators,
                 * aber die Natur des Modulo-Operators wird vom Compiler nicht erkannt
                 */
                default -> null; };

            Duell duell = new Duell(benutzerA.getId(), gegner.getId());
            duellRepository.save(duell);

            duell.setWinner(i%2 == 0 ? duell.getBenutzerA() : duell.getBenutzerB());
            duell.setLoser(i%2 == 0 ? duell.getBenutzerB() : duell.getBenutzerA());
            duell.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_GEWINNSTATUS, i%2 == 0 ? Duell.GEWINNSTATUS_GEWONNEN : Duell.GEWINNSTATUS_VERLOREN);
            duell.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_GEWINNSTATUS, i%2 == 0 ? Duell.GEWINNSTATUS_VERLOREN : Duell.GEWINNSTATUS_GEWONNEN);
            duell.getDuellstatistikBenutzerA().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, (i%2 == 0 ? 1 : -2) * (100 + 10*i));
            duell.getDuellstatistikBenutzerB().set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, (i%2 == 0 ? -2 : 1) * (100 + 10*i));
            duell.setRunning(false);
            duellRepository.save(duell);

        }



    }



}
