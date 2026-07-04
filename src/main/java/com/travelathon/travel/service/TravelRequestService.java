package com.travelathon.travel.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.travelathon.travel.dto.TravelRequestDTO;
import com.travelathon.travel.entity.TravelRequest;
import com.travelathon.travel.repository.TravelRequestRepository;

@Service
public class TravelRequestService {

    private final TravelRequestRepository repository;

    public TravelRequestService(TravelRequestRepository repository) {
        this.repository = repository;
    }

    public List<TravelRequest> getRequestsByEmail(String email) {
        return repository.findByEmail(email);
    }
    public TravelRequest saveConfirmed(
            TravelRequestDTO dto,
            BigDecimal estimatedPrice
    ) {

        TravelRequest r = new TravelRequest();

        r.setName(dto.name);
        r.setEmail(dto.email);
        r.setPhone(dto.phone);
        r.setFromCity(dto.fromCity);
        r.setToCity(dto.toCity);
        r.setDays(dto.days);
        r.setTravelers(dto.travelers);
        r.setEventType(dto.eventType);
        r.setEstimatedPrice(estimatedPrice);
        r.setConfirmed(true);

        return repository.save(r);
    }
}
