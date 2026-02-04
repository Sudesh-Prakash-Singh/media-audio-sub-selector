package com.sudx.tools.media.events;


import lombok.Getter;
import lombok.ToString;
import org.springframework.context.ApplicationEvent;

import java.nio.file.Path;

@Getter
@ToString
public class MetaDataUpdateEvent extends ApplicationEvent {

    public MetaDataUpdateEvent(Object source, Path filePath, int defaultAudioTrack, int previousAudioTrack, int defaultSubtitleTrack, int previousSubtitleTrack) {
        super(source);
        this.defaultAudioTrack = defaultAudioTrack;
        this.defaultSubtitleTrack = defaultSubtitleTrack;
        this.previousAudioTrack = previousAudioTrack;
        this.previousSubtitleTrack = previousSubtitleTrack;
        this.filePath = filePath;
    }

    private final int defaultAudioTrack;
    private final int previousAudioTrack;
    private final int defaultSubtitleTrack;
    private final int previousSubtitleTrack;
    private final Path filePath;
}
