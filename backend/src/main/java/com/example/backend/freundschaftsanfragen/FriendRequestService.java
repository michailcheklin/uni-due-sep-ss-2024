package com.example.backend.freundschaftsanfragen;



import com.example.backend.Benutzer.AuthentificationService;
import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;


import com.example.backend.Email.FriendRequestEmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Service
public class FriendRequestService {

@Autowired
    private final Benutzer_Repository userRepository;
    private final FriendRequestEmailService friendRequestEmailService;
    private final AuthentificationService  authentificationService;




    public FriendRequestService(Benutzer_Repository userRepository, FriendRequestEmailService friendRequestEmailService, AuthentificationService authentificationService) {
        this.userRepository = userRepository;
        this.friendRequestEmailService= friendRequestEmailService;


        this.authentificationService = authentificationService;
    }
    public void sendFriendRequest(String receiverEmail, Long sessionId) {
        userRepository.saveFriendRequest(receiverEmail);
        Benutzer friend = userRepository.findByEmail(receiverEmail);
       // Benutzer userBySessionID = authentificationService.getUserBySessionID(sessionId);
        Optional<Benutzer> sender1 = userRepository.findById(sessionId);
        if(!sender1.isPresent()){
            throw new RuntimeException("Sender not found");
        }
        Benutzer sender = sender1.get();

       // Benutzer sender = userRepository.findById(userBySessionID.getId()).orElse(null);
        friendRequestEmailService.sendFriendshipRequestEmail(friend, sender);
        sender.getSentFriendRequests().add(friend);
        userRepository.save(sender);
    }

    public Set<Benutzer> getFriendRequests(Long userId) {
        Benutzer user = userRepository.findById(userId).orElse(null);
        return user != null ? user.getReceivedFriendRequests() : new HashSet<>();
    }


}









