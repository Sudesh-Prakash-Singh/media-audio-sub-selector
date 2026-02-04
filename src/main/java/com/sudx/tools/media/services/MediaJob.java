package com.sudx.tools.media.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

@Service
@Slf4j
public class MediaJob {


    @Value("${scan.path}")
    private String scanPath;

    @Value("${media.audio.lang:jpn}")
    private String audioLang;

    @Value("${media.sub.lang:eng}")
    private String subLang;

    @Autowired
    private FileService fileService;

    @Autowired
    MkvService mkvService;

    @Scheduled(fixedDelay = 600000)
    public void mediaJob() throws IOException {
        log.info("Media Job started");
        List<Path> mediaFiles = fileService.fetchMedia(scanPath);
        mkvService.updateDefaults(mediaFiles, audioLang, subLang);
    }
}
