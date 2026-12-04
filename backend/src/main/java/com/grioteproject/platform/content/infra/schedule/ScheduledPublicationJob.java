package com.grioteproject.platform.content.infra.schedule;

import com.grioteproject.platform.content.application.ScheduledPublication;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Every minute, puts online what the team scheduled. */
@Component
class ScheduledPublicationJob {

    private static final Logger log = LoggerFactory.getLogger(ScheduledPublicationJob.class);

    private final ScheduledPublication publication;

    ScheduledPublicationJob(ScheduledPublication publication) {
        this.publication = publication;
    }

    @Scheduled(cron = "0 * * * * *")
    void publish() {
        try {
            int published = publication.publishDue();
            if (published > 0) log.info("Published {} scheduled pieces of content", published);
        } catch (RuntimeException failed) {
            // The next minute tries again; a failure here must never reach anyone else.
            log.error("Could not publish the scheduled content: {}", failed.getMessage());
        }
    }
}
