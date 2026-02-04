package com.sudx.tools.media.events;

import com.sudx.tools.media.services.MkvService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
@Slf4j
public class MetaDataUpdateEventListener {

    @Autowired
    MkvService mkvService;

    @EventListener
    public void updateMetaData(final MetaDataUpdateEvent event) {
        log.info("MetaDataUpdateEventListener called: {}", event);
        mkvService.updateMetaData(event);
    }
}
