package com.example.backend.Benutzer;

import jakarta.persistence.*;

@Entity
public class Benutzer {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name="BenutzerID")
    private long benutzerID;

    @Column(name="Benutzername")
    private String benutzername;

    @Column(name= "Passwort")
    private String passwort;


    protected Benutzer () {}

    public Benutzer(String benutzername, String passwort) {
        this.benutzername = benutzername;
        this.passwort = passwort;
    }

    public long getBenutzerID() {
        return benutzerID;
    }

    public void setBenutzerID(long benutzerID) {
        this.benutzerID = benutzerID;
    }

    public String getBenutzername() {
        return benutzername;
    }

    public void setBenutzername(String benutzername) {
        this.benutzername = benutzername;
    }

    public String getPasswort() {
        return passwort;
    }

    public void setPasswort(String passwort) {
        this.passwort = passwort;
    }

}