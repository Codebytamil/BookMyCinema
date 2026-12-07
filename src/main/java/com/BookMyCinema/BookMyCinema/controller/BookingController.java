package com.BookMyCinema.BookMyCinema.controller;

import com.BookMyCinema.BookMyCinema.dto.BookingRequest;
import com.BookMyCinema.BookMyCinema.model.Booking;
import com.BookMyCinema.BookMyCinema.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public Booking createBooking(@RequestBody BookingRequest request) {
        return bookingService.createBooking(request);
    }

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public Booking getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    // GET /api/bookings/user/5 -> booking history of user 5
    @GetMapping("/user/{userId}")
    public List<Booking> getUserBookings(@PathVariable Long userId) {
        return bookingService.getBookingsForUser(userId);
    }

    // GET /api/bookings/5/seats -> seat numbers of booking 5
    @GetMapping("/{id}/seats")
    public List<String> getSeatNumbers(@PathVariable Long id) {
        return bookingService.getSeatNumbersForBooking(id);
    }

    // PUT /api/bookings/5/cancel -> cancel booking 5
    @PutMapping("/{id}/cancel")
    public Booking cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }
}