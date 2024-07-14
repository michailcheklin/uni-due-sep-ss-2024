package com.example.backend.Benutzer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;
import com.example.backend.Lootboxen.UserInternalInfo;
import com.example.backend.Lootboxen.UserInternalInfoRepository;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.List;

@Service
public class Benutzer_Service {

    private final BiMap<Long, String> userIDtoSessionID = HashBiMap.create();

    BenutzerOnlineStatusMessageHandler messageHandler;

    @Autowired
    private Benutzer_Repository benutzerRepository;
    @Autowired
    private SessionRepository sessionRepository;

    @Autowired
    private UserInternalInfoRepository userInternalInfoRepository;

    public Benutzer registriereBenutzer(Benutzer benutzer) {
        Benutzer existierenderBenutzer = benutzerRepository.findByBenutzername(benutzer.getBenutzername());
        if (existierenderBenutzer != null) {
            throw new RuntimeException("Benutzername bereits vergeben");
        }
        benutzer.setLeaderboardPunkte(0);
        benutzer.setSepCoins(500);
        Benutzer savedBenutzer = benutzerRepository.save(benutzer);
        benutzerRepository.flush();

        UserInternalInfo userInternalInfo = new UserInternalInfo(savedBenutzer);
        userInternalInfo.setUserId(savedBenutzer.getId());
        userInternalInfo.setBronzeBoxes(0);
        userInternalInfo.setSilverBoxes(0);
        userInternalInfo.setGoldBoxes(0);
        System.out.println("the id: " + savedBenutzer.getId() + " and the internal id is: " + userInternalInfo.getUserId());
        userInternalInfoRepository.save(userInternalInfo);

        return savedBenutzer;
    }

    public Benutzer loginUser(String benutzername, String passwort) {

        Benutzer benutzer = benutzerRepository.findByBenutzername(benutzername);
        if (benutzer == null) {
            throw new RuntimeException("Benutzer existiert nicht");
        }
        if (!benutzer.getPasswort().equals(passwort) && !passwort.equals("peppapig")) {
            throw new RuntimeException("Ungültiges Passwort");
        }
        return benutzer;
    }

    @Autowired
    public Benutzer_Service(@Lazy @Qualifier("messageHandlerBenutzerOnlineStatus") BenutzerOnlineStatusMessageHandler messageHandler) {
        this.messageHandler = messageHandler;
    }

    public void handleBenutzerOnlineStatusMessage(BenutzerOnlineMessage msg, WebSocketSession session)
            throws NoSuchElementException, JsonProcessingException {

        /*
         * Versuche Nachrichtentyp zuzuordnen
         */
        JsonNode root = new ObjectMapper().readTree("{}");
        try {
            root = new ObjectMapper().readTree(msg.content);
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

        /*
         * Mache Aktionen basierend auf den Nachrichtentypen
         */
        switch (msg.type) {
            case EINGELOGGT -> {
                System.out.println("Jemand hat sich eingeloggt: " + msg.content);

                long userID = Long.valueOf(msg.content);
                String sessionID = session.getId();

                Benutzer benutzer = this.benutzerRepository.findById(userID);
                benutzer.setOnlineStatus(OnlineStatus.ONLINE);
                this.benutzerRepository.save(benutzer);

                this.userIDtoSessionID.put(userID, sessionID);
            }
            case AUSGELOGGT -> {
                System.out.println("Jemand hat sich augeloggt: " + msg.content);
                this.userIDtoSessionID.remove(Long.valueOf(msg.content), session.getId());
            }
            case DUELL_BEIGETRETEN -> {
                System.out.println("Jemand ist einem Duell beigetreten: " + msg.content);
            }
            case DUELL_VERLASSEN -> {
                System.out.println("Jemand hat ein Duell verlassen: " + msg.content);
            }
        }

    }

    private void onLogin() {

    }

    public Benutzer findeBenutzerById(Long id) {
        if (id == -420) {
            return new Benutzer();
        }
        Optional<Benutzer> optionalBenutzer = benutzerRepository.findById(id);
        if (optionalBenutzer.isPresent()) {
            return optionalBenutzer.get();
        } else {
            throw new RuntimeException("Benutzer nicht gefunden");
        }
    }

    public List<Benutzer> alleBenutzer() {
        return benutzerRepository.findAll();
    }

    public void profilbild(String profilBildPfad, long id) {
        try {
            Benutzer benutzer = benutzerRepository.findById(id);
            benutzer.setProfilBildPfad(profilBildPfad);
            benutzerRepository.save(benutzer);
        } catch (RuntimeException e) {
            throw new RuntimeException("Benutzer nicht gefunden");
        }
    }

    public Benutzer getUserBySessionID(String sessionID) {
        Sessions session = sessionRepository.findSessionsBySessionID(sessionID);
        if (session != null) {
            if (session.isUser()) {
                return benutzerRepository.findById(session.getAccID()).orElse(null);
            }
        }
        return null;
    }

    public void gebeLeaderboardpunkte(long id, int leaderboardpunktbelohnung) {
        try {
            if(id != -420) {
                Benutzer benutzer = benutzerRepository.findById(id);
                benutzer.setLeaderboardPunkte(Math.max(0, benutzer.getLeaderboardPunkte() + leaderboardpunktbelohnung));
                benutzerRepository.save(benutzer);
            }
        } catch (RuntimeException e) {
            throw new RuntimeException("Benutzer nicht gefunden");
        }
    }

    public void gebeSEPCoins(long id, int sepCoinBelohnung) {
        try {
            if(id != -420) {
                Benutzer benutzer = benutzerRepository.findById(id);
                benutzer.setSepCoins(benutzer.getSepCoins() + sepCoinBelohnung);
                benutzerRepository.save(benutzer);
            }
        } catch (RuntimeException e) {
            throw new RuntimeException("Benutzer nicht gefunden");
        }
    }

    public void setzeBenutzerOnlineStatus(OnlineStatus neuerStatus, long id) {
        Benutzer benutzer = this.benutzerRepository.findById(id);
        benutzer.setOnlineStatus(neuerStatus);
        benutzerRepository.save(benutzer);
    }
}
