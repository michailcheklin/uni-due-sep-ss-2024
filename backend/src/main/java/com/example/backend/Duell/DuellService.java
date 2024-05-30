package com.example.backend.Duell;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DuellService {

    @Autowired
    private DuellRepository duellRepository;

    @Autowired
    private Benutzer_Repository benutzerRepository;


    public Duell startNewDuel(long userAId, long userBId) {

        try {
            Benutzer userA = benutzerRepository.findById(userAId);
            Benutzer userB = benutzerRepository.findById(userBId);

            if (userA == null || userB == null) {
                throw new IllegalArgumentException("Benutzer nicht gefunden");
            }

            Duell duel = new Duell(userAId, userBId);
            return duellRepository.save(duel);
        } catch (RuntimeException e) {
            throw new RuntimeException("Duell konnte nicht starten");
        }
    }

    public Duell getDuelById(long duelId) {
        return duellRepository.findById(duelId).orElse(null);
    }

    public void endDuel(long duelId) {
        Duell duel = duellRepository.findById(duelId).orElse(null);
        if (duel != null) {
            duel.setRunning(false);
            duellRepository.save(duel);
        } else {
            throw new IllegalArgumentException("Duell nicht gefunden");
        }
    }

}
