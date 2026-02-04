package com.sudx.tools.media.models;

import lombok.Data;

import java.util.List;

@Data
public class MetaData {

    private List<MkvTrack> audioTracks;
    private List<MkvTrack> subtitleTracks;
    private int defaultAudioTrack;
    private int defaultSubtitleTrack;
}
