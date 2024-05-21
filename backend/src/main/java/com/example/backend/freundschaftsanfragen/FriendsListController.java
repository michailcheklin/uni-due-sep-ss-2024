package com.example.backend.freundschaftsanfragen;


import com.example.backend.Benutzer.Benutzer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.Set;

@RestController
@CrossOrigin(origins = "http://localhost:4200")

public class FriendsListController {

    private final FriendsListService friendsListService;


    public FriendsListController(FriendsListService friendsListService) {
        this.friendsListService = friendsListService;
    }


    @CrossOrigin("*")
    @PostMapping("/friendsList/{receiverId}/accepted/{senderId}")
    public ResponseEntity<Map <String, String>> acceptFriendRequest(@PathVariable("receiverId") Long receiverId,
                                                                   @PathVariable("senderId") Long senderId) {
        System.out.println("Freundschaftsanfrage akzeptieren: " + senderId);
        friendsListService.friendRequestAccepted(senderId, receiverId);
        System.out.println("Freundschaftsanfrage akzeptiert " + senderId);
        return ResponseEntity.ok(Collections.singletonMap("message", "Freundschaftsanfrage akzeptiert"));
    }

    @GetMapping("/friendsList/getId/{userId}")
    public ResponseEntity<Benutzer> getUserById(@PathVariable Long userId) {
        Benutzer user = friendsListService.getUserById(userId);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/friendsList/getEm/{email}")
    public ResponseEntity<Benutzer> getUserByEmail(@PathVariable String email) {
        Benutzer user = friendsListService.getUserByEmail(email);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    @DeleteMapping("/friendsList/{userID}/remove/{friendId}")
    public void removeFriend(@PathVariable Long userID, @PathVariable Long friendId) {
        friendsListService.removeFriend(userID, friendId);
    }

    @GetMapping("/admin/friendsList/getList/{userId}")
    public ResponseEntity<List<Benutzer>> getFriendsListByAdmin(@PathVariable Long userId) {
        List<Benutzer> friends = friendsListService.findFriends(userId);
        return ResponseEntity.ok(friends);
    }

    @PutMapping("/friendsList/{userId}/privacy")
    public ResponseEntity<?> updateFriendListPrivacy(@PathVariable Long userId, @RequestBody Map<String, Boolean> request) {
        Boolean isPrivate = request.get("isPrivate");
        if (isPrivate == null) {
            return ResponseEntity.badRequest().body("Request body should contain 'isPrivate' field.");
        }

        friendsListService.updateFriendListPrivacy(userId, isPrivate);

        return ResponseEntity.ok().build();
    }
    @GetMapping("/friendsList/getAllFriends/{userId}")
    public ResponseEntity<List<Benutzer>> getFriendsList(@PathVariable Long userId) {
        List<Benutzer> friends = friendsListService.findFriends(userId);
        return ResponseEntity.ok(friends);
    }




    @GetMapping("/friendsList/getList/{userId}")
    public ResponseEntity<List<Benutzer>> getFriendsList1(
            @PathVariable Long userId,
            @RequestParam Long senderId) {

        Benutzer user = friendsListService.getUserById(userId);
        Benutzer sender = friendsListService.getUserById(senderId);

        // Check if the friend list is private
        if (user.isFriendListPrivate()) {
            // If the requester is not the user themselves or not an admin, deny access
            if (!sender.getId().equals(user.getId()) && !sender.getIsAdmin()) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
            }
        }

        List<Benutzer> friends = friendsListService.findFriends(userId);
        return ResponseEntity.ok(friends);
    }



//kommentar
}
