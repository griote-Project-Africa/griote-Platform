package com.grioteproject.platform.depot.infra.schedule;

import com.grioteproject.platform.depot.application.ProofRetention;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Once a night, erases the proofs whose review ended long enough ago. */
@Component
class ProofRetentionJob {

    private static final Logger log = LoggerFactory.getLogger(ProofRetentionJob.class);

    private final ProofRetention retention;
    private final int days;

    ProofRetentionJob(ProofRetention retention, @Value("${app.proofs.retention-days}") int days) {
        this.retention = retention;
        this.days = days;
    }

    @Scheduled(cron = "0 30 3 * * *")
    void purge() {
        try {
            int depots = retention.purgeDecidedMoreThan(days);
            if (depots > 0) log.info("Erased the proofs of {} depots reviewed more than {} days ago", depots, days);
        } catch (RuntimeException failed) {
            // The next night tries again; a failure here must never reach anyone else.
            log.error("Could not erase the old proofs: {}", failed.getMessage());
        }
    }
}
