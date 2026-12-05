package com.travelathon.travel.config;

import com.travelathon.travel.service.CricApiSyncService;
import com.travelathon.travel.service.EventService;
import com.travelathon.travel.service.EventSyncService;
import com.travelathon.travel.service.OpenF1SyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@EnableScheduling
public class SyncScheduler {

    private static final Logger log = LoggerFactory.getLogger(SyncScheduler.class);

    private final EventSyncService eventSyncService;
    private final OpenF1SyncService openF1SyncService;
    private final CricApiSyncService cricApiSyncService;
    private final EventService eventService;

    public SyncScheduler(EventSyncService eventSyncService,
                         OpenF1SyncService openF1SyncService,
                         CricApiSyncService cricApiSyncService,
                         EventService eventService) {
        this.eventSyncService = eventSyncService;
        this.openF1SyncService = openF1SyncService;
        this.cricApiSyncService = cricApiSyncService;
        this.eventService = eventService;
    }

    /**
     * Runs every 6 hours (at minute 0 of hour 0, 6, 12, 18)
     * Fetches latest events from all external APIs
     */
    @Scheduled(cron = "0 0 */6 * * *")
    public void syncAllSources() {
        log.info("Starting scheduled sync of all event sources...");

        int ticketmasterCount = 0;
        int openf1Count = 0;
        int cricketCount = 0;

        try {
            ticketmasterCount = eventSyncService.syncTicketmasterEvents();
            log.info("Ticketmaster sync completed: {} new events", ticketmasterCount);
        } catch (Exception e) {
            log.error("Ticketmaster sync failed", e);
        }

        try {
            openf1Count = openF1SyncService.syncRacingEvents();
            log.info("OpenF1 sync completed: {} new events", openf1Count);
        } catch (Exception e) {
            log.error("OpenF1 sync failed", e);
        }

        try {
            cricketCount = cricApiSyncService.syncCricketMatches();
            log.info("CricAPI sync completed: {} new events", cricketCount);
        } catch (Exception e) {
            log.error("CricAPI sync failed", e);
        }

        log.info("Scheduled sync completed. Total new events: {} (TM: {}, OF1: {}, Cricket: {})",
                ticketmasterCount + openf1Count + cricketCount,
                ticketmasterCount, openf1Count, cricketCount);
    }

    /**
     * Runs daily at 3:00 AM
     * Updates any events that are missing images
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void updateMissingImages() {
        log.info("Running daily image update check...");
        int updated = eventService.updateEventsWithoutImages();
        log.info("Daily image update completed: {} events updated", updated);
    }
}