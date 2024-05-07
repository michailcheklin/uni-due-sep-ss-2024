package com.example.backend.Benutzer;

import com.example.backend.CSVZuKartenParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = "http://localhost:4200")
public class Benutzer_Controller  {

    @Autowired
    private Benutzer_Service benutzerService;


}
