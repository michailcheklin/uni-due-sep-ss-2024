package com.example.backend.Livestream;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class LivestreamService {

    @Autowired
    LivestreamRepository livestreamRepository;

    public List<Livestream> getAllStreams() {
        return this.livestreamRepository.findAll();
    }

}
