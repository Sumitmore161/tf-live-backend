package com.travelathon.travel.repository;

import com.travelathon.travel.entity.Event;
import com.travelathon.travel.entity.EventCategory;
import com.travelathon.travel.entity.EventProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;



public interface EventRepository
                extends JpaRepository<Event, UUID>,
                JpaSpecificationExecutor<Event> {

        Optional<Event> findByExternalIdAndSource(String externalId, EventProvider source);
long countBySource(EventProvider source);

    @Query("SELECT e FROM Event e WHERE e.imageUrl IS NULL OR e.imageUrl = ''")
    List<Event> findEventsWithoutImageUrl();

}
