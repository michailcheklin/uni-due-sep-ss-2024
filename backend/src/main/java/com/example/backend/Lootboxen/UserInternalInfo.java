package com.example.backend.Lootboxen;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import com.example.backend.karten.Karte;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.example.backend.Benutzer.Benutzer;

@Entity
public class UserInternalInfo {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long userId;

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    @JsonBackReference
    private Benutzer user;

    private int bronzeBoxes;
    private int silverBoxes;
    private int goldBoxes;

    @ManyToMany(cascade = CascadeType.ALL)
    private List<Karte> collectedCards = new ArrayList<>();

    public UserInternalInfo() {
    }

    public UserInternalInfo(Benutzer user) {
        this.user = user;
        this.userId = user.getId();
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Benutzer getUser() {
        return user;
    }

    public void setUser(Benutzer user) {
        this.user = user;
    }

    public int getBronzeBoxes() {
        return bronzeBoxes;
    }

    public void setBronzeBoxes(int bronzeBoxes) {
        this.bronzeBoxes = bronzeBoxes;
    }

    public int getSilverBoxes() {
        return silverBoxes;
    }

    public void setSilverBoxes(int silverBoxes) {
        this.silverBoxes = silverBoxes;
    }

    public int getGoldBoxes() {
        return goldBoxes;
    }

    public void setGoldBoxes(int goldBoxes) {
        this.goldBoxes = goldBoxes;
    }

    public List<Karte> getCollectedCards() {
        return collectedCards;
    }

    public void setCollectedCards(List<Karte> collectedCards) {
        this.collectedCards = collectedCards;
    }

}
