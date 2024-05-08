package com.example.backend.Benutzer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class Benutzer_Service {

    @Autowired
    private final Benutzer_Repository benutzerRepository;

    public Benutzer_Service(Benutzer_Repository benutzerRepository) {
        this.benutzerRepository = benutzerRepository;
    }


}