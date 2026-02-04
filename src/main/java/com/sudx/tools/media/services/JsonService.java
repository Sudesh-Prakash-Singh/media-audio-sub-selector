package com.sudx.tools.media.services;

import com.sudx.tools.media.models.MkvTrack;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class JsonService {

    @Autowired
    private ObjectMapper mapper;

    public List<MkvTrack> deserializeMetaData(String jsonStr) {
        log.debug(jsonStr);

        var root = mapper.readTree(jsonStr);
        var tracks = root.path("tracks");

        List<MkvTrack> trackList = new ArrayList<>();

        for (var track : tracks) {
            MkvTrack out = new MkvTrack();
            String type = track.path("type").asString("");
            out.setType(MkvTrack.Type.fromString(type));

            int id = track.path("id").asInt();
            out.setId(id);

            var props = track.path("properties");
            String language = props.path("language").asString("");
            out.setLanguage(language);

            String languageIetf = props.path("language_ietf").asString("");
            out.setLanguageIetf(languageIetf);
            boolean isDefault = props.path("default_track").asBoolean();
            out.setDefault(isDefault);
            String name = props.path("track_name").asString("");
            out.setName(name);
            String codecId = props.path("codec_id").asString("");
            out.setCodecId(codecId);

            trackList.add(out);
        }

        return trackList;
    }
}
