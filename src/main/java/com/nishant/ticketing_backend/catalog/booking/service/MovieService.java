package com.nishant.ticketing_backend.catalog.booking.service;

import com.nishant.ticketing_backend.catalog.booking.model.Booking;
import com.nishant.ticketing_backend.catalog.common.dto.PaymentDTO;
import com.nishant.ticketing_backend.catalog.common.dto.SeatDTO;
import com.nishant.ticketing_backend.catalog.common.dto.request.BookingRequest;
import com.nishant.ticketing_backend.catalog.common.dto.response.BookingResponse;
import com.nishant.ticketing_backend.catalog.common.enums.BookingStatus;
import com.nishant.ticketing_backend.catalog.common.enums.SeatStatus;
import com.nishant.ticketing_backend.catalog.common.repository.SeatInstanceRepository;
import com.nishant.ticketing_backend.catalog.booking.repository.MoviesRepository;
import com.nishant.ticketing_backend.catalog.payment.model.Payment;
import com.nishant.ticketing_backend.catalog.screening.model.Screening;
import com.nishant.ticketing_backend.catalog.screening.model.SeatInstance;
import com.nishant.ticketing_backend.catalog.screening.repository.ScreeningRepository;
import com.nishant.ticketing_backend.catalog.user.model.User;
import com.nishant.ticketing_backend.catalog.user.repository.UserRepository;
import com.nishant.ticketing_backend.catalog.payment.service.PaymentService;
import com.nishant.ticketing_backend.shared.security.AuthContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MovieService {
    private final MoviesRepository moviesRepository;
    private final SeatInstanceRepository seatInstanceRepository;
    private final UserRepository userRepository;
    private final ScreeningRepository screeningRepository;
    private final PaymentService paymentService;

    @Transactional
    public boolean confirmBooking(UUID bookingId){
        Optional<Booking> optionalBooking = moviesRepository.findById(bookingId);
        if (optionalBooking.isEmpty()) return false;

        Booking booking = optionalBooking.get();
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.getSeatInstances().forEach(seat -> seat.setStatus(SeatStatus.BOOKED));
        moviesRepository.save(booking);
        return true;
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest bookingRequest) {
        UUID currentUserId = AuthContext.getCurrentUserId();

        if (currentUserId == null) {
            throw new RuntimeException("User must be authenticated to create booking");
        }

        // 1. Validate user exists
        User user = userRepository.findById(currentUserId).orElseThrow();

        // 2. Validate screening exists
        Screening screening = screeningRepository.findById(bookingRequest.getScreeningId())
                .orElseThrow();

        // 3. Fetch seat instances with optimistic lock
        List<SeatInstance> seatInstancesList = seatInstanceRepository.findByScreeningIdAndSeatIdInWithLock(
                bookingRequest.getScreeningId(),
                bookingRequest.getSeatIds()
        );

        // 4. Validate all seats exist
        if (seatInstancesList.size() != bookingRequest.getSeatIds().size()) {
            throw new RuntimeException("Seat instances count mismatch");
        }

        // 5. Check seat availability
        List<UUID> unavailableSeats = new ArrayList<>();
        for (SeatInstance si : seatInstancesList) {
            if (si.getStatus() == SeatStatus.BOOKED) {
                unavailableSeats.add(si.getId());
            }
        }
//  Simpler Stream Version >>
//        List<UUID> unavailableSeats = seatInstances.stream()
//                .filter(si -> si.getStatus() != SeatStatus.AVAILABLE)
//                .map(si -> si.getSeat().getId())
//                .collect(Collectors.toList());

        if (!unavailableSeats.isEmpty()) {
            throw new RuntimeException("Some seats are already booked");
        }

        // 6. Calculate total amount
        BigDecimal totalAmount = seatInstancesList.stream()
                .map(SeatInstance::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 7. Create booking
        Booking booking = Booking.builder()
                .userId(user)
                .screeningId(screening)
                .status(BookingStatus.PENDING)
                .totalAmount(totalAmount)
                .createdAt(Instant.now())
                .build();

        booking = moviesRepository.save(booking);

        // 8. Update seat instances
        for (SeatInstance si : seatInstancesList ) {
            si.setStatus(SeatStatus.BOOKED);
            si.setBooking(booking);
        }
        seatInstanceRepository.saveAll(seatInstancesList);

        // 9. Process payment (mock)
        Payment payment = paymentService.processPayment(totalAmount, booking);

        // 10. Confirm booking
        booking.setPayment(payment);
        booking.setStatus(BookingStatus.CONFIRMED);
        moviesRepository.save(booking);

        // 11. Build response
        return buildBookingResponse(booking, seatInstancesList, payment);
    }

    // Get Booking
    @Transactional(readOnly = true)
    public BookingResponse getBooking(UUID bookingId) {
        Booking booking = moviesRepository.findById(bookingId).orElseThrow();
        return buildBookingResponse(booking, booking.getSeatInstances(), booking.getPayment());
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> getUserBookings(UUID userId) {
        List<Booking> bookings = moviesRepository.findByUserId_IdOrderByCreatedAtDesc(userId);

        return bookings.stream()
                .map(booking -> buildBookingResponse(booking, booking.getSeatInstances(), booking.getPayment()))
                .collect(Collectors.toList());
    }

    public BookingResponse buildBookingResponse(Booking booking, List<SeatInstance> seatInstance, Payment payment) {

        List<SeatDTO> seatDTOs = seatInstance.stream()
                .map(si -> SeatDTO.builder()
                        .seatId(si.getSeat().getId())
                        .rowLabel(si.getSeat().getRowLabel())
                        .seatNumber(si.getSeat().getSeatNumber())
                        .seatType(si.getSeat().getSeatType())
                        .status(si.getStatus())
                        .price(si.getPrice())
                        .build())
                .collect(Collectors.toList());

        PaymentDTO paymentDTO = null;
        if (payment != null) {
            paymentDTO = PaymentDTO.builder()
                    .paymentId(payment.getId())
                    .amount(payment.getAmount())
                    .status(payment.getStatus())
                    .gatewayRef(payment.getGatewayRef())
                    .build();
        }

        return BookingResponse.builder()
                .bookingId(booking.getId())
                .userId(booking.getUserId().getId())
                .screeningId(booking.getScreeningId().getId())
                .seats(seatDTOs)
                .totalAmount(booking.getTotalAmount())
                .status(booking.getStatus())
                .payment(paymentDTO)
                .createdAt(booking.getCreatedAt())
                .build();
    }

//    public List<City> getMoviesByCityId(String cityId) {
//        return moviesRepository.findByCity
//    }
}

//        Client → BookingService → (Check Seat Availability)
//               → Lock Seats (Optimistic Lock)
//               → Initiate Payment (Mock)
//               → On Success → Confirm Booking
//               → Publish Event (BOOKING_CONFIRMED)

