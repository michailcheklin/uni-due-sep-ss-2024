package com.example.backend.Decks;

import com.example.backend.CSVZuKartenParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class Deck_Controller {

    @Autowired
    private Deck_Service deckService;


}