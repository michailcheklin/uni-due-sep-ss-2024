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

    @Autowired
    private Benutzer_Repository benutzerRepository;

    public void erstelleClan(String clanName, long userId) {
        try {
           Clan existingClan = clanRepository.findByClanName(clanName);
            if (existingClan != null) {
                throw new RuntimeException("Clan mit diesem Namen existiert bereits");
            }
        
            Clan clan = new Clan(clanName);
            clanRepository.save(clan);
            this.benutzerHinzufuegen(userId, clan.getClandID());
        } catch (RuntimeException e) {
            System.out.println("Clan konnte nicht erstellt werden: " + e.getMessage());
        }
    }

    public void benutzerHinzufuegen(long userId, long clanId) {
        Clan clan = clanRepository.findById(clanId).orElseThrow(() -> new RuntimeException("Clan nicht gefunden"));
        Benutzer benutzer = benutzerRepository.findById(userId);
        if (benutzer == null) {
            throw new RuntimeException("Benutzer nicht gefunden");
        }
        benutzer.setClan(clan.getClanName());
        clan.getClan().add(benutzer);
        clanRepository.save(clan);
    }

    public List<Clan> alleClans() {

        List<Clan> clans = clanRepository.findAll();

        if (clans.isEmpty()) {
            System.out.println("Keine Clans gefunden");
            throw new RuntimeException("Keine Clans gefunden");
        }

        return clans;
    }

    public Clan clanById(long clanId) {
        return clanRepository.findById(clanId).orElseThrow(() -> new RuntimeException("Clan nicht gefunden"));
    }

    public Clan clanByName(String clanName) {
        if (clanName == null) {
            return null;
        }
        return clanRepository.findByClanName(clanName);
    }

    public void chatClan(long chatId, long clanId) {

        try {
            Clan clan = clanRepository.findById(clanId).orElseThrow(() -> new RuntimeException("Clan nicht gefunden"));
            clan.setClanChatId(chatId);
            clanRepository.save(clan);
        }
        catch (RuntimeException e) {
            throw new RuntimeException("Clan nicht gefunden");
        }
    }
}
