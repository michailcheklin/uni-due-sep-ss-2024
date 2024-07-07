package com.example.backend.Clan;

import java.util.ArrayList;
import java.util.List;

import com.example.backend.Benutzer.Benutzer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Clan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long clandID;

    @Column(unique = true)
    private String clanName;

    private long clanChatId;

    @OneToMany(fetch = FetchType.EAGER)
    private List<Benutzer> clan = new ArrayList<>();

    public Clan() {
        clan = new ArrayList<>();
    }

    public Clan(String clanName) {
        this();
        this.clanName = clanName;
    }
}
