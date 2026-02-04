package com.sudx.tools.media.services;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Service
@Slf4j
public class CmdExecutor {

    @Value("${mkvtoolnix.path:}")
    String mkvtoolnixPath;

    Map<String, String> mkvTools;

    @Autowired
    ExecutorService cmdThreadPool;

    @PostConstruct
    public void init() throws IOException {
        if (!mkvtoolnixPath.isEmpty()) {
            log.info("Loading MKV tools from {}", mkvtoolnixPath);
            Path path = Paths.get(this.mkvtoolnixPath);
            try (Stream<Path> paths = Files.walk(path, 1)) {
                mkvTools = paths.filter(Files::isRegularFile)
                        .collect(Collectors.toMap(
                                file -> Optional.ofNullable(file.getFileName())
                                        .map(name -> name.toString().toLowerCase().replaceFirst("\\..*", ""))
                                        .orElse(""),
                                Path::toString));
            }
            log.info("discovered tools: {}", mkvTools);
        }
        else {
            log.info("using system path. make sure MKV tools are accessible from command line.");
            mkvTools = new HashMap<>();
        }
    }

    public CompletableFuture<String> getMetaData(Path file) {
        ProcessBuilder pb = new ProcessBuilder(mkvTools.getOrDefault("mkvmerge", "mkvmerge"), "-J", file.toString());
        return execute(pb);
    }

    private CompletableFuture<String> execute(ProcessBuilder pb) {

        String fullCmd = String.join(" ", pb.command());
        log.info("Executing: {}", fullCmd);

        return CompletableFuture.supplyAsync(() -> {
            String output;
            pb.redirectErrorStream(true);
            try {
                Process p = pb.start();
                try (InputStream is = p.getInputStream()) {
                    output = new String(is.readAllBytes());
                }
                int exitCode = p.waitFor();
                if (exitCode != 0) {
                    throw new CompletionException(new RuntimeException("Process exited with code " + exitCode + ": " + output));
                }
            } catch (IOException | InterruptedException e) {
                throw new CompletionException(e);
            }
            log.debug("command execution completed: {}", output);
            return output;
        }, cmdThreadPool).orTimeout(30, TimeUnit.SECONDS);
    }

    public CompletableFuture<String> updateMetaData(Path file, int defaultAudioTrack, int prevAudioTrack, int defaultSubtitleTrack, int prevSubtitleTrack) {
        List<String> tokens = new ArrayList<>();
        tokens.add(mkvTools.getOrDefault("mkvpropedit", "mkvpropedit"));

        if (defaultAudioTrack != 0) {
            createTrackDefaultCmd(tokens, defaultAudioTrack, true);
            if (prevAudioTrack != 0) {
                createTrackDefaultCmd(tokens, prevAudioTrack, false);
            }
        }

        if (defaultSubtitleTrack != 0) {
            createTrackDefaultCmd(tokens, defaultSubtitleTrack, true);
            if (prevSubtitleTrack != 0) {
                createTrackDefaultCmd(tokens, prevSubtitleTrack, false);
            }
        }

        tokens.add(file.toString());

        ProcessBuilder pb = new ProcessBuilder(tokens);

        return execute(pb);
    }

    private void createTrackDefaultCmd(List<String> tokens, int track, boolean isDefault) {
        tokens.add("--edit");
        tokens.add(String.format("track:%d", track));
        tokens.add("--set");
        tokens.add(String.format("flag-default=%d", isDefault ? 1 : 0));
    }
}
