package com.example.booking_api.service;

import com.example.booking_api.dto.court.CourtRequest;
import com.example.booking_api.dto.court.CourtResponse;
import com.example.booking_api.entity.Court;
import com.example.booking_api.entity.Venue;
import com.example.booking_api.repository.CourtRepository;
import com.example.booking_api.repository.VenueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CourtService {

    private final CourtRepository courtRepository;
    private final VenueRepository venueRepository;

    // ---------------- CREATE ----------------
    public CourtResponse createCourt(String firebaseUid, UUID venueId, CourtRequest req) {
        Venue venue = venueRepository.findById(venueId)
                .orElseThrow(() -> new RuntimeException("Venue not found"));
        checkOwner(venue, firebaseUid);

        Court court = new Court();
        court.setVenue(venue);
        court.setName(req.getName());
        court.setSport(req.getSport());
        court.setPricePerHour(req.getPricePerHour());
        court.setImageUrl(req.getImageUrl());
        court.setIsActive(req.getIsActive());

        courtRepository.save(court);
        return mapToResponse(court);
    }

    // ---------------- LIST ----------------
    public List<CourtResponse> getCourts(UUID venueId) {
        return courtRepository.findByVenueId(venueId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // ---------------- DETAIL ----------------
    public CourtResponse getCourtById(UUID venueId, UUID courtId) {
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new RuntimeException("Court not found"));

        if (!court.getVenue().getId().equals(venueId)) {
            throw new RuntimeException("Court does not belong to this venue");
        }

        return mapToResponse(court);
    }

    // ---------------- UPDATE ----------------
    public CourtResponse updateCourt(String firebaseUid, UUID venueId, UUID courtId, CourtRequest req) {
        Court court = findOwnedCourt(firebaseUid, venueId, courtId);

        court.setName(req.getName());
        court.setSport(req.getSport());
        court.setPricePerHour(req.getPricePerHour());
        court.setIsActive(req.getIsActive());

        courtRepository.save(court);
        return mapToResponse(court);
    }

    // ---------------- DELETE ----------------
    public void deleteCourt(String firebaseUid, UUID venueId, UUID courtId) {
        Court court = findOwnedCourt(firebaseUid, venueId, courtId);

        courtRepository.delete(court);
    }

    // ---------------- OWNERSHIP ----------------
    private Court findOwnedCourt(String firebaseUid, UUID venueId, UUID courtId) {
        Court court = courtRepository.findById(courtId)
                .orElseThrow(() -> new RuntimeException("Court not found"));
        if (!court.getVenue().getId().equals(venueId)) {
            throw new RuntimeException("Court does not belong to this venue");
        }
        checkOwner(court.getVenue(), firebaseUid);
        return court;
    }

    // Spring Security answers AccessDeniedException with 403.
    private void checkOwner(Venue venue, String firebaseUid) {
        if (venue.getOwner() == null || !venue.getOwner().getFirebaseUid().equals(firebaseUid)) {
            throw new AccessDeniedException("Only the venue owner can change its courts");
        }
    }

    // ---------------- MAPPING ----------------
    private CourtResponse mapToResponse(Court c) {
        CourtResponse res = new CourtResponse();
        res.setId(c.getId());
        res.setVenueId(c.getVenue().getId());
        res.setName(c.getName());
        res.setSport(c.getSport());
        res.setPricePerHour(c.getPricePerHour());
        res.setImageUrl(c.getImageUrl());
        res.setIsActive(c.getIsActive());
        return res;
    }
}
