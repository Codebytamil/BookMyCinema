package com.BookMyCinema.BookMyCinema.controller;

import com.BookMyCinema.BookMyCinema.model.Show;
import com.BookMyCinema.BookMyCinema.repository.BookingSeatRepository;
import com.BookMyCinema.BookMyCinema.repository.ShowRepository;
import com.BookMyCinema.BookMyCinema.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    @Autowired
    private ShowService showService;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private BookingSeatRepository bookingSeatRepository;

    @PostMapping
    public Show addShow(@RequestBody Show show) {
        return showService.addShow(show);
    }

    @GetMapping
    public List<Show> getAllShows() {
        return showService.getAllShows();
    }

    @GetMapping("/{id}")
    public Show getShowById(@PathVariable Long id) {
        return showService.getShowById(id);
    }

    // GET /api/shows/{id}/booked-seats -> list of seat ids already booked for this show
    @GetMapping("/{id}/booked-seats")
    public List<Long> getBookedSeats(@PathVariable Long id) {
        return bookingSeatRepository.findBookedSeatIdsByShowId(id);
    }

    // POST /api/shows/generate?days=3 -> creates 4 showtimes per day for each movie+screen pair
    @PostMapping("/generate")
    public List<Show> generateShows(@RequestParam int days) {
        Map<String, Show> templates = new LinkedHashMap<>();
        for (Show s : showRepository.findAll()) {
            String key = s.getMovie().getId() + "-" + s.getScreen().getId();
            templates.putIfAbsent(key, s);
        }

        List<LocalTime> times = List.of(
                LocalTime.of(10, 0), LocalTime.of(14, 0),
                LocalTime.of(18, 0), LocalTime.of(21, 0));

        List<Show> created = new ArrayList<>();
        for (int d = 1; d <= days; d++) {
            LocalDate date = LocalDate.now().plusDays(d);
            for (Show t : templates.values()) {
                for (LocalTime time : times) {
                    Show show = new Show(LocalDateTime.of(date, time), t.getPrice(), t.getMovie(), t.getScreen());
                    created.add(showRepository.save(show));
                }
            }
        }
        return created;
    }
}