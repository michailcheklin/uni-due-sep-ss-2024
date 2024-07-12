package com.example.backend.tournament;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {

    Optional<Tournament> findFirstByClanIdOrderByIdDesc(long clanId);

    @Query("SELECT t FROM Tournament t LEFT JOIN FETCH t.matches WHERE t.id = :id")
    Tournament fetchMatchesById(@Param("id") Long id);

    @Query("SELECT t FROM Tournament t LEFT JOIN FETCH t.participants WHERE t.id = :id")
    Tournament fetchParticipantsById(@Param("id") Long id);
}
