package com.BookMyCinema.BookMyCinema.service;
import static org.mockito.ArgumentMatchers.any;
import com.BookMyCinema.BookMyCinema.dto.BookingRequest;
import com.BookMyCinema.BookMyCinema.exception.BusinessException;
import com.BookMyCinema.BookMyCinema.exception.ResourceNotFoundException;
import com.BookMyCinema.BookMyCinema.model.*;
import com.BookMyCinema.BookMyCinema.repository.*;


import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit test = database ilama, fake (mock) repositories vechu booking logic mattum test pannrom.
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    @Mock private BookingRepository bookingRepository;
    @Mock private BookingSeatRepository bookingSeatRepository;
    @Mock private UserRepository userRepository;
    @Mock private ShowRepository showRepository;
    @Mock private SeatRepository seatRepository;

    @InjectMocks private BookingService bookingService;

    private User user() {
        User u = new User("Test", "t@test.com", "pw", "USER");
        u.setId(1L);
        return u;
    }

    private Show show(double price) {
        Show s = new Show(LocalDateTime.now().plusDays(1), price, null, null);
        s.setId(10L);
        return s;
    }

    private Seat seat(long id, String number) {
        Seat s = new Seat(number, "REGULAR", null);
        s.setId(id);
        return s;
    }

    @Test
    void booksSeatsAndCalculatesTotal() {
        BookingRequest req = new BookingRequest();
        req.setUserId(1L);
        req.setShowId(10L);
        req.setSeatIds(List.of(5L, 6L));

        when(userRepository.findById(1L)).thenReturn(java.util.Optional.of(user()));
        when(showRepository.findById(10L)).thenReturn(java.util.Optional.of(show(250.0)));
        when(seatRepository.findSeatsForBooking(List.of(5L, 6L)))
                .thenReturn(List.of(seat(5L, "C5"), seat(6L, "C6")));
        when(bookingSeatRepository.findBookedSeatIdsByShowId(10L)).thenReturn(List.of());
        when(bookingRepository.save(any(Booking.class))).thenAnswer(inv -> {
            Booking b = inv.getArgument(0);
            b.setId(100L);
            return b;
        });

        Booking result = bookingService.createBooking(req);

        assertEquals("CONFIRMED", result.getStatus());
        assertEquals(500.0, result.getTotalAmount());
        verify(bookingSeatRepository, times(2)).save(any(BookingSeat.class));
    }

    @Test
    void rejectsSeatAlreadyBookedForThisShow() {
        BookingRequest req = new BookingRequest();
        req.setUserId(1L);
        req.setShowId(10L);
        req.setSeatIds(List.of(5L));

        when(userRepository.findById(1L)).thenReturn(java.util.Optional.of(user()));
        when(showRepository.findById(10L)).thenReturn(java.util.Optional.of(show(250.0)));
        when(seatRepository.findSeatsForBooking(List.of(5L))).thenReturn(List.of(seat(5L, "C5")));
        when(bookingSeatRepository.findBookedSeatIdsByShowId(10L)).thenReturn(List.of(5L));

        BusinessException ex = assertThrows(BusinessException.class,
                () -> bookingService.createBooking(req));
        assertTrue(ex.getMessage().contains("C5"));
        verify(bookingRepository, never()).save(any());
    }

    @Test
    void rejectsUnknownUser() {
        BookingRequest req = new BookingRequest();
        req.setUserId(999L);
        req.setShowId(10L);
        req.setSeatIds(List.of(5L));

        when(userRepository.findById(999L)).thenReturn(java.util.Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookingService.createBooking(req));
    }

    @Test
    void rejectsEmptySeatList() {
        BookingRequest req = new BookingRequest();
        req.setUserId(1L);
        req.setShowId(10L);
        req.setSeatIds(List.of());

        assertThrows(BusinessException.class, () -> bookingService.createBooking(req));
    }
}