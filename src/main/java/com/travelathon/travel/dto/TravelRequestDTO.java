package com.travelathon.travel.dto;

import java.util.UUID;

import com.travelathon.travel.entity.EventCategory;

public class TravelRequestDTO {

    private UUID eventId;
    public String name;
    public String email;
    public String phone;
    
    public String fromCity;
    public String toCity;

    public int days;
    public int travelers;

    public EventCategory eventType;

}
