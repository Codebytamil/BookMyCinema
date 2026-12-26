package com.BookMyCinema.BookMyCinema.controller;

import com.BookMyCinema.BookMyCinema.model.Show;
import com.BookMyCinema.BookMyCinema.repository.BookingSeatRepository;
import com.BookMyCinema.BookMyCinema.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/shows")
public class ShowController {

    @Autowired
    private ShowService showService;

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

    // GET /api/shows/5/booked-seats -> seat ids sold for show 5
    @GetMapping("/{id}/booked-seats")
    public List<Long> getBookedSeats(@PathVariable Long id) {
        return bookingSeatRepository.findBookedSeatIdsByShowId(id);
    }

    // POST /api/shows/generate?days=3 -> create shows for the next N days (safe to repeat)
    @PostMapping("/generate")
    public List<Show> generateShows(@RequestParam(defaultValue = "3") int days) {
        return showService.generateUpcomingShows(days);
    }
}