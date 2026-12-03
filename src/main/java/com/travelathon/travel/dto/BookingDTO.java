package com.travelathon.travel.dto;

import java.util.UUID;

public class BookingDTO {

    private UUID eventId;
    public String name;
    public String email;
    public String phone;

    public String fromCity;
    public String toCity;

    public int days;
    public int travelers;

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }
}