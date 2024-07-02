package com.example.backend.Livestream;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/livestream")
@CrossOrigin(origins = "http://localhost:4200")
public class LivestreamController {
    @Autowired
    LivestreamService livestreamService;

    @GetMapping("/get/all")
    public ResponseEntity<Long[]> getAllStreams() {
        List<Livestream> streams = livestreamService.getAllStreams();
        Long[] streamIds = streams.stream().map(stream -> stream.duellId).toArray(Long[]::new);
        return ResponseEntity.ok(streamIds);
    }

    @PostMapping("createStream")
    public ResponseEntity createStream(@RequestBody long duellId) {
        try {this.livestreamService.startStream(duellId);}
        catch (Exception e) {
            return ResponseEntity.status(400).body(e.getMessage());
        }
        return ResponseEntity.ok("Stream erfolgreich erstellt");
    }

}
