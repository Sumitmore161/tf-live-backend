package com.travelathon.travel.controller;

import com.travelathon.travel.client.TicketmasterClient;
import com.travelathon.travel.entity.Event;
import com.travelathon.travel.repository.EventRepository;
import com.travelathon.travel.service.CricApiSyncService;
import com.travelathon.travel.service.EventService;
import com.travelathon.travel.service.EventSyncService;
import com.travelathon.travel.service.GroqPricingService;
import com.travelathon.travel.service.OpenF1SyncService;

import java.util.UUID;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin
public class AdminController {

    private final EventSyncService syncService;
    private final OpenF1SyncService openF1SyncService;
    private final CricApiSyncService cricApiSyncService;
    private final GroqPricingService groqPricingService;
    private final EventRepository eventRepository;
    private final TicketmasterClient ticketmasterClient;
    private final EventService eventService;

    public AdminController(EventSyncService syncService,
            OpenF1SyncService openF1SyncService,
            CricApiSyncService cricApiSyncService,
             GroqPricingService groqPricingService,
            EventRepository eventRepository,
            TicketmasterClient ticketmasterClient,
            EventService eventService) {
        this.syncService = syncService;
        this.openF1SyncService = openF1SyncService;
        this.cricApiSyncService = cricApiSyncService;
        this.groqPricingService = groqPricingService;
        this.eventRepository = eventRepository;
        this.ticketmasterClient = ticketmasterClient;
        this.eventService = eventService;
    }
    

    @PostMapping("/sync/ticketmaster")
    public String syncTicketmaster() throws Exception {
        int count = syncService.syncTicketmasterEvents();
        return count + " events synced successfully";
    }

    @PostMapping("/sync/openf1")
    public String syncOpenF1() throws Exception {
        int count = openF1SyncService.syncRacingEvents();
        return count + " racing events synced successfully";
    }

    @PostMapping("/sync/cricket")
    public String syncCricket() throws Exception {
        int count = cricApiSyncService.syncCricketMatches();
        return count + " cricket matches synced successfully";
    }

    
    @PostMapping("/pricing/{eventId}")
    public String generatePricing(@PathVariable UUID eventId) throws Exception {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new RuntimeException("Event not found"));

        groqPricingService.estimateAndUpdate(event);

        return "Pricing generated successfully";
    }

    @PostMapping("/update-images")
    public String updateEventsWithoutImages() {
        int updated = eventService.updateEventsWithoutImages();
        return updated + " events updated with images";
    }

    @PostMapping("/sync/all")
    public String syncAllSources() throws Exception {
        int ticketmaster = syncService.syncTicketmasterEvents();
        int openf1 = openF1SyncService.syncRacingEvents();
        int cricket = cricApiSyncService.syncCricketMatches();
        return String.format("Synced: %d Ticketmaster, %d OpenF1, %d Cricket (Total: %d)",
                ticketmaster, openf1, cricket, ticketmaster + openf1 + cricket);
    }
}
