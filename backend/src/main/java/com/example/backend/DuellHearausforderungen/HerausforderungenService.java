package com.example.backend.DuellHearausforderungen;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class HerausforderungenService {

    @Autowired
    private HerausforderungenRepository kot;

    public Herausforderungen herausfordern(long benutzerAID, long benutzerBID) {

        return null;
    }

    public void annehmen(long challengeID) {

    }

    public void ablehnen(long challengeID) {

    }
}
