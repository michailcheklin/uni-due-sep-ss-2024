package com.example.backend.Benutzer;



import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionRepository extends JpaRepository<Sessions,Long> {
    Sessions findSessionsBySessionID(String sessionId);

    Sessions findBySessionID(String sessionId);

    @Query("SELECT s.accID FROM Sessions s WHERE s.sessionID = :sessionId")
    Long findAccIdBySessionId(@Param("sessionId") String sessionId);

}