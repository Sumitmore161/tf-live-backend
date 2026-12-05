package com.travelathon.travel.controller;

import com.travelathon.travel.dto.BookingDTO;
import com.travelathon.travel.dto.TravelRequestDTO;
import com.travelathon.travel.entity.Booking;
import com.travelathon.travel.entity.EventCategory;
import com.travelathon.travel.service.BookingService;
import com.travelathon.travel.service.TravelPricingService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class BookingController {

    private final BookingService service;
    private final TravelPricingService pricingService;

    public BookingController(BookingService service, TravelPricingService pricingService) {
        this.service = service;
        this.pricingService = pricingService;
    }

    @GetMapping("/bookings")
    public List<Booking> getBookingsByEmail(@AuthenticationPrincipal String email) {
        return service.getBookingsByEmail(email);
    }

    @PostMapping("/bookings")
    public Booking createBooking(@RequestBody BookingDTO dto) throws Exception {
        // Convert BookingDTO to TravelRequestDTO for pricing estimation
        TravelRequestDTO pricingDto = new TravelRequestDTO();
        pricingDto.name = dto.name;
        pricingDto.email = dto.email;
        pricingDto.phone = dto.phone;
        pricingDto.fromCity = dto.fromCity;
        pricingDto.toCity = dto.toCity;
        pricingDto.days = dto.days;
        pricingDto.travelers = dto.travelers;
        pricingDto.eventType = EventCategory.CONCERT; // Default, will be overridden by event's category

        BigDecimal estimatedPrice = pricingService.estimate(pricingDto).estimatedPrice;
        return service.createBooking(dto, estimatedPrice);
    }

    @DeleteMapping("/bookings/{bookingId}")
    public String cancelBooking(@PathVariable UUID bookingId) {
        return service.cancelBooking(bookingId);
    }
}