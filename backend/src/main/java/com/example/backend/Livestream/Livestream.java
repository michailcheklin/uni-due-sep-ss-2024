package com.example.backend.Livestream;

import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
public class Livestream {
    @Id
    long duellId;

    List<String> viewerSessionIds;

    public Livestream(long duellId) {
        this.duellId = duellId;
    }

}
