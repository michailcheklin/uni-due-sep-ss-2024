package com.example.backend.DuellHearausforderungen;

import com.example.backend.Benutzer.Benutzer;
import jakarta.persistence.*;

@Entity
public class Herausforderungen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long challengeID;
    @OneToOne
    private Benutzer benutzerA;
    @OneToOne
    private Benutzer benutzerB;


}
