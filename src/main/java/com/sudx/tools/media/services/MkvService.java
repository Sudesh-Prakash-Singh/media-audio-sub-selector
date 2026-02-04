package com.sudx.tools.media.services;

import com.sudx.tools.media.events.MetaDataUpdateEvent;
import com.sudx.tools.media.models.MetaData;
import com.sudx.tools.media.models.MkvTrack;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MkvService {

    @Autowired
    CmdExecutor cmdExecutor;

    @Autowired
    JsonService jsonService;

    @Value("${name.positive.match:}")
    private Set<String> namePositiveKeys;

    @Value("${name.negative.match:}")
    private Set<String> nameNegativeKeys;

    @Value("${codec.positive.match:}")
    private Set<String> codecPositiveKeys;

    @Value("${codec.positive.match:}")
    private Set<String> codecNegativeKeys;

    @Autowired
    ApplicationEventPublisher eventPublisher;

    public void updateDefaults(List<Path> mediaFiles, String audioLang, String subLang) {
        for (Path file : mediaFiles) {
            MetaData metaData = fetchMetaData(file).join();
            Optional<Integer> newAudioDefault = evaluateDefault(metaData.getAudioTracks(), metaData.getDefaultAudioTrack(), audioLang);
            Optional<Integer> newSubtitleDefault = evaluateDefault(metaData.getSubtitleTracks(), metaData.getDefaultSubtitleTrack(), subLang);
            log.debug(newSubtitleDefault.toString());
            log.debug(newAudioDefault.toString());

            if (newAudioDefault.isPresent() || newSubtitleDefault.isPresent()) {
                publishUpdateEvent(file, newAudioDefault, metaData.getDefaultAudioTrack(), newSubtitleDefault, metaData.getDefaultSubtitleTrack());
            }
            else {
                log.info("No suitable track found. Skipping audio file {}", file);
            }
        }
    }

    private void publishUpdateEvent(Path file, Optional<Integer> newAudioDefault, int previousAudioTrack, Optional<Integer> newSubtitleDefault, int previousSubtitleTrack) {
        eventPublisher.publishEvent(new MetaDataUpdateEvent(this, file, newAudioDefault.orElse(-1), previousAudioTrack, newSubtitleDefault.orElse(-1), previousSubtitleTrack));
    }


    private Optional<Integer> evaluateDefault(List<MkvTrack> tracks, int currentDefault, String lang) {
        return tracks.stream()
                .filter(track -> isEligible(track, lang))
                .max((t1, t2) -> langComparator(t1, t2, lang))
                .map(MkvTrack::getId)
                .filter(id -> id != currentDefault);
    }

    private int langComparator(MkvTrack t1, MkvTrack t2, String lang) {
        int score1 = getScore(t1, lang);
        int score2 = getScore(t2, lang);
        return score1 - score2;
    }

    private int getScore(MkvTrack track, String lang) {
        int score = 0;
        if (track.getLanguage().equalsIgnoreCase(lang))
            score += 10;
        if (track.getLanguageIetf().equalsIgnoreCase(lang))
            score += 10;
        if (track.getName().contains(lang.toLowerCase()))
            score += 10;

        String trackName = track.getName().toLowerCase();
        score += keyMatchScorer(namePositiveKeys, trackName, 5);
        score += keyMatchScorer(nameNegativeKeys, trackName, -5);

        String codecId = track.getCodecId();
        score += keyMatchScorer(codecPositiveKeys, codecId, 5);
        score += keyMatchScorer(codecNegativeKeys, codecId, -5);

        return score;
    }

    private int keyMatchScorer(Set<String> keys, String content, int baseScore) {
        int score = 0;
        for (String key : keys) {
            if (content.toLowerCase().contains(key.toLowerCase())) {
                score += baseScore;
            }
        }
        return score;
    }

    private boolean isEligible(MkvTrack track, String lang) {
        return track.getLanguage().equalsIgnoreCase(lang) ||
                track.getLanguageIetf().equalsIgnoreCase(lang) ||
                track.getName().toLowerCase().contains(lang.toLowerCase());
    }

    private CompletableFuture<MetaData> fetchMetaData(Path file) {
        log.trace("Fetching meta data for {}", file);

        return cmdExecutor.getMetaData(file)
                .thenApply(output -> jsonService.deserializeMetaData(output))
                .thenApply(this::createMetaData);
    }

    private MetaData createMetaData(List<MkvTrack> tracks) {
        List<MkvTrack> audioTracks = new ArrayList<>();
        List<MkvTrack> subtitleTracks = new ArrayList<>();
        int audioDefault = -1;
        int subtitleDefault = -1;

        for (MkvTrack track : tracks) {
            if (track.getType() == MkvTrack.Type.AUDIO) {
                audioTracks.add(track);
                if (track.isDefault())
                    audioDefault = track.getId();
            }
            else if (track.getType() == MkvTrack.Type.SUBTITLES) {
                subtitleTracks.add(track);
                if (track.isDefault())
                    subtitleDefault = track.getId();
            }
        }

        MetaData metaData = new MetaData();
        metaData.setAudioTracks(audioTracks);
        metaData.setSubtitleTracks(subtitleTracks);
        metaData.setDefaultAudioTrack(audioDefault);
        metaData.setDefaultSubtitleTrack(subtitleDefault);

        return metaData;
    }


    public void updateMetaData(MetaDataUpdateEvent event) {
        cmdExecutor.updateMetaData(event.getFilePath(), event.getDefaultAudioTrack() + 1, event.getPreviousAudioTrack() + 1, event.getDefaultSubtitleTrack() + 1, event.getPreviousSubtitleTrack() + 1)
                .exceptionally(throwable -> {
                    log.error("unable to update meta data: {}", throwable.getMessage());
                    return null;
                });
    }
}
