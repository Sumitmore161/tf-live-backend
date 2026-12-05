package com.travelathon.travel.service;

import com.travelathon.travel.dto.BookingDTO;
import com.travelathon.travel.entity.Booking;
import com.travelathon.travel.entity.Event;
import com.travelathon.travel.repository.BookingRepository;
import com.travelathon.travel.repository.EventRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository repository;
    private final EventRepository eventRepository;

    public BookingService(BookingRepository repository, EventRepository eventRepository) {
        this.repository = repository;
        this.eventRepository = eventRepository;
    }

    public List<Booking> getBookingsByEmail(String email) {
        return repository.findByEmail(email);
    }

    public Booking createBooking(BookingDTO dto, BigDecimal estimatedPrice) {
        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new EntityNotFoundException("Event not found with id: " + dto.getEventId()));

        Booking booking = new Booking();

        booking.setName(dto.name);
        booking.setEmail(dto.email);
        booking.setPhone(dto.phone);
        booking.setFromCity(dto.fromCity);
        booking.setToCity(dto.toCity);
        booking.setDays(dto.days);
        booking.setTravelers(dto.travelers);
        booking.setEstimatedPrice(estimatedPrice);
        // booking.setConfirmed(true); // Default is false, will be confirmed later via separate flow
        booking.setEvent(event);

        return repository.save(booking);
    }

    public String cancelBooking(UUID bookingId) {
        if (!repository.existsById(bookingId)) {
            throw new EntityNotFoundException("Booking not found with id: " + bookingId);
        }
        repository.deleteById(bookingId);
        return "Booking cancelled successfully";
    }
}