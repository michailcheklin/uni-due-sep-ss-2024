package com.example.backend.Lootboxen;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.karten.Karte;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
import java.util.Random;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
@RequestMapping("/lootboxen")
public class UserInternalInfoController {

    @Autowired
    private UserInternalInfoRepository userInternalInfoRepository;
    @Autowired
    private RandomCardPicker randomCardPicker;
    

    @GetMapping("/{userId}")
    public UserInternalInfo getUserInternalInfo(@PathVariable Long userId) {
        return userInternalInfoRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    @PostMapping("/buy")
    public boolean buyBox(@RequestBody BuyBoxRequest buyBoxRequest) {
        Optional<UserInternalInfo> optionalUserInternalInfo = userInternalInfoRepository.findById(buyBoxRequest.getUserId());
        if (optionalUserInternalInfo.isPresent()) {
            UserInternalInfo userInternalInfo = optionalUserInternalInfo.get();
            // Logic to decrement user's coins and increment box count
            // For example, check if the user has enough coins to buy the box
            Benutzer user = userInternalInfo.getUser();
            
        
            System.out.println("User's SEP coins: " + user.getSepCoins() + ", Box price for " + buyBoxRequest.getRarity() + ": " + getBoxPrice(buyBoxRequest.getRarity()));


            if (user.getSepCoins() >= getBoxPrice(buyBoxRequest.getRarity())) {
                user.setSepCoins(user.getSepCoins() - getBoxPrice(buyBoxRequest.getRarity()));
                switch (buyBoxRequest.getRarity()) {
                    case "bronze":
                        userInternalInfo.setBronzeBoxes(userInternalInfo.getBronzeBoxes() + 1);
                        break;
                    case "silver":
                        userInternalInfo.setSilverBoxes(userInternalInfo.getSilverBoxes() + 1);
                        break;
                    case "gold":
                        userInternalInfo.setGoldBoxes(userInternalInfo.getGoldBoxes() + 1);
                        break;
                }
                userInternalInfoRepository.save(userInternalInfo);
                return true;
            }
        }
        return false;
    }

    @GetMapping("/receiveCards")
    public List<Karte> receiveCards(
            @RequestParam String userId,
            @RequestParam String rarity) {

        List<Karte> cards = new ArrayList<>();

        if ("bronze".equals(rarity)) {
            Random rand = new Random();
                int chance = rand.nextInt(100) + 1; // Random number between 1 and 100
                if (chance <= 5) {
                    cards.add(randomCardPicker.getRandomCard("legendaer"));
                    for (int i = 0; i < 4; i++) {
                    cards.add(randomCardPicker.getRandomCard("normal"));
                    }

                } else if (chance <= 20) { // 5% + 15% = 20%
                    cards.add(randomCardPicker.getRandomCard("selten"));
                    for (int i = 0; i < 4; i++) {
                        cards.add(randomCardPicker.getRandomCard("normal"));
                        }
                } else {
                    for (int i = 0; i < 5; i++) {
                        cards.add(randomCardPicker.getRandomCard("normal"));
                        }
                }


        } else if ("silver".equals(rarity)) {
            Random rand = new Random();
                int chance = rand.nextInt(100) + 1;
                if (chance <= 10) {
                    cards.add(randomCardPicker.getRandomCard("legendaer"));
                    for (int i = 0; i < 4; i++) {
                    cards.add(randomCardPicker.getRandomCard("normal"));
                    }

                } else if (chance <= 35) { 
                    cards.add(randomCardPicker.getRandomCard("selten"));
                    for (int i = 0; i < 4; i++) {
                        cards.add(randomCardPicker.getRandomCard("normal"));
                        }
                } else {
                    for (int i = 0; i < 5; i++) {
                        cards.add(randomCardPicker.getRandomCard("normal"));
                        }
                }
        } else if ("gold".equals(rarity)) {
            Random rand = new Random();
                int chance = rand.nextInt(100) + 1;
                if (chance <= 15) {
                    cards.add(randomCardPicker.getRandomCard("legendaer"));
                    for (int i = 0; i < 4; i++) {
                    cards.add(randomCardPicker.getRandomCard("normal"));
                    }

                } else if (chance <= 40) { 
                    cards.add(randomCardPicker.getRandomCard("selten"));
                    cards.add(randomCardPicker.getRandomCard("selten"));
                    for (int i = 0; i < 3; i++) {
                        cards.add(randomCardPicker.getRandomCard("normal"));
                        }
                } else if (chance <= 65) { 
                    cards.add(randomCardPicker.getRandomCard("selten"));
                    for (int i = 0; i < 4; i++) {
                        cards.add(randomCardPicker.getRandomCard("normal"));
                        }
                    } else {
                    for (int i = 0; i < 5; i++) {
                        cards.add(randomCardPicker.getRandomCard("normal"));
                        }
                }
            }

        Optional<UserInternalInfo> optionalUserInternalInfo = userInternalInfoRepository.findById(Long.parseLong(userId));
        if (optionalUserInternalInfo.isPresent()) {
            UserInternalInfo userInternalInfo = optionalUserInternalInfo.get();
            userInternalInfo.setCollectedCards(cards);
            userInternalInfoRepository.save(userInternalInfo);

        }
        return cards;
    }


    @PutMapping("/update")
    public void updateBoxCount(@RequestBody UpdateBoxCountRequest updateBoxCountRequest) {
        Optional<UserInternalInfo> optionalUserInternalInfo = userInternalInfoRepository.findById(updateBoxCountRequest.getUserId());
        if (optionalUserInternalInfo.isPresent()) {
            UserInternalInfo userInternalInfo = optionalUserInternalInfo.get();
            userInternalInfo.setBronzeBoxes(updateBoxCountRequest.getBoxes().getBronze());
            userInternalInfo.setSilverBoxes(updateBoxCountRequest.getBoxes().getSilver());
            userInternalInfo.setGoldBoxes(updateBoxCountRequest.getBoxes().getGold());
            userInternalInfoRepository.save(userInternalInfo);
        }
    }

    private int getBoxPrice(String rarity) {
        switch (rarity) {
            case "bronze":
                return 50;
            case "silver":
                return 150;
            case "gold":
                return 250;
            default:
                throw new IllegalArgumentException("Invalid box rarity: " + rarity);
        }
    }

    static class BuyBoxRequest {
        private Long userId;
        private String rarity;
    
        public Long getUserId() {
            return userId;
        }
    
        public void setUserId(Long userId) {
            this.userId = userId;
        }
    
        public String getRarity() {
            return rarity;
        }
    
        public void setRarity(String rarity) {
            this.rarity = rarity;
        }
    }
    
    static class UpdateBoxCountRequest {
        private Long userId;
        private BoxCount boxes;
    
        public Long getUserId() {
            return userId;
        }
    
        public void setUserId(Long userId) {
            this.userId = userId;
        }
    
        public BoxCount getBoxes() {
            return boxes;
        }
    
        public void setBoxes(BoxCount boxes) {
            this.boxes = boxes;
        }
    
        static class BoxCount {
            private int bronze;
            private int silver;
            private int gold;
    
            public int getBronze() {
                return bronze;
            }
    
            public void setBronze(int bronze) {
                this.bronze = bronze;
            }
    
            public int getSilver() {
                return silver;
            }
    
            public void setSilver(int silver) {
                this.silver = silver;
            }
    
            public int getGold() {
                return gold;
            }
    
            public void setGold(int gold) {
                this.gold = gold;
            }
        }
    }
}
