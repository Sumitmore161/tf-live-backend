package com.travelathon.travel.service;

import com.travelathon.travel.entity.Event;
import com.travelathon.travel.entity.EventCategory;
import com.travelathon.travel.repository.EventRepository;
import com.travelathon.travel.specification.EventSpecification;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;

@Service
public class EventService {

    private final EventRepository eventRepository;
    private final ImagePoolService imagePoolService;

    public EventService(EventRepository eventRepository, ImagePoolService imagePoolService) {
        this.eventRepository = eventRepository;
        this.imagePoolService = imagePoolService;
    }

    public Page<Event> filterEvents(
            EventCategory category,
            String city,
            String country,
            LocalDate startDate,
            LocalDate endDate,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Pageable pageable
    ) {

        Specification<Event> spec = Specification.where(null);

        spec = spec.and(EventSpecification.hasCategory(category));
        spec = spec.and(EventSpecification.hasCity(city));
        spec = spec.and(EventSpecification.hasCountry(country));
        spec = spec.and(EventSpecification.startDateAfter(startDate));
        spec = spec.and(EventSpecification.endDateBefore(endDate));
        spec = spec.and(EventSpecification.priceGreaterThan(minPrice));
        spec = spec.and(EventSpecification.priceLessThan(maxPrice));

        return eventRepository.findAll(spec, pageable);
    }

    public Event getEventById(UUID id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + id));
    }

    /**
     * Updates all existing events that don't have an image URL
     * Assigns a random image based on the event's category
     * @return number of events updated
     */
    public int updateEventsWithoutImages() {
        List<Event> eventsWithoutImages = eventRepository.findEventsWithoutImageUrl();
        int updated = 0;

        for (Event event : eventsWithoutImages) {
            String imageUrl = imagePoolService.getRandomImageUrl(event.getCategory());
            if (imageUrl != null) {
                event.setImageUrl(imageUrl);
                eventRepository.save(event);
                updated++;
            }
        }

        return updated;
    }
}
