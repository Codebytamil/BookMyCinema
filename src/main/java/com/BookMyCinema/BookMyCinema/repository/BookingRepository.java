package com.BookMyCinema.BookMyCinema.repository;

import com.BookMyCinema.BookMyCinema.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Spring builds this query from the method name:
    // "find bookings where user.id = ?, newest first"
    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);
}