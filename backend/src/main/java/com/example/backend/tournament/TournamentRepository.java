package com.example.backend.tournament;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    Optional<Tournament> findFirstByClanIdOrderByIdDesc(long clanId);
    // remember to edit this function to catch the case with an invalid clan
    // tournament
}
