package com.BookMyCinema.BookMyCinema.service;

import com.BookMyCinema.BookMyCinema.model.Show;
import com.BookMyCinema.BookMyCinema.repository.ShowRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ShowService {

    private static final Logger log = LoggerFactory.getLogger(ShowService.class);

    // Cinema time is India time, not the server's time zone (Render runs in UTC)
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    // Four showtimes per day
    private static final List<LocalTime> TIMES = List.of(
            LocalTime.of(10, 0), LocalTime.of(14, 0),
            LocalTime.of(18, 0), LocalTime.of(21, 0));

    @Autowired
    private ShowRepository showRepository;

    public Show addShow(Show show) {
        return showRepository.save(show);
    }

    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    public Show getShowById(Long id) {
        return showRepository.findById(id).orElse(null);
    }

    // Creates shows for the next `days` days, starting tomorrow.
    // Showtimes that already exist are skipped, so running this twice creates nothing new.
    public List<Show> generateUpcomingShows(int days) {
        List<Show> existing = showRepository.findAll();

        // One template per movie + screen pair (copies its price, movie and screen)
        Map<String, Show> templates = new LinkedHashMap<>();
        for (Show s : existing) {
            templates.putIfAbsent(s.getMovie().getId() + "-" + s.getScreen().getId(), s);
        }

        // Showtimes that already exist: "screenId|dateTime"
        Set<String> taken = new HashSet<>();
        for (Show s : existing) {
            taken.add(s.getScreen().getId() + "|" + s.getShowTime());
        }

        List<Show> created = new ArrayList<>();
        LocalDate today = LocalDate.now(INDIA);

        for (int d = 1; d <= days; d++) {
            LocalDate date = today.plusDays(d);
            for (Show t : templates.values()) {
                for (LocalTime time : TIMES) {
                    LocalDateTime when = LocalDateTime.of(date, time);
                    String key = t.getScreen().getId() + "|" + when;
                    if (taken.contains(key)) {
                        continue; // already exists, skip
                    }
                    Show show = new Show(when, t.getPrice(), t.getMovie(), t.getScreen());
                    created.add(showRepository.save(show));
                    taken.add(key);
                }
            }
        }

        log.info("Show generation: created {} new shows for the next {} days", created.size(), days);
        return created;
    }

    // Runs every day at 00:05 India time
    @Scheduled(cron = "0 5 0 * * *", zone = "Asia/Kolkata")
    public void dailyShowGeneration() {
        generateUpcomingShows(3);
    }

    // Runs once each time the server starts (covers the free tier waking up)
    @EventListener(ApplicationReadyEvent.class)
    public void generateOnStartup() {
        generateUpcomingShows(3);
    }
}