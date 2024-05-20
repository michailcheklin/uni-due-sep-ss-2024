package com.example.backend.Benutzer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface Benutzer_Repository extends JpaRepository<Benutzer, Long>{
    Benutzer findByEmail(String email);
    Benutzer findByBenutzername(String benutzername);
    List<Benutzer> findByFriendList(Benutzer user);
    @Transactional
    default void saveFriendRequest(String receiverEmail) {
        Benutzer receiver = findByEmail(receiverEmail);
    }

}