package com.example.backend.Benutzer;

import lombok.Getter;

@Getter
public class BelohnungsAnfrageObjekt {

        private long empfaengerId;
        private int hoeheDerBelohnung;

        BelohnungsAnfrageObjekt(long empfaengerId, int hoeheDerBelohnung) {
            this.empfaengerId = empfaengerId;
            this.hoeheDerBelohnung = hoeheDerBelohnung;
        }

}
