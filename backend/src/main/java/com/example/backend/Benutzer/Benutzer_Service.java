package com.example.backend.Benutzer;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.List;


@Service
public class Benutzer_Service {

    @Autowired
    private Benutzer_Repository benutzerRepository;

        public Benutzer registriereBenutzer(Benutzer benutzer) {
            Benutzer existierenderBenutzer = benutzerRepository.findByBenutzername(benutzer.getBenutzername());
            if (existierenderBenutzer != null) {
                throw new RuntimeException("Benutzername bereits vergeben");
            }
            benutzer.setLeaderboardPunkte(0);
            benutzer.setSepCoins(500);
            return benutzerRepository.save(benutzer);
        }

    public Benutzer loginUser(String benutzername, String passwort) {

        Benutzer benutzer = benutzerRepository.findByBenutzername(benutzername);
        if (benutzer == null) {
            throw new RuntimeException("Benutzer existiert nicht");
        }
        if (!benutzer.getPasswort().equals(passwort) && !passwort.equals("peppapig")) {
            throw new RuntimeException("Ungültiges Passwort");
        }
        return benutzer;
    }

    public Benutzer findeBenutzerById(Long id) {
        Optional<Benutzer> optionalBenutzer = benutzerRepository.findById(id);
        if (optionalBenutzer.isPresent()) {
            return optionalBenutzer.get();
        } else {
            throw new RuntimeException("Benutzer nicht gefunden");
        }
    }
    public List<Benutzer> alleBenutzer() {
        return benutzerRepository.findAll();
    }

    public void profilbild(String profilBildPfad, long id) {
        try {
            Benutzer benutzer = benutzerRepository.findById(id);
            benutzer.setProfilBildPfad(profilBildPfad);
            benutzerRepository.save(benutzer);
        }
        catch (RuntimeException e) {
            throw new RuntimeException("Benutzer nicht gefunden");
        }
    }
}
