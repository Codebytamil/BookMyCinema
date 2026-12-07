package com.BookMyCinema.BookMyCinema.service;

import com.BookMyCinema.BookMyCinema.dto.BookingRequest;
import com.BookMyCinema.BookMyCinema.exception.BusinessException;
import com.BookMyCinema.BookMyCinema.exception.ResourceNotFoundException;
import com.BookMyCinema.BookMyCinema.model.*;
import com.BookMyCinema.BookMyCinema.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;

@Service
public class BookingService {

    private static final Logger log = LoggerFactory.getLogger(BookingService.class);

    @Autowired private BookingRepository bookingRepository;
    @Autowired private BookingSeatRepository bookingSeatRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private ShowRepository showRepository;
    @Autowired private SeatRepository seatRepository;

    // Creates a booking. If any step fails, nothing is saved (@Transactional).
    @Transactional
    public Booking createBooking(BookingRequest request) {
        log.info("Booking request: userId={}, showId={}, seatIds={}",
                request.getUserId(), request.getShowId(), request.getSeatIds());

        if (request.getSeatIds() == null || request.getSeatIds().isEmpty()) {
            throw new BusinessException("Select at least one seat");
        }

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id " + request.getUserId()));
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new ResourceNotFoundException("Show not found with id " + request.getShowId()));

        // Lock the seat rows, so two people cannot book the same seat at the same moment
        List<Seat> seats = seatRepository.findSeatsForBooking(request.getSeatIds());

        int requested = new HashSet<>(request.getSeatIds()).size();
        if (seats.size() != requested) {
            log.warn("Seat id mismatch: requested {}, found {}", requested, seats.size());
            throw new ResourceNotFoundException("One or more seat ids do not exist");
        }

        List<Long> alreadyBooked = bookingSeatRepository.findBookedSeatIdsByShowId(show.getId());
        for (Seat seat : seats) {
            if (alreadyBooked.contains(seat.getId())) {
                log.warn("Seat {} already booked for show {}", seat.getSeatNumber(), show.getId());
                throw new BusinessException("Seat " + seat.getSeatNumber() + " is already booked for this show");
            }
        }

        double totalAmount = show.getPrice() * seats.size();
        Booking booking = new Booking("CONFIRMED", totalAmount, LocalDateTime.now(), user, show);
        booking = bookingRepository.save(booking);

        for (Seat seat : seats) {
            bookingSeatRepository.save(new BookingSeat(booking, seat));
        }

        log.info("Booking #{} confirmed for user {}: {} seats, total {}",
                booking.getId(), user.getId(), seats.size(), totalAmount);
        return booking;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + id));
    }

    // Booking history for one user, newest first
    public List<Booking> getBookingsForUser(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException("User not found with id " + userId);
        }
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    // Seat numbers (e.g. "C5", "C6") for one booking
    public List<String> getSeatNumbersForBooking(Long bookingId) {
        if (!bookingRepository.existsById(bookingId)) {
            throw new ResourceNotFoundException("Booking not found with id " + bookingId);
        }
        return bookingSeatRepository.findByBookingId(bookingId).stream()
                .map(bs -> bs.getSeat().getSeatNumber())
                .sorted()
                .toList();
    }

    // Cancels a booking. Seats are released automatically, because only CONFIRMED bookings block seats.
    @Transactional
    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id " + bookingId));

        if ("CANCELLED".equals(booking.getStatus())) {
            throw new BusinessException("Booking #" + bookingId + " is already cancelled");
        }
        if (booking.getShow().getShowTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("This show has already started, so the booking cannot be cancelled");
        }

        booking.setStatus("CANCELLED");
        Booking saved = bookingRepository.save(booking);
        log.info("Booking #{} cancelled. Seats released for show {}", bookingId, booking.getShow().getId());
        return saved;
    }
}