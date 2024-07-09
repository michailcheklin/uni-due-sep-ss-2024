package com.example.backend.Benutzer;

import com.example.backend.Lootboxen.UserInternalInfo;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.List;

@Entity
public class Benutzer implements Serializable {

    @Id
    @Setter
    @Getter
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Setter
    @Getter
    @Column(nullable = false, unique = true)
    private String benutzername;

    @Setter
    @Getter
    @Column(nullable = false)
    private String vorname;

    @Setter
    @Getter
    @Column(nullable = false)
    private String nachname;

    @Setter
    @Getter
    @Column(nullable = false, unique = true)
    private String email;

    @Setter
    @Getter
    @Column(nullable = false)
    private LocalDate geburtsdatum;

    @Setter
    @Getter
    @Column(nullable = false)
    private String passwort;

    @Setter
    @Getter
    @Column(nullable = false)
    private int leaderboardPunkte;

    @Setter
    @Getter
    @Column(nullable = false)
    private int sepCoins;

    @Setter
    @Column(nullable = false)
    private boolean isAdmin;

    @Setter
    @Getter
    @Column(nullable = false)
    private int verificationCode;

    @Setter
    @Getter
    @Column(unique = true)
    private String clan;

    @Setter
    @Getter
    private String profilBildPfad;

    @Setter
    @Getter
    private String clan;

    private boolean isFriendListPrivate = false;

    @Getter
    @Setter
    private int[] chatList;

    public Benutzer() {
    }

    public Benutzer(String benutzername, String vorname, String nachname, String email, LocalDate geburtsdatum,
                    String passwort, boolean isAdmin, String profilBildPfad) {
        this.benutzername = benutzername;
        this.vorname = vorname;
        this.nachname = nachname;
        this.email = email;
        this.geburtsdatum = geburtsdatum;
        this.passwort = passwort;
        this.leaderboardPunkte = 0;
        this.sepCoins = 500;
        this.isAdmin = isAdmin;
        this.onlineStatus = OnlineStatus.OFFLINE;
        this.userInternalInfo = new UserInternalInfo(this);
    }

    @Getter
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    @JsonManagedReference
    private UserInternalInfo userInternalInfo;

    @Setter
    @Getter
    @Enumerated(EnumType.STRING)
    private OnlineStatus onlineStatus;

    public boolean getIsAdmin() {
        return isAdmin;
    }

    @Setter
    @Getter
    @ManyToMany
    @JoinTable(name = "user_friends", joinColumns = @JoinColumn(name = "friend_id"), inverseJoinColumns = @JoinColumn(name = "user_id"))
    @JsonIgnore
    private Set<Benutzer> friendList = new HashSet<>();

    @ManyToMany(mappedBy = "friendList")
    @JsonBackReference
    private Set<Benutzer> friends = new HashSet<>();

    @Setter
    @Getter
    @ManyToMany
    @JoinTable(name = "friend_requests", joinColumns = @JoinColumn(name = "sender_id"), inverseJoinColumns = @JoinColumn(name = "receiver_id"))

    @JsonIgnore
    private Set<Benutzer> sentFriendRequests = new HashSet<>();

    @Setter
    @Getter
    @ManyToMany(mappedBy = "sentFriendRequests")
    @JsonBackReference
    @JsonIgnore
    private Set<Benutzer> receivedFriendRequests = new HashSet<>();

    public boolean isFriendListPrivate() {
        return isFriendListPrivate;
    }

    public void setFriendListPrivate(boolean friendListPrivate) {
        isFriendListPrivate = friendListPrivate;
    }

    public int[] getChatList() {
        return chatList;
    }

    public void setChatList(int[] chatList) {
        this.chatList = chatList;
    }
}