package com.example.backend.karten;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface KarteRepository extends CrudRepository<Karte, Long> {
    @Query("SELECT k FROM Karte k WHERE k.seltenheit = :seltenheit")
    List<Karte> findBySeltenheit(@Param("seltenheit") Seltenheit seltenheit);
}