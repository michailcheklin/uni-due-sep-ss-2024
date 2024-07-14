package com.example.backend.tournament;

import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;
import com.example.backend.Clan.ClanRepository;
// import com.example.backend.tournament.TournamentController.BetRequest;
// import com.example.backend.tournament.TournamentController.ClanIdRequest;
// import com.example.backend.tournament.TournamentController.UserClanRequest;

import jakarta.transaction.Transactional;

import java.util.*;

// curl comands:
// simulate a game being played (the game is not counted as played for the rest of the components)
// curl -X POST "http://localhost:8080/backend/tournaments/whoWon" -d "winnerid=3&loserid=7"

// Simulate a userid accepting a tournament invite
// curl -X POST   -H "Content-Type: application/json"   -d '{"userId":"7", "clanId":1}'   http://localhost:8080/backend/tournaments/accept

@RestController
@RequestMapping("/backend/tournaments")
@CrossOrigin(origins = "http://localhost:4200")
public class TournamentController {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private Benutzer_Repository benutzer_Repository;

    @Autowired
    private TournamentRewardsController tournamentRewardsController;

    @Autowired
    private ClanRepository clanRepository;

    @PostMapping
    public Tournament createTournament(@RequestBody ClanIdRequest clanIdRequest) {
        List<Long> participants = getMembersId(clanIdRequest.getClanId());
        if (participants.size() < 2) {
            System.out.print("Not enough members to start a tournament!");
            Tournament tournament = new Tournament();
            return tournamentRepository.save(tournament);
        }
        int roundsLeft = calculateRoundsLeft(participants.size());

        Tournament tournament = new Tournament();
        tournament.setClanId(clanIdRequest.getClanId());
        tournament.setParticipants(participants);
        tournament.setPendingRequests(new ArrayList<>(participants));
        tournament.setRoundsLeft(roundsLeft);
        initializeMatches(tournament);

        return tournamentRepository.save(tournament);
    }

    private void initializeMatches(Tournament tournament) {
        List<Long> participants = tournament.getParticipants();
        Collections.shuffle(participants);
        List<List<Long>> matches = new ArrayList<>();
        System.out.println("\n\n\n\nStarting next round!");

        for (int i = 0; i < participants.size(); i += 2) {
            List<Long> match = new ArrayList<>();
            match.add(participants.get(i));
            try {
                match.add(participants.get(i + 1));
            } catch (Exception e) {

            }
            matches.add(match);
            System.out.println("Match added: " + match);
        }
        tournament.setMatches(matches);

        System.out.println("Rounds left initially: " + tournament.getRoundsLeft());

        tournament.setRoundsLeft(tournament.getRoundsLeft() - 1);
        System.out.println("Rounds left after: " + tournament.getRoundsLeft());

        if (tournament.getRoundsLeft() == 0) {
            tournament.setActive(false);
            tournament.setStarted(false);
            Optional<Benutzer> winner = benutzer_Repository.findById(tournament.getParticipants().get(0));
            if (winner != null) {
                // .get() had to be used to change optional user to user
                winner.get().setSepCoins(winner.get().getSepCoins() + 700);
                tournamentRewardsController.rewardUsers(winner.get().getId(), tournament.getClanId());
            }
            System.out.println("\n\nWe have a winner!" + tournament.getParticipants() + "\n\n");
        }
        tournamentRepository.save(tournament);
    }

    private List<Long> getMembersId(long clanId) {
        List<Benutzer> benutzerList = clanRepository.findById(clanId).get().getClan();
        List<Long> userIds = new ArrayList<>();
        for (Benutzer benutzer : benutzerList) {
            userIds.add(benutzer.getId());
        }
        return userIds;
    }

    private int calculateRoundsLeft(int numberOfParticipants) {
        // System.out.println("log participants: " + Math.log(numberOfParticipants));
        // System.out.println("log 2: " + Math.log(2));
        // System.out.println("divided: " + Math.log(numberOfParticipants)/Math.log(2));
        // System.out.println("Ceiled: " +
        // Math.ceil(Math.log(numberOfParticipants)/Math.log(2)));
        // System.out.println("inted: " + (int)
        // Math.ceil(Math.log(numberOfParticipants)/Math.log(2)));

        return (int) Math.ceil(Math.log(numberOfParticipants) / Math.log(2)) + 1;
        // +1 because the initial setup will substract one round
    }

    @GetMapping("/status")
    public Map<String, Object> getTournamentStatus(@RequestParam String userId, @RequestParam int clanId) {
        Optional<Tournament> tournament = tournamentRepository.findFirstByClanIdOrderByIdDesc(clanId);
        Map<String, Object> response = new HashMap<>();

        if (tournament.isPresent()) {
            Tournament t = tournament.get();
            List<Long> participants = t.getParticipants();
            ArrayList<String> players = new ArrayList<>();

            for (Long participantId : participants) {
                Benutzer benutzer = benutzer_Repository.findById(participantId).get();
                players.add(benutzer.getBenutzername());
            }

            response.put("participants", t.getParticipants());
            response.put("active", t.isActive());
            response.put("started", t.isStarted());
            response.put("pendingRequests", t.getPendingRequests());
            response.put("userId", userId);
            response.put("players", players);
            response.put("matches", t.getMatches());
            response.put("roundsLeft", t.getRoundsLeft());
        } else {
            response.put("active", false);
            response.put("started", false);
            response.put("pendingRequests", new ArrayList<>());
        }

        return response;
    }

    @PostMapping("/accept")
    public void acceptTournament(@RequestBody UserClanRequest request) {
        Optional<Tournament> tournament = tournamentRepository.findFirstByClanIdOrderByIdDesc(request.getClanId());
        if (tournament.isPresent()) {
            Tournament t = tournament.get();
            if (t.isActive()) {
                Long userIdLong = Long.parseLong(request.getUserId());
                t.getPendingRequests().remove(userIdLong);
                if (t.getPendingRequests().isEmpty()) {
                    t.setStarted(true);
                    t.setPendingRequests(new ArrayList<>(t.getParticipants()));
                }
                tournamentRepository.save(t);
            }
        }
    }

    @PostMapping("/decline")
    public void declineTournament(@RequestBody UserClanRequest request) {
        Optional<Tournament> tournament = tournamentRepository.findFirstByClanIdOrderByIdDesc(request.getClanId());
        if (tournament.isPresent()) {
            Tournament t = tournament.get();
            if (t.isActive()) {
                t.setActive(false);
                tournamentRepository.save(t);
            }
        }
    }

    @PostMapping("/bet")
    public void placeBet(@RequestBody BetRequest request) {
        Optional<Tournament> tournament = tournamentRepository.findFirstByClanIdOrderByIdDesc(request.getClanId());
        if (tournament.isPresent()) {
            Tournament t = tournament.get();
            Long userIdLong = Long.parseLong(request.getUserId());
            String bettingOn = request.getBetOnUsername();
            Long bettedId;
            if (bettingOn != null) {
                bettedId = benutzer_Repository.findByBenutzername(request.getBetOnUsername()).getId();
                Benutzer better = benutzer_Repository.findById(userIdLong).get();
                better.setSepCoins(benutzer_Repository.findById(userIdLong).get().getSepCoins() - 50); // cost for a bet
                benutzer_Repository.save(better);

            } else {
                bettedId = -1L;
            }
            t.getPendingRequests().remove(userIdLong);
            t.getBets().put(userIdLong, bettedId);
            tournamentRepository.save(t);
        }
    }

    // If it's not transactional, matches and participants will not be able to be
    // fetched after the session closes
    // this way, the transaction stays open and allows the retrieval of these
    // attributes
    @Transactional
    public void whoWon(Long winnerid, Long loserid) {
        System.out.println("_____who won started");

        Optional<Benutzer> winnerUser = benutzer_Repository.findById(winnerid);
        System.out.println("_____fetched winning user");

        Benutzer actualUser = winnerUser.get();
        System.out.println("_____got the user object");

        long winnerCID = clanRepository.findByClanName(actualUser.getClan()).getClandID();
        System.out.println("_____found clan by name");

        Optional<Benutzer> loserUser = benutzer_Repository.findById(loserid);
        Benutzer actualUser_2 = loserUser.get();
        System.out.println("_____got the user 2 object");

        long loserCID = clanRepository.findByClanName(actualUser_2.getClan()).getClandID();
        System.out.println("_____found clan 2 by name");

        long clanId;
        if (winnerCID == loserCID) {
            clanId = winnerCID;
        } else {
            System.out.println("_____Not a tournament match");

            return;
        }

        Optional<Tournament> optionalTournament = tournamentRepository.findFirstByClanIdOrderByIdDesc(clanId);
        System.out.println("_____got the tournament");

        if (optionalTournament.isPresent()) {
            System.out.println("_____tournament is there");

            Tournament t = optionalTournament.get();

            if (t.isActive()) {

                t = tournamentRepository.fetchMatchesById(t.getId());
                t = tournamentRepository.fetchParticipantsById(t.getId());

                List<List<Long>> matches = t.getMatches();

                for (List<Long> match : matches) {
                    if (match.contains(winnerid) && match.contains(loserid)) {
                        List<Long> participants = t.getParticipants();
                        match.remove(loserid);
                        participants.remove(loserid);
                        tournamentRepository.save(t);

                        boolean nextRoundReady = true;
                        for (List<Long> m : matches) {
                            if (m.size() != 1L) {
                                nextRoundReady = false;
                                break;
                            }
                        }
                        if (nextRoundReady) {
                            initializeMatches(t);
                        }

                        return;
                    }
                }
            }
        }
    }

    // For testing purposes and if you're too lazy to actually play the tournament.
    // Trigger it using:
    // curl -X POST "http://localhost:8080/backend/tournaments/whoWon" -d
    // "winnerid=3&loserid=4"

    @PostMapping("/whoWon")
    public void whoWon_simulate(@RequestParam Long winnerid, @RequestParam Long loserid) {

        Optional<Benutzer> winnerUser = benutzer_Repository.findById(winnerid);
        Benutzer actualUser = winnerUser.get();
        long winnerCID = clanRepository.findByClanName(actualUser.getClan()).getClandID();

        Optional<Benutzer> loserUser = benutzer_Repository.findById(winnerid);
        Benutzer actualUser_2 = loserUser.get();
        long loserCID = clanRepository.findByClanName(actualUser_2.getClan()).getClandID();

        long clanId;
        if (winnerCID == loserCID) {
            clanId = winnerCID;
        } else {
            return;
        }

        Optional<Tournament> optionalTournament = tournamentRepository.findFirstByClanIdOrderByIdDesc(clanId);

        if (optionalTournament.isPresent()) {
            Tournament t = optionalTournament.get();

            if (t.isActive()) {
                List<List<Long>> matches = t.getMatches();

                for (List<Long> match : matches) {
                    if (match.contains(winnerid) && match.contains(loserid)) {
                        List<Long> participants = t.getParticipants();
                        match.remove(loserid);
                        participants.remove(loserid);
                        tournamentRepository.save(t);

                        boolean nextRoundReady = true;
                        for (List<Long> m : matches) {
                            if (m.size() != 1L) {
                                nextRoundReady = false;
                                break;
                            }
                        }
                        if (nextRoundReady) {
                            initializeMatches(t);

                        }

                        return;
                    }
                }
            }
        }
    }

    public static class ClanIdRequest {
        private int clanId;

        public int getClanId() {
            return clanId;
        }

        public void setClanId(int clanId) {
            this.clanId = clanId;
        }
    }

    public static class UserClanRequest {
        private String userId;
        private int clanId;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public int getClanId() {
            return clanId;
        }

        public void setClanId(int clanId) {
            this.clanId = clanId;
        }
    }

    public static class BetRequest {
        private String userId;
        private int clanId;
        private String betOnUsername;

        public String getUserId() {
            return userId;
        }

        public void setUserId(String userId) {
            this.userId = userId;
        }

        public int getClanId() {
            return clanId;
        }

        public void setClanId(int clanId) {
            this.clanId = clanId;
        }

        public String getBetOnUsername() {
            return betOnUsername;
        }

        public void setBetOnUsername(String betOnUsername) {
            this.betOnUsername = betOnUsername;
        }
    }
}
