package com.example.backend.freundschaftsanfragen;


import com.example.backend.Benutzer.Benutzer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;

import java.util.Set;


@RestController
@CrossOrigin(origins = "http://localhost:4200")

public class FriendRequestController {

    private final FriendRequestService friendRequestService;


    public FriendRequestController(FriendRequestService friendRequestService) {
        this.friendRequestService = friendRequestService;
    }


    @PostMapping("/friendRequest/sendFriendRequest")
    public ResponseEntity<String> sendFriendRequest(@RequestParam("requestedEmail") String friendEmail,
                                                    @RequestParam("senderId") Long senderId) {
        friendRequestService. sendFriendRequest(friendEmail, senderId);
        return ResponseEntity.ok("Friend request sent successfully");
    }
    @GetMapping("/friendsList/getRequests/{userId}")
    public ResponseEntity<Set<Benutzer>> getFriendRequests(@PathVariable Long userId) {
        Set<Benutzer> requests = friendRequestService.getFriendRequests(userId);
        return ResponseEntity.ok(requests);
    }
}
