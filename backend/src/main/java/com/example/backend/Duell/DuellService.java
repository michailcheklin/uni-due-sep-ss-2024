package com.example.backend.Duell;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;
import java.util.ArrayList;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import com.example.backend.Benutzer.Benutzer_Repository;
import com.example.backend.Benutzer.Benutzer_Service;
import com.example.backend.Decks.Deck;
import com.example.backend.Decks.Deck_Repository;
import com.example.backend.Decks.Deck_Service;
import com.example.backend.GenericWebSocket.GSocketMessage;
import com.example.backend.GenericWebSocket.GSocketMessageType;
import com.example.backend.GenericWebSocket.GSocketService;
import com.example.backend.Livestream.LivestreamService;
import com.example.backend.karten.Karte;
import com.example.backend.karten.KarteRepository;
import com.example.backend.karten.Seltenheit;
import com.example.backend.tournament.TournamentController;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;

@Service
public class DuellService {

    public final BiMap<Long, String> userIdToSessionId = HashBiMap.create();

    DuellMessageHandler messageHandler;

    private final DuellRepository duellRepository;

    @Autowired
    private LivestreamService livestreamService;

    @Autowired
    private Benutzer_Service benutzer_Service;

    @Autowired
    GSocketService gSocketService;

    @Autowired
    private TournamentController tournamentController;

    @Autowired
    private Benutzer_Repository benutzerRepository;
    @Autowired
    private KarteRepository karteRepository;
    @Autowired
    private Deck_Service deck_Service;

    @Autowired
    public DuellService(@Lazy @Qualifier("messageHandlerDuell") DuellMessageHandler messageHandler,
            DuellRepository duellRepository) {
        this.messageHandler = messageHandler;
        this.duellRepository = duellRepository;
    }

    public void handleDuellMessage(DuellMessage msg, WebSocketSession session)
            throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree("{}");
        if (!EnumSet.of(DuellMessageType.HELLO).contains(msg.type)) {
            try {
                root = mapper.readTree(msg.content);
            } catch (JsonProcessingException e) {
                System.out.println(e.getMessage());
                try {
                    session.sendMessage(new TextMessage("Ungültiger JSON-Content: \n" + msg.content));
                } catch (IOException e1) {
                    System.out.println("Error Sending Error");
                    System.out.println(e1.getMessage());
                }
                System.out.println("Error Processing JSON:" + msg.content);
                return;
            }
        }
        switch (msg.type) {
            case END_TURN -> {
                System.out.println("End Turn");
                onEndTurn(root.get("duellID").asLong());
            }
            case DRAW_CARD -> {
                System.out.println("Draw Card");
                onDrawCard(userIdToSessionId.inverse().get(session.getId()));
            }
            case PLAY_CARD -> {
                System.out.println("Play Card");
                long userId = userIdToSessionId.inverse().get(session.getId());
                long cardId = root.get("cardID").asLong();
                Long[] sacrificedCards = mapper.convertValue(root.get("sacrificedCards"), Long[].class);
                playCard(userId, cardId, sacrificedCards);
            }
            case ATTACK_CARD -> {
                System.out.println("Attack Card");
                long userId = userIdToSessionId.inverse().get(session.getId());
                attackCard(userId, root.get("attackID").asLong(), root.get("cardID").asLong());
            }
            case ATTACK_PLAYER -> {
                System.out.println("Attack Player");
                long userId = userIdToSessionId.inverse().get(session.getId());
                attackPlayer(userId, root.get("cardID").asLong());
            }
            case SACRIFICE_CARD -> {
                System.out.println("Sacrifice Card");
                long userId = userIdToSessionId.inverse().get(session.getId());
                long cardId = root.get("cardID").asLong();
                onSacrificeCard(userId, cardId);
            }

            case START_DUEL -> {
                System.out.println("Start Duell");
                startNewDuel(root.get("userAID").asLong(), root.get("userBID").asLong());
            }
            case FORFEIT -> {
                System.out.println("Give up");
                this.forfeit(session.getId());
            }

            case END_DUELL -> {
                System.out.println("End duel");
                this.endDuel(root.get("duelID").asLong());
            }

            case HELLO -> onHello(msg, session.getId());

            default -> throw new RuntimeException("Unknown Duell Type: " + msg.type);
        }
        Long duellId = getDuellByUserId(userIdToSessionId.inverse().get(session.getId())).getDuellId();
        livestreamService.broadcast(duellId, msg);
        // DuellMessage dbgReturn = new DuellMessage(DuellMessageType.DBG, "Message
        // received");
        // this.messageHandler.sendMessage(session, dbgReturn);
    }

    private void onSacrificeCard(long userId, long cardId) {
        Duell duell = getDuellByUserId(userId);
        if (duell == null) {
            System.out.println("Duell not found");
            return;
        }
        List<Karte> playfield;
        if (duell.getBenutzerA() == userId)
            playfield = duell.getBenutzerASpielfeld();
        else
            playfield = duell.getBenutzerBSpielfeld();
        if (playfield.isEmpty()) {
            System.out.println("There is no Card on the Playfield to sacrifice");
            return;
        }
        Karte sacrificedCard = playfield.stream().filter(karte -> karte.getKarteID() == cardId).findFirst().get();
        playfield.remove(sacrificedCard);
        try {
            sendToEnemy(duell, new DuellMessage(DuellMessageType.SACRIFICE_CARD,
                    new ObjectMapper().writeValueAsString(sacrificedCard)));
        } catch (JsonProcessingException e) {
            System.out.println(e.getMessage());
        }

    }

    private void onDrawCard(Long userID) {
        Duell duell = getDuellByUserId(userID);
        if (duell == null) {
            System.out.println("Duell not found");
            return;
        }
        List<Karte> deck;
        boolean isUserA = duell.getBenutzerA() == userID;
        if (isUserA) {
            deck = duell.getBenutzerADeck();
        } else {
            deck = duell.getBenutzerBDeck();
        }
        if (deck.isEmpty()) {
            System.out.println("Deck ist leer");
            return;
        }
        int index = (int) (Math.random() * deck.size());
        Karte card = deck.get(index);
        deck.remove(index);
        if (isUserA)
            duell.getBenutzerAHand().add(card);
        else
            duell.getBenutzerBHand().add(card);
        try {
            sendToPlayer(duell,
                    new DuellMessage(DuellMessageType.DRAW_CARD, new ObjectMapper().writeValueAsString(card)));
        } catch (JsonProcessingException e) {
            System.out.println(e.getMessage());
        }
        duellRepository.save(duell);
    }

    private void onHello(DuellMessage msg, String sessionId) throws JsonProcessingException {
        System.out.println("Hello from Player " + msg.content);
        this.userIdToSessionId.put(Long.valueOf(msg.content), sessionId);
        Duell duell = getDuellByUserId(Long.parseLong(msg.content));
        this.messageHandler.sendMessage(sessionId, new DuellMessage(DuellMessageType.END_TURN, new ObjectMapper().writeValueAsString(duell.getBenutzerA())));
    }

    private void onEndTurn(Long duellId) throws JsonProcessingException {
        Duell duel = duellRepository.findById(duellId).orElseThrow(NoSuchElementException::new);
        long playerID;
        if (duel.getTurn() == 0) {
            duel.setTurn(1);
            playerID = duel.getBenutzerB();
        } else {
            duel.setTurn(0);
            playerID = duel.getBenutzerA();
        }
        this.sendToAllPlayers(duel,
                new DuellMessage(DuellMessageType.END_TURN, new ObjectMapper().writeValueAsString(playerID)));
        this.duellRepository.save(duel);
        if (playerID == -420) {
            // Hier Computerlogik einfügen
            // Karte Ziehen
            this.onDrawCard(Long.valueOf(-420));
            System.out.println("Computer zieht Karte");
            boolean cardPlayed = false;
            // Wenn Seltenheit Normal: Karte spielen
            for (Karte karte : duel.getBenutzerBHand()) {
                if (karte.getSeltenheit() == Seltenheit.NORMAL) {
                    playCard(playerID, karte.getKarteID(), new Long[0]);
                    System.out.println("Computer hat Normale Karte gespielt");
                    cardPlayed = true;
                    break;
                }
            }
            // Sonst check, ob genug Karten niedrigerer Seltenheit zum opfern -> Karten
            // opfern und seltenere Karte spielen
            if (!cardPlayed) {
                Map<Seltenheit, Long> haeufigkeitenSpielfeld = duel.getBenutzerBSpielfeld().stream().collect(Collectors.groupingBy(Karte::getSeltenheit, Collectors.counting()));
                Map<Seltenheit, Long> haeufigkeitenHandkarten = duel.getBenutzerBHand().stream().collect(Collectors.groupingBy(Karte::getSeltenheit, Collectors.counting()));
                for (Seltenheit seltenheit : Seltenheit.values()) {
                    haeufigkeitenSpielfeld.putIfAbsent(seltenheit, (long) 0);
                    haeufigkeitenHandkarten.putIfAbsent(seltenheit, (long) 0);
                }
                List<Long> sacrificedCards = new ArrayList<Long>();
                if (haeufigkeitenSpielfeld.get(Seltenheit.NORMAL) > 1) {
                    if (haeufigkeitenHandkarten.get(Seltenheit.SELTEN) > 0) {
                        for (Karte karte : duel.getBenutzerBSpielfeld()) {
                            if (karte.getSeltenheit() == Seltenheit.NORMAL) {
                                this.onSacrificeCard(playerID, karte.getKarteID());
                                sacrificedCards.add(karte.getKarteID());
                            }
                            if (sacrificedCards.size() > 1) {
                                break;
                            }
                        }
                        this.playCard(playerID, duel.getBenutzerBHand().stream().filter(karte -> karte.getSeltenheit() == Seltenheit.SELTEN).map(karte -> karte.getKarteID()).findFirst().get(), sacrificedCards.toArray(new Long[sacrificedCards.size()]));
                        cardPlayed = true;
                    } else if (haeufigkeitenHandkarten.get(Seltenheit.LEGENDAER) > 0 && haeufigkeitenSpielfeld.get(Seltenheit.NORMAL) + haeufigkeitenSpielfeld.get(Seltenheit.SELTEN) > 2) {
                        for (Karte karte : duel.getBenutzerBSpielfeld()) {
                            if (karte.getSeltenheit() == Seltenheit.NORMAL || karte.getSeltenheit() == Seltenheit.SELTEN) {
                                this.onSacrificeCard(playerID, karte.getKarteID());
                                sacrificedCards.add(karte.getKarteID());
                            }
                            if (sacrificedCards.size() > 2) {
                                break;
                            }
                        }
                        this.playCard(playerID, duel.getBenutzerBHand().stream().filter(karte -> karte.getSeltenheit() == Seltenheit.LEGENDAER).map(karte -> karte.getKarteID()).findFirst().get(), sacrificedCards.toArray(new Long[sacrificedCards.size()]));
                        cardPlayed = true;
                    }
                }
            }
            // Dann angreifen, erst Karten, sonst Spieler
            if (duel.getBenutzerBSpielfeld().size() > 0) {
                Karte angriffsKarte = duel.getBenutzerBSpielfeld().stream().max(Comparator.comparingDouble(Karte::getAngriffspunkte)).get();
                if (duel.getBenutzerASpielfeld().size() > 0) {
                    this.attackCard(playerID, angriffsKarte.getKarteID(), duel.getBenutzerASpielfeld().get(0).getKarteID());
                } else {
                    this.attackPlayer(playerID, angriffsKarte.getKarteID());
                }
            }
            // Dann Zug beenden
            this.onEndTurn(duellId);
        }
    }

    public Duell startNewDuel(long requesterID, long challengedID) throws JsonProcessingException {
        System.out.println("Requester: " + requesterID + " Challenged: " + challengedID);
        boolean userAExists = benutzerRepository.existsById(requesterID);
        boolean userBExists = benutzerRepository.existsById(challengedID);
        if (!userAExists || !userBExists && challengedID != -420) {
            throw new IllegalArgumentException("Einer oder beide Benutzer nicht gefunden");
        }
        // DUELL HERAUSFORDERUNG
        String userName = benutzer_Service.findeBenutzerById(challengedID).getBenutzername();
        if (challengedID != 420) {
            gSocketService.sendMessage(requesterID, new GSocketMessage(GSocketMessageType.DUELL_ACCEPT, userName));
            System.out.println("DUELL AKZEPTIEREN GESENDET");

        }
        Duell duel = new Duell(requesterID, challengedID);
        // this.sendToAllPlayers(duel, new DuellMessage(DuellMessageType.START_DUEL, new
        // ObjectMapper().writeValueAsString(duel)));
        duellRepository.save(duel);
        System.out.println("Duell gestartet: " + requesterID + challengedID);
        if (challengedID == -420) {
            List<Karte> deck = new ArrayList<Karte>(this.deck_Service.userDecks(-420L).get(0).getKarten());
            this.setUserDeck(-420L, deck);
            System.out.println("Computer hat Deck ausgewählt");
        }
        return duellRepository.save(duel);
    }

    public Duell getDuelById(long duelId) {
        return duellRepository.findById(duelId).orElse(null);
    }

    @Transactional(readOnly = true)
    public Duell getDuellByUserId(long userId) {
        List<Duell> userDuells = duellRepository.findByUserId(userId);
        List<Duell> foundDuells = userDuells.stream().filter(duell -> duell.isRunning()).toList();
        assert (foundDuells.size() == 1);
        return foundDuells.get(0);
    }

    public List<Duell> getAlleDuelle() {
        return duellRepository.findAll();
    }

    @Transactional
    public void endDuel(long duelId) throws JsonProcessingException {
        Duell duel = duellRepository.findById(duelId)
                .orElseThrow(() -> new IllegalArgumentException("Duell nicht gefunden"));

        /* B hat gewonnen */
        if (duel.getLifePointsA() < 0) {
            duel.setLoser(duel.getBenutzerA());
            duel.setWinner(duel.getBenutzerB());

            List<Integer> neueStatistiken = new ArrayList<>();
            neueStatistiken.addAll(duel.getDuellstatistikBenutzerB());
            neueStatistiken.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
            duel.setDuellstatistikBenutzerB(neueStatistiken);

            duel.setRunning(false);
            this.sendToAllPlayers(duel, new DuellMessage(DuellMessageType.FORFEIT,
                    new ObjectMapper().writeValueAsString(duel.getWinner())));
            try {
                tournamentController.whoWon(duel.getBenutzerB(), duel.getBenutzerA());
            } catch (Exception e) {

            }
            duellRepository.save(duel);
        }

        /* A hat gewonnen */
        if (duel.getLifePointsB() < 0) {
            duel.setLoser(duel.getBenutzerA());
            duel.setWinner(duel.getBenutzerB());
            duel.setRunning(false);
            this.sendToAllPlayers(duel, new DuellMessage(DuellMessageType.FORFEIT,
                    new ObjectMapper().writeValueAsString(duel.getWinner())));
            try {
                tournamentController.whoWon(duel.getBenutzerA(), duel.getBenutzerB());
            } catch (Exception e) {

            }

            duellRepository.save(duel);
        }

        /*
         * SEP-Coins-Vergabe
         */
        boolean spielerAHatGewonnen = duel.getWinner() == duel.getBenutzerA();
        this.benutzer_Service.gebeSEPCoins(duel.getBenutzerA(), Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);

        List<Integer> neueStatistiken = new ArrayList<>();
        if (spielerAHatGewonnen) {
            neueStatistiken.addAll(duel.getDuellstatistikBenutzerA());
            neueStatistiken.set(Duell.SCHLUESSEL_SEP_COIN_BELOHNUNG, Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);
            duel.setDuellstatistikBenutzerA(neueStatistiken);
        } else {
            neueStatistiken.addAll(duel.getDuellstatistikBenutzerB());
            neueStatistiken.set(Duell.SCHLUESSEL_SEP_COIN_BELOHNUNG, Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);
            duel.setDuellstatistikBenutzerB(neueStatistiken);
        }

        /*
         * Leaderboardpunktevergabe
         */
        int playerALeaderboardPunkte = this.benutzer_Service.findeBenutzerById(duel.getBenutzerA()).getLeaderboardPunkte();
        int playerBLeaderboardPunkte = this.benutzer_Service.findeBenutzerById(duel.getBenutzerB()).getLeaderboardPunkte();
        int leaderboardpunktbelohnungGewinner = Math.max(50, playerBLeaderboardPunkte - playerALeaderboardPunkte);
        int leaderboardpunktbelohnungVerlierer = -Math.max(50, playerBLeaderboardPunkte - playerALeaderboardPunkte) / 2;

        this.benutzer_Service.gebeLeaderboardpunkte(duel.getBenutzerA(), leaderboardpunktbelohnungGewinner);
        this.benutzer_Service.gebeLeaderboardpunkte(duel.getBenutzerB(), leaderboardpunktbelohnungVerlierer);

        List<Integer> neueStatistikenSpielerA = new ArrayList<>(duel.getDuellstatistikBenutzerA());
        List<Integer> neueStatistikenSpielerB = new ArrayList<>(duel.getDuellstatistikBenutzerB());

        if (spielerAHatGewonnen) {
            neueStatistikenSpielerA.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, leaderboardpunktbelohnungGewinner);
            neueStatistikenSpielerB.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, leaderboardpunktbelohnungVerlierer);
        } else {
            neueStatistikenSpielerB.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, leaderboardpunktbelohnungGewinner);
            neueStatistikenSpielerA.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG, leaderboardpunktbelohnungVerlierer);
        }

        duel.setDuellstatistikBenutzerA(neueStatistikenSpielerA);
        duel.setDuellstatistikBenutzerB(neueStatistikenSpielerB);

        duel.setRunning(false);

        duel.setRunning(false);
        this.sendToAllPlayers(duel, new DuellMessage(DuellMessageType.FORFEIT,
                new ObjectMapper().writeValueAsString(duel.getWinner())));
        duellRepository.save(duel);
    }

    public void sendToAllPlayers(Duell duell, DuellMessage msg) {
        String sessionIdA = this.userIdToSessionId.get(duell.getBenutzerA());
        String sessionIdB = "";
        if (duell.getBenutzerB() != -420) {
            sessionIdB = this.userIdToSessionId.get(duell.getBenutzerB());
        }
        if (sessionIdA == null || sessionIdB == null) {
            throw new NoSuchElementException(
                    "Einer der Spieler besitzt keine SessionID - A: " + sessionIdA + " B: " + sessionIdB);
        }
        messageHandler.sendMessage(sessionIdA, msg);
        if (sessionIdB != "") {
            messageHandler.sendMessage(sessionIdB, msg);
        }
    }

    public void sendToPlayer(Duell duell, DuellMessage msg) {

        if (duell.getTurn() == 0) {
            String sessionIdA = this.userIdToSessionId.get(duell.getBenutzerA());
            if (sessionIdA == null) {
                throw new NoSuchElementException("Benutzer A besitzt keine SessionID");
            }
            messageHandler.sendMessage(sessionIdA, msg);
        }
        if (duell.getTurn() == 1) {
            if (duell.getBenutzerB() != -420) {
                String sessionIdB = this.userIdToSessionId.get(duell.getBenutzerB());
                if (sessionIdB == null) {
                    throw new NoSuchElementException("Benutzer B besitzt keine SessionID");
                }
                messageHandler.sendMessage(sessionIdB, msg);
            }
        }
    }

    public void sendToEnemy(Duell duell, DuellMessage msg) {
        if (duell.getTurn() == 0) {
            if (duell.getBenutzerB() != -420) {
                String sessionIdB = this.userIdToSessionId.get(duell.getBenutzerB());
                if (sessionIdB == null) {
                    throw new NoSuchElementException("Benutzer B besitzt keine SessionID");
                }
                messageHandler.sendMessage(sessionIdB, msg);
            }
        }
        if (duell.getTurn() == 1) {
            String sessionIdA = this.userIdToSessionId.get(duell.getBenutzerA());
            if (sessionIdA == null) {
                throw new NoSuchElementException("Benutzer A besitzt keine SessionID");
            }
            messageHandler.sendMessage(sessionIdA, msg);
        }
    }

    public void playCard(long playerId, long karteId, Long[] sacrificeKarten) throws JsonProcessingException {
        Duell duell = getDuellByUserId(playerId);
        Karte karte = karteRepository.findById(karteId)
                .orElseThrow(() -> new IllegalArgumentException("Karte nicht gefunden"));

        List<Karte> sacrificeKartenList = Arrays.stream(sacrificeKarten)
                .map(id -> karteRepository.findById(id)
                        .orElseThrow(() -> new IllegalArgumentException("Opferkarte nicht gefunden: " + id)))
                .toList();

        if (duell.getTurn() == 0) {
            if (duell.getBenutzerASpielfeld().size() >= 5) {
                sendToPlayer(duell, new DuellMessage(DuellMessageType.DBG, "Spielfeld voll"));
            }
            if (karte.getSeltenheit() != Seltenheit.NORMAL) {
                int requiredSacrifices = (karte.getSeltenheit() == Seltenheit.SELTEN) ? 2 : 3;

                if (sacrificeKartenList.size() != requiredSacrifices) {
                    sendToPlayer(duell, new DuellMessage(DuellMessageType.DBG,
                            "Ungültige Anzahl an zu opfernden Karten " + Arrays.toString(sacrificeKarten)));
                }

                sacrificeKartenList.forEach(duell.getBenutzerASpielfeld()::remove);
            }
            duell.getBenutzerASpielfeld().add(karte);
            duell.getBenutzerAHand().remove(karte);
        } else if (duell.getTurn() == 1) {
            if (duell.getBenutzerBSpielfeld().size() >= 5) {
                throw new IllegalArgumentException("Das Spielfeld ist voll");
            }
            if (karte.getSeltenheit() != Seltenheit.NORMAL) {
                int requiredSacrifices = (karte.getSeltenheit() == Seltenheit.SELTEN) ? 2 : 3;

                if (sacrificeKartenList.size() != requiredSacrifices) {
                    throw new IllegalArgumentException("Ungültige Anzahl von zu opfernden Karten");
                }

                sacrificeKartenList.forEach(duell.getBenutzerBSpielfeld()::remove);
            }
            duell.getBenutzerBSpielfeld().add(karte);
            duell.getBenutzerBHand().remove(karte);
        } else {
            throw new IllegalArgumentException("Ungültiger Spieler");
        }
        this.sendToEnemy(duell,
                new DuellMessage(DuellMessageType.PLAY_CARD, new ObjectMapper().writeValueAsString(karte)));
        duellRepository.save(duell);
    }

    public void attackCard(long userId, long attackID, long defendID) throws JsonProcessingException {
        Duell duell = getDuellByUserId(userId);
        if (duell == null) {
            System.out.println("Duell nicht gefunden");
            return;
        }

        // Karte angreiferKarte = karteRepository.findById(attackID)
        // .orElseThrow(() -> new IllegalArgumentException("Angreiferkarte nicht
        // gefunden"));

        // Karte verteidigerKarte = karteRepository.findById(defendID)
        // .orElseThrow(() -> new IllegalArgumentException("Verteidigerkarte nicht
        // gefunden"));

        List<Karte> angreiferSpielfeld = duell.getTurn() == 0 ? duell.getBenutzerASpielfeld()
                : duell.getBenutzerBSpielfeld();
        List<Karte> verteidigerSpielfeld = duell.getTurn() == 0 ? duell.getBenutzerBSpielfeld()
                : duell.getBenutzerASpielfeld();

        Karte angreiferKarte = angreiferSpielfeld.stream().filter(karte -> karte.getKarteID() == attackID).findFirst().orElseThrow(() -> new IllegalArgumentException("Angreiferkarte nicht gefunden"));
        Karte verteidigerKarte = verteidigerSpielfeld.stream().filter(karte -> karte.getKarteID() == defendID).findFirst().orElseThrow(() -> new IllegalArgumentException("Verteidigerkarte nicht gefunden"));

        if (!angreiferSpielfeld.contains(angreiferKarte)) {
            throw new IllegalArgumentException("Angreiferkarte ist nicht auf dem Spielfeld des Angreifers");
        }

        if (!verteidigerSpielfeld.contains(verteidigerKarte)) {
            throw new IllegalArgumentException("Verteidigerkarte ist nicht auf dem Spielfeld des Verteidigers");
        }

        // Angriffspunkte von C1 werden von den Verteidigungspunkten von C2 abgezogen
        verteidigerKarte
                .setVerteidigungspunkte(verteidigerKarte.getVerteidigungspunkte() - angreiferKarte.getAngriffspunkte());

        // Prüfen, ob die Verteidigerkarte zerstört wird
        if (verteidigerKarte.getVerteidigungspunkte() <= 0) {
            System.out.println("Karte entfernen: " + verteidigerSpielfeld.remove(verteidigerKarte));
        } else {
            // Wenn Verteidigerkarte nicht zerstört wird, werden die Angriffspunkte von C2
            // von den Verteidigungspunkten von C1 abgezogen
            angreiferKarte.setVerteidigungspunkte(
                    angreiferKarte.getVerteidigungspunkte() - verteidigerKarte.getAngriffspunkte());

            // Prüfen, ob die Angreiferkarte zerstört wird
            if (angreiferKarte.getVerteidigungspunkte() <= 0) {
                System.out.println("Karte entfernen: " + angreiferSpielfeld.remove(angreiferKarte));
            }
        }
        this.sendToPlayer(duell,
                new DuellMessage(DuellMessageType.ATTACK_CARD, new ObjectMapper().writeValueAsString(angreiferKarte)));
        this.sendToEnemy(duell, new DuellMessage(DuellMessageType.ATTACK_CARD,
                new ObjectMapper().writeValueAsString(verteidigerKarte)));
        duellRepository.save(duell);
    }

    public void attackPlayer(Long userId, Long karteId) throws JsonProcessingException {
        Duell duell = getDuellByUserId(userId);
        if (duell == null) {
            System.out.println("Duell nicht gefunden");
            return;
        }

        Karte angreiferKarte = karteRepository.findById(karteId)
                .orElseThrow(() -> new IllegalArgumentException("Angreiferkarte nicht gefunden"));

        double leben;

        if (duell.getTurn() == 0) {
            duell.setLifePointsB(duell.getLifePointsB() - angreiferKarte.getAngriffspunkte());
            leben = duell.getLifePointsB();
        } else {
            duell.setLifePointsA(duell.getLifePointsA() - angreiferKarte.getAngriffspunkte());
            leben = duell.getLifePointsA();
        }

        if (leben < 0.00) {
            System.out.printf("Benutzer mit der ID %d hat das Duell mit der ID %d gewonnen.\nDas Duell wurde regulär beendet.", userId,
                    duell.getDuellId());

            double hoeheDesLetztenAngriffsVorBeendigungDesSpiels = angreiferKarte.getAngriffspunkte();

            duell.setLoser(duell.getLifePointsA() < 0.00 ? duell.getBenutzerA() : duell.getBenutzerB());
            long winnerID = duell.getBenutzerA() != duell.getLoser() ? duell.getBenutzerA() : duell.getBenutzerB();
            duell.setWinner(winnerID);

            boolean spielerAHatGewonnen = duell.getBenutzerA() == duell.getWinner();

            List<Integer> neueStatistikenBenutzerA = new ArrayList<>();
            List<Integer> neueStatistikenBenutzerB = new ArrayList<>();

            neueStatistikenBenutzerA.addAll(duell.getDuellstatistikBenutzerA());
            neueStatistikenBenutzerB.addAll(duell.getDuellstatistikBenutzerB());

            if (spielerAHatGewonnen) {
                long bisherigerVerursachterSchaden = duell.getDuellstatistikBenutzerA().get(Duell.SCHLUESSEL_SCHADEN_VERURSACHT);
                neueStatistikenBenutzerA.set(Duell.SCHLUESSEL_SCHADEN_VERURSACHT, (int) (hoeheDesLetztenAngriffsVorBeendigungDesSpiels + bisherigerVerursachterSchaden));
            } else {
                long bisherigerVerursachterSchaden = duell.getDuellstatistikBenutzerB().get(Duell.SCHLUESSEL_SCHADEN_VERURSACHT);
                neueStatistikenBenutzerB.set(Duell.SCHLUESSEL_SCHADEN_VERURSACHT, (int) (hoeheDesLetztenAngriffsVorBeendigungDesSpiels + bisherigerVerursachterSchaden));
            }

            if (spielerAHatGewonnen) {
                neueStatistikenBenutzerA.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
                neueStatistikenBenutzerB.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_VERLOREN);
            } else {
                neueStatistikenBenutzerB.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
                neueStatistikenBenutzerA.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_VERLOREN);
            }

            duell.setDuellstatistikBenutzerA(neueStatistikenBenutzerA);
            duell.setDuellstatistikBenutzerB(neueStatistikenBenutzerB);

            /*
             * SEP-Coins-Vergabe
             */
            this.benutzer_Service.gebeSEPCoins(duell.getBenutzerA(), Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);

            List<Integer> neueStatistiken = new ArrayList<>();
            if (spielerAHatGewonnen) {
                neueStatistiken = new ArrayList<>(duell.getDuellstatistikBenutzerA());
                neueStatistiken.set(Duell.SCHLUESSEL_SEP_COIN_BELOHNUNG,
                        Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);
                duell.setDuellstatistikBenutzerA(neueStatistiken);
            } else {
                neueStatistiken = new ArrayList<>(duell.getDuellstatistikBenutzerB());
                neueStatistiken.set(Duell.SCHLUESSEL_SEP_COIN_BELOHNUNG,
                        Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);
                duell.setDuellstatistikBenutzerB(neueStatistiken);
            }

            /*
             * Leaderboardpunktevergabe
             */
            int playerALeaderboardPunkte = this.benutzer_Service.findeBenutzerById(duell.getBenutzerA())
                    .getLeaderboardPunkte();
            int playerBLeaderboardPunkte = this.benutzer_Service.findeBenutzerById(duell.getBenutzerB())
                    .getLeaderboardPunkte();
            int leaderboardpunktbelohnungGewinner = Math.max(50, playerBLeaderboardPunkte - playerALeaderboardPunkte);
            int leaderboardpunktbelohnungVerlierer = -Math.max(50, playerBLeaderboardPunkte - playerALeaderboardPunkte) / 2;

            this.benutzer_Service.gebeLeaderboardpunkte(spielerAHatGewonnen ? duell.getBenutzerA() : duell.getBenutzerB(),
                    leaderboardpunktbelohnungGewinner);
            this.benutzer_Service.gebeLeaderboardpunkte(spielerAHatGewonnen ? duell.getBenutzerB() : duell.getBenutzerA(),
                    leaderboardpunktbelohnungVerlierer);

            List<Integer> neueStatistikenSpielerA = new ArrayList<>(duell.getDuellstatistikBenutzerA());
            List<Integer> neueStatistikenSpielerB = new ArrayList<>(duell.getDuellstatistikBenutzerB());

            if (spielerAHatGewonnen) {
                neueStatistikenSpielerA.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                        leaderboardpunktbelohnungGewinner);
                neueStatistikenSpielerB.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                        leaderboardpunktbelohnungVerlierer);
            } else {
                neueStatistikenSpielerB.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                        leaderboardpunktbelohnungGewinner);
                neueStatistikenSpielerA.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                        leaderboardpunktbelohnungVerlierer);
            }

            duell.setDuellstatistikBenutzerA(neueStatistikenSpielerA);
            duell.setDuellstatistikBenutzerB(neueStatistikenSpielerB);

            duell.setRunning(false);

            this.sendToAllPlayers(duell,
                    new DuellMessage(DuellMessageType.FORFEIT, new ObjectMapper().writeValueAsString("Spiel beendet")));

            this.duellRepository.save(duell);
            this.endDuel(duell.getDuellId());

        }

        this.sendToEnemy(duell,
                new DuellMessage(DuellMessageType.ATTACK_PLAYER, new ObjectMapper().writeValueAsString(leben)));
        duellRepository.save(duell);
    }

    @Transactional
    public void forfeit(String sessionID) throws JsonProcessingException {
        long userID = this.userIdToSessionId.inverse().get(sessionID);
        Duell duell = getDuellByUserId(userID);

        System.out.printf("Benutzer mit der ID %d hat das Duell mit der ID %d aufgegeben.\n", userID,
                duell.getDuellId());

        duell.setLoser(userID);

        long winnerID = duell.getBenutzerA() != duell.getLoser() ? duell.getBenutzerA() : duell.getBenutzerB();
        duell.setWinner(winnerID);

        boolean spielerAHatGewonnen = duell.getBenutzerA() == duell.getWinner();

        List<Integer> neueStatistikenBenutzerA = new ArrayList<>();
        List<Integer> neueStatistikenBenutzerB = new ArrayList<>();

        neueStatistikenBenutzerA.addAll(duell.getDuellstatistikBenutzerA());
        neueStatistikenBenutzerB.addAll(duell.getDuellstatistikBenutzerB());

        if (spielerAHatGewonnen) {
            neueStatistikenBenutzerA.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
            neueStatistikenBenutzerB.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_AUFGEGEBEN);
        } else {
            neueStatistikenBenutzerB.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_GEWONNEN);
            neueStatistikenBenutzerA.set(Duell.SCHLUESSEL_GEWINNSTATUS, Duell.GEWINNSTATUS_AUFGEGEBEN);
        }

        duell.setDuellstatistikBenutzerA(neueStatistikenBenutzerA);
        duell.setDuellstatistikBenutzerB(neueStatistikenBenutzerB);

        /*
         * SEP-Coins-Vergabe
         */
        this.benutzer_Service.gebeSEPCoins(duell.getBenutzerA(), Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);

        List<Integer> neueStatistiken = new ArrayList<>();
        if (spielerAHatGewonnen) {
            neueStatistiken = new ArrayList<>(duell.getDuellstatistikBenutzerA());
            neueStatistiken.set(Duell.SCHLUESSEL_SEP_COIN_BELOHNUNG,
                    Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);
            duell.setDuellstatistikBenutzerA(neueStatistiken);
        } else {
            neueStatistiken = new ArrayList<>(duell.getDuellstatistikBenutzerB());
            neueStatistiken.set(Duell.SCHLUESSEL_SEP_COIN_BELOHNUNG,
                    Duell.FESTE_SEP_COIN_BELOHNUNG_NACH_AUFGABENSTELLUNG);
            duell.setDuellstatistikBenutzerB(neueStatistiken);
        }

        /*
         * Leaderboardpunktevergabe
         */
        int playerALeaderboardPunkte = this.benutzer_Service.findeBenutzerById(duell.getBenutzerA())
                .getLeaderboardPunkte();
        int playerBLeaderboardPunkte = this.benutzer_Service.findeBenutzerById(duell.getBenutzerB())
                .getLeaderboardPunkte();
        int leaderboardpunktbelohnungGewinner = Math.max(50, playerBLeaderboardPunkte - playerALeaderboardPunkte);
        int leaderboardpunktbelohnungVerlierer = -Math.max(50, playerBLeaderboardPunkte - playerALeaderboardPunkte) / 2;

        this.benutzer_Service.gebeLeaderboardpunkte(spielerAHatGewonnen ? duell.getBenutzerA() : duell.getBenutzerB(),
                leaderboardpunktbelohnungGewinner);
        this.benutzer_Service.gebeLeaderboardpunkte(spielerAHatGewonnen ? duell.getBenutzerB() : duell.getBenutzerA(),
                leaderboardpunktbelohnungVerlierer);

        List<Integer> neueStatistikenSpielerA = new ArrayList<>(duell.getDuellstatistikBenutzerA());
        List<Integer> neueStatistikenSpielerB = new ArrayList<>(duell.getDuellstatistikBenutzerB());

        if (spielerAHatGewonnen) {
            neueStatistikenSpielerA.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                    leaderboardpunktbelohnungGewinner);
            neueStatistikenSpielerB.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                    leaderboardpunktbelohnungVerlierer);
        } else {
            neueStatistikenSpielerB.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                    leaderboardpunktbelohnungGewinner);
            neueStatistikenSpielerA.set(Duell.SCHLUESSEL_LEADERBOARDPUNKTE_BELOHNUNG,
                    leaderboardpunktbelohnungVerlierer);
        }

        duell.setDuellstatistikBenutzerA(neueStatistikenSpielerA);
        duell.setDuellstatistikBenutzerB(neueStatistikenSpielerB);

        duell.setRunning(false);

        this.sendToAllPlayers(duell,
                new DuellMessage(DuellMessageType.FORFEIT, new ObjectMapper().writeValueAsString(userID)));

        this.duellRepository.save(duell);
        this.endDuel(duell.getDuellId());
    }

    @Transactional
    public boolean setUserDeck(long userID, List<Karte> deck) {
        Duell duell = getDuellByUserId(userID);
        if (duell == null || deck == null) {
            return false;
        }
        if (duell.getBenutzerA() == userID) {
            duell.setBenutzerADeck(deck);
        }
        if (duell.getBenutzerB() == userID) {
            duell.setBenutzerBDeck(deck);
        }
        duellRepository.save(duell);
        return true;
    }

    @Transactional
    public void updateStatistik(DuellstatistikUpdateAnfrageObjekt duellstatistikUpdateAnfrageObjekt) {
        Duell duell = duellRepository.findById(duellstatistikUpdateAnfrageObjekt.getDuellID()).get();

        String ausgewaehlterBenutzerBuchstabe = duellstatistikUpdateAnfrageObjekt.getBenutzer().toUpperCase();
        int schluessel = duellstatistikUpdateAnfrageObjekt.getSchluessel();
        int erhoehung = duellstatistikUpdateAnfrageObjekt.getErhoehung();

        int aktuellerWert;
        List<Integer> zuBearbeitendeStatistik;

        switch (ausgewaehlterBenutzerBuchstabe) {
            case "A":
                zuBearbeitendeStatistik = duell.getDuellstatistikBenutzerA();
                aktuellerWert = zuBearbeitendeStatistik.get(schluessel);
                zuBearbeitendeStatistik.set(schluessel, aktuellerWert + erhoehung);
                duell.setDuellstatistikBenutzerA(zuBearbeitendeStatistik);
                break;
            case "B":
                zuBearbeitendeStatistik = duell.getDuellstatistikBenutzerB();
                aktuellerWert = zuBearbeitendeStatistik.get(schluessel);
                zuBearbeitendeStatistik.set(schluessel, aktuellerWert + erhoehung);
                duell.setDuellstatistikBenutzerB(zuBearbeitendeStatistik);
                break;
        }

        this.duellRepository.save(duell);
    }
}
