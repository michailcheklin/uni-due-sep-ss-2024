package com.example.backend.tournament;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;


@Entity
public class Tournament {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private int clanId;
    @ElementCollection
    private List<Long> participants;
    @ElementCollection
    private List<Long> pendingRequests;
    private int roundsLeft;
    private boolean active = true;
    private boolean started = false;
    @ElementCollection
    private Map<Long, Long> bets = new HashMap<>(); 
    @ElementCollection
    private List<List<Long>> matches = new ArrayList<>();

    // Getters and setters...

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getClanId() {
        return clanId;
    }

    public void setClanId(int clanId) {
        this.clanId = clanId;
    }

    public List<Long> getParticipants() {
        return participants;
    }

    public void setParticipants(List<Long> participants) {
        this.participants = participants;
    }

    public List<Long> getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(List<Long> pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public int getRoundsLeft() {
        return roundsLeft;
    }

    public void setRoundsLeft(int roundsLeft) {
        this.roundsLeft = roundsLeft;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isStarted() {
        return started;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public Map<Long, Long> getBets() {
        return bets;
    }

    public void setBets(Map<Long, Long> bets) {
        this.bets = bets;
    }

    public List<List<Long>> getMatches() {
        return matches;
    }

    public void setMatches(List<List<Long>> matches) {
        this.matches = matches;
    }
}