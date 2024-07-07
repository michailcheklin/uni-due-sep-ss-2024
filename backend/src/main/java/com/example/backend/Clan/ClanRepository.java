package com.example.backend.Clan;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClanRepository extends JpaRepository<Clan, Long> {
    List<Clan> findAll();
    Clan findByClanName(String clanName);
}
