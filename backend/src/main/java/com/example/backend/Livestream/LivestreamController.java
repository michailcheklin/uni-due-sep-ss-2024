package com.example.backend.Livestream;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("livestreams")
@CrossOrigin(origins = "localhost:4200")
public class LivestreamController {
    @Autowired
    LivestreamService livestreamService;

    @GetMapping("/get/all")
    public ResponseEntity<List<Livestream>> getAllStreams() {
        List<Livestream> streams = livestreamService.getAllStreams();
        return ResponseEntity.ok(streams);
    }

}
