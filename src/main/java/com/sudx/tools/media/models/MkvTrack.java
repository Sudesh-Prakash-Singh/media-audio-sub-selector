package com.sudx.tools.media.models;

import lombok.Data;

import java.util.Arrays;

@Data
public class MkvTrack {
    private int id;
    Type type;
    boolean isDefault;
    String name;
    String language;
    String languageIetf;
    String codecId;

    public enum Type {
        VIDEO, AUDIO, SUBTITLES;

        public static Type fromString(String name) {
            return Arrays.stream(Type.values()).filter(t -> t.name().equalsIgnoreCase(name)).findFirst().orElse(null);
        }
    }
}
