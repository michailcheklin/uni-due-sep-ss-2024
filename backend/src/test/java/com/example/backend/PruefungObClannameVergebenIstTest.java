package com.example.backend;


import com.example.backend.Clan.Clan;
import com.example.backend.Clan.ClanRepository;
import com.example.backend.Clan.ClanService;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
public class PruefungObClannameVergebenIstTest {

    static final String doppeltVergebenerClanname = "JUnit Legends";
    static final String andererClanname = "FooBar Fighters";
    static final String nochEinAndererClanname = "Mailer-Daemons";

    @Mock
    ClanRepository clanRepository = mock(ClanRepository.class);

    @Mock
    ClanService clanService = mock(ClanService.class);

    @Test
    void pruefungObClannameVergebenIstTest() {
        MockitoAnnotations.openMocks(this);

        doAnswer(invocation -> {
            clanService.erstelleClan(doppeltVergebenerClanname, 17L);
            assertEquals(1, clanRepository.findAll().stream().filter(x -> x.getClanName().equals(doppeltVergebenerClanname)).toList().size());
            assertEquals(1, clanRepository.findAll().size());

            clanService.erstelleClan(doppeltVergebenerClanname, 24L);
            assertEquals(1, clanRepository.findAll().stream().filter(x -> x.getClanName().equals(doppeltVergebenerClanname)).toList().size());
            assertEquals(1, clanRepository.findAll().size());

            clanService.erstelleClan(nochEinAndererClanname, 33L);
            assertEquals(1, clanRepository.findAll().stream().filter(x -> x.getClanName().equals(nochEinAndererClanname)).toList().size());
            assertEquals(2, clanRepository.findAll().size());

            clanService.erstelleClan(andererClanname, 24L);
            assertEquals(1, clanRepository.findAll().stream().filter(x -> x.getClanName().equals(andererClanname)).toList().size());
            assertEquals(3, clanRepository.findAll().size());

            return null;
        });


    }

}
