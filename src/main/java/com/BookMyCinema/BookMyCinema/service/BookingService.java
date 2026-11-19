package com.BookMyCinema.BookMyCinema.service;

import com.BookMyCinema.BookMyCinema.dto.BookingRequest;
import com.BookMyCinema.BookMyCinema.model.*;
import com.BookMyCinema.BookMyCinema.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingSeatRepository bookingSeatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Transactional
    public Booking createBooking(BookingRequest request) {
        // 1. Lock the seat rows FIRST (prevents two people booking the same seat at once)
        List<Seat> seats = seatRepository.findSeatsForBooking(request.getSeatIds());

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));
        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new RuntimeException("Show not found"));

        // 2. Check availability for THIS show only
        List<Long> alreadyBooked = bookingSeatRepository.findBookedSeatIdsByShowId(show.getId());
        for (Seat seat : seats) {
            if (alreadyBooked.contains(seat.getId())) {
                throw new RuntimeException("Seat " + seat.getSeatNumber() + " is already booked for this show");
            }
        }

        // 3. Create booking + seat links
        double totalAmount = show.getPrice() * seats.size();
        Booking booking = new Booking("CONFIRMED", totalAmount, LocalDateTime.now(), user, show);
        booking = bookingRepository.save(booking);

        for (Seat seat : seats) {
            bookingSeatRepository.save(new BookingSeat(booking, seat));
        }
        return booking;
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public Booking getBookingById(Long id) {
        return bookingRepository.findById(id).orElse(null);
    }
}