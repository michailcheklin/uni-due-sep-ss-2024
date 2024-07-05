package com.example.backend.Clan;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;

@Service
public class ClanService {

    @Autowired
    private ClanRepository clanRepository;

    private Benutzer_Repository benutzerRepository;

    public void erstelleClan(String clanName, long userId) {
        Clan clan = new Clan(clanName);
        this.benutzerHinzufuegen(userId, clan.getClandID());
        clanRepository.save(clan);
    }

    public void benutzerHinzufuegen(long userId, long clanId) {
        Clan clan = clanRepository.findById(clanId).orElseThrow(() -> new RuntimeException("Clan nicht gefunden"));
        Benutzer benutzer = benutzerRepository.findById(userId);
    if(benutzer==null) {
        throw new RuntimeException("Benutzer nicht gefunden");
    }
        benutzer.setClan(clan.getClanName());
        clan.getClan().add(benutzer);
        clanRepository.save(clan);
    }

    public List<Clan> alleClans() {
        return clanRepository.findAll();
    }
}
