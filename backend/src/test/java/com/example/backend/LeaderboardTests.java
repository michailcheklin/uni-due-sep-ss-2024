package com.example.backend;


import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Benutzer.Benutzer_Service;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class LeaderboardTests {

    static Benutzer benutzer = mock(Benutzer.class);
    static Benutzer_Service benutzerService = mock(Benutzer_Service.class);


    @BeforeAll
    static void legeBenutzerServiceAn(){

    }

    @Test
    void leaderboardTest(){
        /*
        * Normale Vergabe der Leaderboardpunkte
        * */
        when(benutzer.getLeaderboardPunkte()).thenReturn(1250);
        doAnswer(invocation -> {
            assertEquals(1250, benutzer.getLeaderboardPunkte());
            benutzerService.gebeLeaderboardpunkte(benutzer.getId(), 1000);
            assertEquals(2250, benutzer.getLeaderboardPunkte());
            return null;
        }).when(benutzerService).gebeLeaderboardpunkte(anyLong(), anyInt());

        /*
        * Leaderboardpunkte können nicht negativ werden
        * */
        when(benutzer.getLeaderboardPunkte()).thenReturn(1250);
        doAnswer(invocation -> {
            assertEquals(1250, benutzer.getLeaderboardPunkte());
            benutzerService.gebeLeaderboardpunkte(benutzer.getId(), -9999999);
            assertEquals(0, benutzer.getLeaderboardPunkte());
            return null;
        }).when(benutzerService).gebeLeaderboardpunkte(anyLong(), anyInt());


    }



}
