package com.grioteproject.platform.site.infra.config;

import com.grioteproject.platform.shared.config.TransactionalServices;
import com.grioteproject.platform.site.application.MediaLibraryService;
import com.grioteproject.platform.site.application.MediaLibraryServiceImpl;
import com.grioteproject.platform.site.application.SiteContentService;
import com.grioteproject.platform.site.application.SiteContentServiceImpl;
import com.grioteproject.platform.site.domain.port.MediaImageStore;
import com.grioteproject.platform.site.domain.port.SiteEntryStore;
import com.grioteproject.platform.storage.domain.StorageService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class SiteServices {

    private final TransactionalServices transactional;

    public SiteServices(TransactionalServices transactional) {
        this.transactional = transactional;
    }

    @Bean
    SiteContentService siteContentService(SiteEntryStore entries, Clock clock) {
        return transactional.wrap(SiteContentService.class, new SiteContentServiceImpl(entries, clock));
    }

    @Bean
    MediaLibraryService mediaLibraryService(MediaImageStore images, SiteEntryStore entries, StorageService storage, Clock clock) {
        return transactional.wrap(MediaLibraryService.class, new MediaLibraryServiceImpl(images, entries, storage, clock));
    }
}
