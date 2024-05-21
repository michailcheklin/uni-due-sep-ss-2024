package com.example.backend.Benutzer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Set;

import org.springframework.transaction.annotation.Transactional;

@Repository
public interface Benutzer_Repository extends JpaRepository<Benutzer, Long>{
    Benutzer findByEmail(String email);
    Benutzer findByBenutzername(String benutzername);
    Benutzer findById(long id);
    List<Benutzer> findByFriendList(Benutzer user);
    @Transactional
    default void saveFriendRequest(String receiverEmail) {
        Benutzer receiver = findByEmail(receiverEmail);
    }

    @Modifying
    @Transactional
    @Query("UPDATE Benutzer u SET u.isFriendListPrivate = :isPrivate WHERE u.id = :userId")
    void updateFriendListPrivacyById(@Param("userId") Long userId, @Param("isPrivate") boolean isPrivate);

    // Query to retrieve friend list by user ID (for admin use)
    @Query("SELECT u.friendList FROM Benutzer u WHERE u.id = :userId")
    Set<Benutzer> findFriendListByUserId(@Param("userId") Long userId);
}