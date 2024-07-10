/* package com.example.backend.tournament;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.backend.Lootboxen.UserInternalInfoController;
import com.example.backend.Lootboxen.UserInternalInfoRepository;

import com.example.backend.Lootboxen.UserInternalInfo;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/tournamentRewards")
public class TournamentRewardsController {

    @Autowired
    private TournamentRepository tournamentRepository;

    @Autowired
    private UserInternalInfoRepository userInternalInfoRepository;

    @Autowired
    private Benutzer_Repository benutzerRepository;

    @Autowired
    private UserInternalInfoController userInternalInfoController;

    @PostMapping("/reward")
    public void rewardUsers(long winnerofT) {
        Benutzer winner = benutzerRepository.findById(winnerofT);
        Optional<Tournament> tournament = tournamentRepository.findFirstByClanIdOrderByIdDesc(1);
        if (tournament.isPresent()) {
            Tournament t = tournament.get();

            if (winner != null) {
                // Iterate throug\h the bets and reward the users who bet on the winner
                Map<Long, Long> bets = t.getBets();
                for (Map.Entry<Long, Long> bet : bets.entrySet()) {
                    Long userId = bet.getKey();
                    Long betOnUserId = bet.getValue();

                    if (betOnUserId.equals(winner)) {
                        UserInternalInfo userInternalInfo = userInternalInfoRepository.findById(userId)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                        Benutzer user = userInternalInfo.getUser();
                        user.setSepCoins(user.getSepCoins() + 300);
                        /*
                         * UserInternalInfoController.BuyBoxRequest buyBoxRequest = new
                         * UserInternalInfoController.BuyBoxRequest();
                         * buyBoxRequest.setUserId(userId);
                         * buyBoxRequest.setRarity("gold");
                         * 
                         * userInternalInfoController.buyBox(buyBoxRequest);
                         */

                      /*  benutzerRepository.save(user);
                    }
                }
            } else {
                // Handle the case where no winner is determined
                throw new RuntimeException("Winner could not be determined");
            }
        }
    }
}
*/
