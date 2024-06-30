package com.example.backend.Duell;

import lombok.Getter;
import lombok.ToString;
import org.springframework.transaction.annotation.Transactional;

@Transactional
@ToString
@Getter
public class DuellstatistikUpdateAnfrageObjekt {
    private long duellID;
    private String benutzer;
    private int schluessel;
    private int erhoehung;


    DuellstatistikUpdateAnfrageObjekt(long duellID, String benutzer, int schluessel, int erhoehung) {
        this.duellID = duellID;
        this.benutzer = benutzer;
        this.schluessel = schluessel;
        this.erhoehung = erhoehung;

    }

}
