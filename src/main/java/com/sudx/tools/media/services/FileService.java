package com.sudx.tools.media.services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;

@Service
@Slf4j
public class FileService {

    public List<Path> fetchMedia(String scanPath) throws IOException {
        log.debug("Fetching media files from {}", scanPath);
        Path root = Paths.get(scanPath);
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.toString().toLowerCase().endsWith(".mkv"))
                    .peek(path -> log.debug("media to process: {}", path))
                    .toList();
        }
    }
}
