package com.example.backend.freundschaftsanfragen;


import com.example.backend.Benutzer.AuthentificationService;
import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.util.Objects.isNull;

@Service
public class FriendsListService {


    private final Benutzer_Repository userRepository;



    public FriendsListService (Benutzer_Repository userRepository) {
        this.userRepository = userRepository;
    }

@Transactional
    public void friendRequestAccepted(Long senderId, Long receiverId) {
        Benutzer sender = findUserById(senderId);
        Benutzer receiver = findUserById(receiverId);

        if (receiver.getFriendList() == null) {
            Set<Benutzer> receiverFriends = new HashSet<>();
            receiverFriends.add(sender);
            receiver.setFriendList(receiverFriends);
            sender.getFriendList().add(receiver);
            receiver.getReceivedFriendRequests().remove(sender);
        } else {
            receiver.getReceivedFriendRequests().remove(sender);
            userRepository.save(receiver);
            sender.getFriendList().add(receiver);
            receiver.getFriendList().add(sender);


        }

        userRepository.save(sender);
        userRepository.save(receiver);
    }


    private Benutzer findUserById(Long userId) {

        return userRepository.findById(userId).orElse(null);
    }
    public List<Benutzer> findFriends(Long userId) {
        List<Benutzer> userList;

        userList = userRepository.findById(userId)
                .map(userRepository::findByFriendList)
                .orElse(Collections.emptyList());

        return userList;
    }
    public Benutzer getUserById(Long userId) {
        return userRepository.findById(userId).orElse(null);
    }
    public Benutzer getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }

    public void removeFriend(Long userID, Long friendId) {
        Benutzer user = userRepository.findById(userID).orElse(null);
        Benutzer friend = userRepository.findById(friendId).orElse(null);
        if(user!=null) {
            user.getFriendList().remove(friend);
            friend.getFriendList().remove(user);
            userRepository.save(friend);
            userRepository.save(user);
        }

    }
    @Transactional
    public void updateFriendListPrivacy(Long userId, boolean isPrivate) {
        Benutzer user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setFriendListPrivate(isPrivate);
            userRepository.save(user);
        }
    }


}
