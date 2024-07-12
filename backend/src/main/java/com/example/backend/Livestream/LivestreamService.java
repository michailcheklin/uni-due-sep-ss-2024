package com.example.backend.Livestream;

import java.io.IOException;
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
        return this.livestreamRepository.findById(duellId).orElse(null);
    }

    public void broadcast(Long duellId, DuellMessage duellMessage) {
        var livestream = this.findByDuellId(duellId);
        if (livestream == null)
            return;
        List<String> viewers = livestream.viewerSessionIds;
        if (viewers == null)
            return;
        for (String viewer : viewers) {
            this.livestreamSocketHandler.sendMessage(viewer, duellMessage);
        }
    }

    public void startStream(Long duellId) throws IOException {
        if (!this.livestreamRepository.findById(duellId).isEmpty()) {
            throw new IOException("Das Duell wird bereits gestreamt");
        }
        this.livestreamRepository.save(new Livestream(duellId));
    }

    public void addViewer(String sessionId, Long duellId) {
        Livestream livestream = this.livestreamRepository.findById(duellId).get();
        livestream.viewerSessionIds.add(sessionId);
        livestreamRepository.save(livestream);
    }

    public void removeViewer(String sessionId, Long duellId) {
        Livestream livestream = this.livestreamRepository.findById(duellId).get();
        livestream.viewerSessionIds.remove(sessionId);
        livestreamRepository.save(livestream);
    }

    public void endStream(Long duellId) {
        livestreamRepository.deleteById(duellId);
    }

}
