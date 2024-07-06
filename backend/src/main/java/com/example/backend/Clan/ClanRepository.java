package com.example.backend.Clan;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ClanRepository extends JpaRepository<Clan, Long> {
    Optional<Clan> findById(Long id);
    List<Clan> findAll();
}
