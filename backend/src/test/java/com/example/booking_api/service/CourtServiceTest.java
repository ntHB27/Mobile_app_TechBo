package com.example.booking_api.service;

import com.example.booking_api.dto.court.CourtRequest;
import com.example.booking_api.entity.Court;
import com.example.booking_api.entity.User;
import com.example.booking_api.entity.Venue;
import com.example.booking_api.entity.enums.SportType;
import com.example.booking_api.repository.CourtRepository;
import com.example.booking_api.repository.VenueRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CourtServiceTest {

    @Mock
    private CourtRepository courtRepository;

    @Mock
    private VenueRepository venueRepository;

    @InjectMocks
    private CourtService courtService;

    private Venue venue;
    private Court court;
    private CourtRequest request;

    @BeforeEach
    void setUp() {
        User owner = new User();
        owner.setId(UUID.randomUUID());
        owner.setFirebaseUid("owner-a");

        venue = new Venue();
        venue.setId(UUID.randomUUID());
        venue.setOwner(owner);

        court = new Court();
        court.setId(UUID.randomUUID());
        court.setVenue(venue);

        request = new CourtRequest();
        request.setName("Court 1");
        request.setSport(SportType.FOOTBALL);
        request.setPricePerHour(new BigDecimal("200000"));
    }

    @Test
    void createCourt_byOwner_saves() {
        when(venueRepository.findById(venue.getId())).thenReturn(Optional.of(venue));

        courtService.createCourt("owner-a", venue.getId(), request);

        verify(courtRepository).save(any(Court.class));
    }

    @Test
    void createCourt_byOtherOwner_isDenied() {
        when(venueRepository.findById(venue.getId())).thenReturn(Optional.of(venue));

        assertThrows(AccessDeniedException.class,
                () -> courtService.createCourt("owner-b", venue.getId(), request));
        verify(courtRepository, never()).save(any());
    }

    @Test
    void updateCourt_byOtherOwner_isDenied() {
        when(courtRepository.findById(court.getId())).thenReturn(Optional.of(court));

        assertThrows(AccessDeniedException.class,
                () -> courtService.updateCourt("owner-b", venue.getId(), court.getId(), request));
        verify(courtRepository, never()).save(any());
    }

    @Test
    void deleteCourt_byOtherOwner_isDenied() {
        when(courtRepository.findById(court.getId())).thenReturn(Optional.of(court));

        assertThrows(AccessDeniedException.class,
                () -> courtService.deleteCourt("owner-b", venue.getId(), court.getId()));
        verify(courtRepository, never()).delete(any());
    }

    @Test
    void deleteCourt_fromAnotherVenuePath_isRejected() {
        when(courtRepository.findById(court.getId())).thenReturn(Optional.of(court));

        assertThrows(RuntimeException.class,
                () -> courtService.deleteCourt("owner-a", UUID.randomUUID(), court.getId()));
        verify(courtRepository, never()).delete(any());
    }
}
