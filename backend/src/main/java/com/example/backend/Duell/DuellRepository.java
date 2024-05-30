package com.example.backend.Duell;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DuellRepository extends JpaRepository<Duell, Long> {
    // Spezifische Methoden für die Duell-Datenbankoperationen, falls erforderlich
}



