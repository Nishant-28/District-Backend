package com.nishant.ticketing_backend.catalog.screening.service;

import com.nishant.ticketing_backend.catalog.common.dto.SeatDTO;
import com.nishant.ticketing_backend.catalog.common.dto.response.ScreeningResponse;
import com.nishant.ticketing_backend.catalog.common.dto.response.SeatAvailabilityResponse;
import com.nishant.ticketing_backend.catalog.common.enums.SeatStatus;
import com.nishant.ticketing_backend.catalog.common.repository.AuditoriumRepository;
import com.nishant.ticketing_backend.catalog.common.repository.SeatInstanceRepository;
import com.nishant.ticketing_backend.catalog.common.repository.SeatRepository;
import com.nishant.ticketing_backend.catalog.screening.model.Screening;
import com.nishant.ticketing_backend.catalog.screening.model.SeatInstance;
import com.nishant.ticketing_backend.catalog.screening.repository.ScreeningRepository;
import com.nishant.ticketing_backend.catalog.show.repository.ShowRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ScreeningService {
    private final SeatInstanceRepository seatInstanceRepository;
    private final ScreeningRepository screeningRepository;
    private final ShowRepository showRepository;
    private final AuditoriumRepository auditoriumRepository;
    private final SeatRepository seatRepository;

    public List<SeatInstance> getSeatMap(UUID screeningID) {
        return seatInstanceRepository.findByScreeningId(screeningID);
    }



    public SeatAvailabilityResponse getSeatAvailability(UUID screeningID) {
        Screening screening = screeningRepository.findById(screeningID).orElseThrow();

        List<SeatInstance> allSeats = seatInstanceRepository.findByScreeningId(screeningID);

        List<SeatDTO> availableSeats = allSeats.stream()
                .filter(si -> si.getStatus() == SeatStatus.AVAILABLE)
                .map(this::mapToSeatDTO)
                .toList();

        List<SeatDTO> bookedSeats = allSeats.stream()
                .filter(si -> si.getStatus() == SeatStatus.BOOKED)
                .map(this::mapToSeatDTO)
                .toList();

        return SeatAvailabilityResponse.builder()
                .screeningId(screeningID)
                .availableSeats(availableSeats)
                .bookedSeats(bookedSeats)
                .totalSeats(allSeats.size())
                .availableCount(availableSeats.size())
                .build();
    }

    private SeatDTO mapToSeatDTO(SeatInstance seatInstance) {
        return SeatDTO.builder()
                .seatId(seatInstance.getSeat().getId())
                .rowLabel(seatInstance.getSeat().getRowLabel())
                .seatNumber(seatInstance.getSeat().getSeatNumber())
                .seatType(seatInstance.getSeat().getSeatType())
                .status(seatInstance.getStatus())
                .price(seatInstance.getPrice())
                .build();
    }

    @Transactional
    public List<ScreeningResponse> getScreeningsByCity(String city) {
        List<Screening> screeningsByCity = screeningRepository.findScreeningsByCity(city);
        return screeningsByCity.stream().map(this::mapToScreeningResponse).toList();
    }

    private ScreeningResponse mapToScreeningResponse(Screening screening) {
        List<SeatInstance> seatInstances = seatInstanceRepository.findByScreeningId(screening.getId());
        int availableSeats = (int) seatInstances.stream()
                .filter(si -> si.getStatus() == SeatStatus.AVAILABLE)
                .count();

        return ScreeningResponse.builder()
                .id(screening.getId())
                .showId(screening.getShow().getId())
                .showTitle(screening.getShow().getTitle())
                .auditoriumId(screening.getAuditorium().getId())
                .auditoriumName(screening.getAuditorium().getName())
                .venueId(screening.getAuditorium().getVenue().getId())
                .venueName(screening.getAuditorium().getVenue().getName())
                .city(screening.getAuditorium().getVenue().getCity())
                .startsAt(screening.getStartsAt())
                .endsAt(screening.getEndsAt())
                .availableSeats(availableSeats)
                .totalSeats(seatInstances.size())
                .isDeleted(screening.getIsDeleted())
                .build();
    }
}
