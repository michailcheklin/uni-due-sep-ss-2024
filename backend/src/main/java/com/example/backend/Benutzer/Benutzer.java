package com.example.backend.Benutzer;

import com.example.backend.Decks.Deck;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


@Entity
public class Benutzer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String benutzername;

    @Column(nullable = false)
    private String vorname;

    @Column(nullable = false)
    private String nachname;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private LocalDate geburtsdatum;

    @Column(nullable = false)
    private String passwort;

    @Column(nullable = false)
    private int leaderboardPunkte;

    @Column(nullable = false)
    private int sepCoins;

    @Column(nullable = false)
    private boolean isAdmin;

    @Column(nullable = false)
    private int verificationCode;

    private String profilBildPfad;

    private boolean isFriendListPrivate = false;
    public Benutzer() {
    }

    public Benutzer(String benutzername, String vorname, String nachname, String email, LocalDate geburtsdatum, String passwort, boolean isAdmin, String profilBildPfad) {
        this.benutzername = benutzername;
        this.vorname = vorname;
        this.nachname = nachname;
        this.email = email;
        this.geburtsdatum = geburtsdatum;
        this.passwort = passwort;
        this.leaderboardPunkte = 0;
        this.sepCoins = 500;
        this.isAdmin = isAdmin;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getBenutzername() {
        return benutzername;
    }

    public void setBenutzername(String benutzername) {
        this.benutzername = benutzername;
    }

    public String getVorname() {
        return vorname;
    }

    public void setVorname(String vorname) {
        this.vorname = vorname;
    }

    public String getNachname() {
        return nachname;
    }

    public void setNachname(String nachname) {
        this.nachname = nachname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public LocalDate getGeburtsdatum() {
        return geburtsdatum;
    }

    public void setGeburtsdatum(LocalDate geburtsdatum) {
        this.geburtsdatum = geburtsdatum;
    }

    public String getPasswort() {
        return passwort;
    }

    public void setPasswort(String passwort) {
        this.passwort = passwort;
    }

    public int getLeaderboardPunkte() {
        return leaderboardPunkte;
    }

    public void setLeaderboardPunkte(int leaderboardPunkte) {
        this.leaderboardPunkte = leaderboardPunkte;
    }

    public int getSepCoins() {
        return sepCoins;
    }

    public void setSepCoins(int sepCoins) {
        this.sepCoins = sepCoins;
    }

    public boolean getIsAdmin() {return isAdmin; }

    public void setIsAdmin(boolean isAdmin) {this.isAdmin = isAdmin; }



    @ManyToMany
    @JoinTable(name = "user_friends", joinColumns = @JoinColumn(name = "friend_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    @JsonIgnore
    private Set<Benutzer> friendList = new HashSet<>();



    @ManyToMany(mappedBy = "friendList")
    @JsonBackReference
    private Set<Benutzer> friends = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "friend_requests",
            joinColumns = @JoinColumn(name = "sender_id"),
            inverseJoinColumns = @JoinColumn(name = "receiver_id")
    )

             @JsonIgnore
    private Set<Benutzer> sentFriendRequests = new HashSet<>();

    @ManyToMany(mappedBy = "sentFriendRequests")
    @JsonBackReference
             @JsonIgnore
    private Set<Benutzer> receivedFriendRequests = new HashSet<>();

    public Set<Benutzer> getFriendList() {
        return friendList;
    }

    public void setFriendList(Set<Benutzer> friendList) {
        this.friendList = friendList;
    }

    public int getVerificationCode() {
        return verificationCode;
    }

    public void setVerificationCode(int verificationCode) {
        this.verificationCode = verificationCode;
    }

    public Set<Benutzer> getReceivedFriendRequests() {
        return receivedFriendRequests;
    }

    public void setReceivedFriendRequests(Set<Benutzer> receivedFriendRequests) {
        this.receivedFriendRequests = receivedFriendRequests;
    }

    public Set<Benutzer> getSentFriendRequests() {
        return sentFriendRequests;
    }

    public void setSentFriendRequests(Set<Benutzer> sentFriendRequests) {
        this.sentFriendRequests = sentFriendRequests;
    }

    public String getProfilBildPfad() {
        return profilBildPfad;
    }

    public void setProfilBildPfad(String profilBildPfad) {
        this.profilBildPfad = profilBildPfad;
    }
    public boolean isFriendListPrivate() {
        return isFriendListPrivate;
    }

    public void setFriendListPrivate(boolean friendListPrivate) {
        isFriendListPrivate = friendListPrivate;
    }
}
