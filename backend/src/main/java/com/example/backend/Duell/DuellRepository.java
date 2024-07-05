package com.example.backend.Duell;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface DuellRepository extends JpaRepository<Duell, Long> {

    @Query("SELECT d FROM Duell d WHERE d.benutzerA = :userId OR d.benutzerB = :userId")
    List<Duell> findByUserId(@Param("userId") long userId);

}
