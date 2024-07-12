package com.example.backend;

import com.example.backend.Benutzer.Benutzer;
import com.example.backend.Duell.Duell;
import com.example.backend.Duell.DuellController;
import com.example.backend.Duell.DuellService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
public class GegnerFuerDieDuellhistorieErmittlungTest {


    @Mock
    Duell duell1;

    @Mock
    DuellService duellService;

    @InjectMocks
    DuellController duellController;

    @Test
    void gegnerFuerDieDuellhistorieErmittlungTest(){
        MockitoAnnotations.openMocks(this);

            /* Duell 1 */
            when(duell1.getDuellId()).thenReturn(1L);
            when(duell1.getBenutzerA()).thenReturn(42L);
            when(duell1.getBenutzerB()).thenReturn(91L);
            when(duellService.getDuelById(1L)).thenReturn(duell1);


            assertEquals(91L, duellController.getGegner(1L, 42L).getBody());
            assertEquals(42L, duellController.getGegner(1L, 91L).getBody());
            assertEquals(-1L, duellController.getGegner(1L, 6800L).getBody());

            /* Duell 2 */
            when(duell1.getDuellId()).thenReturn(2L);
            when(duell1.getBenutzerA()).thenReturn(160L);
            when(duell1.getBenutzerB()).thenReturn(-420L); // Computer-Gegner
            when(duellService.getDuelById(2L)).thenReturn(duell1);


            assertEquals(-420L, duellController.getGegner(2L, 160L).getBody());
            assertEquals(160L, duellController.getGegner(2L, -420L).getBody());
            assertEquals(-1L, duellController.getGegner(2L, 105L).getBody());


    }
}
