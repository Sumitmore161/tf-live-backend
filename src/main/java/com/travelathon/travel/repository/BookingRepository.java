package com.travelathon.travel.repository;

import com.travelathon.travel.entity.Booking;
import com.travelathon.travel.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {
    List<Booking> findByEmail(String email);
    List<Booking> findByEvent(Event event);
}