package com.travelathon.travel.controller;

import com.travelathon.travel.entity.Event;
import com.travelathon.travel.entity.EventCategory;
import com.travelathon.travel.service.EventService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@CrossOrigin
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @GetMapping
    public Page<Event> getEvents(
            @RequestParam(required = false) EventCategory category,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String country,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,

            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Integer limit,
            @RequestParam(required = false) Integer page) {

        // Default startDate to today if not provided
        if (startDate == null) {
            startDate = LocalDate.now();
        }

        // Default limit to 100, sort by startDate ascending
        Sort sort = Sort.by(Sort.Direction.ASC, "startDate");
        int pageSize = (limit != null && limit > 0) ? limit : 100;
        int pageNumber = (page != null && page >= 0) ? page : 0;
        Pageable pageable = PageRequest.of(pageNumber, pageSize, sort);

        return eventService.filterEvents(
                category, city, country, startDate, endDate, minPrice, maxPrice, pageable);
    }

    @GetMapping("/{id}")
    public Event getEventById(@PathVariable UUID id) {
        return eventService.getEventById(id);
    }
}
