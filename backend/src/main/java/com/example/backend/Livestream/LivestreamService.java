package com.example.backend.Livestream;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.example.backend.Duell.DuellMessage;

@Service
public class LivestreamService {

    @Autowired
    LivestreamRepository livestreamRepository;

    LivestreamSocketHandler livestreamSocketHandler;

    public LivestreamService(@Lazy @Qualifier("LivestreamHandler") LivestreamSocketHandler livestreamSocketHandler) {
        this.livestreamSocketHandler = livestreamSocketHandler;
    }

    public List<Livestream> getAllStreams() {
        return this.livestreamRepository.findAll();
    }

    public Livestream findByDuellId(Long duellId) {
        return this.livestreamRepository.getById(duellId);
    }

    public void broadcast(Long duellId, DuellMessage duellMessage) {
        List<String> viewers = this.findByDuellId(duellId).viewerSessionIds;
        for (String viewer : viewers) {
            this.livestreamSocketHandler.sendMessage(viewer, duellMessage);
        }
    }

    public void startStream(Long duellId) {
        this.livestreamRepository.save(new Livestream(duellId));
    }

    public void addViewer(String sessionId, Long duellId) {
        Livestream livestream = this.livestreamRepository.getById(duellId);
        livestream.viewerSessionIds.add(sessionId);
        livestreamRepository.save(livestream);
    }

    public void endStream(Long duellId) {
        livestreamRepository.deleteById(duellId);
    }

}
