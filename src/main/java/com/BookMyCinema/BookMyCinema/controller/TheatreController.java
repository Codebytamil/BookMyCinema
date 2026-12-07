package com.BookMyCinema.BookMyCinema.controller;

import com.BookMyCinema.BookMyCinema.exception.ResourceNotFoundException;
import com.BookMyCinema.BookMyCinema.model.Theatre;
import com.BookMyCinema.BookMyCinema.service.TheatreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/theatres")
public class TheatreController {

    @Autowired
    private TheatreService theatreService;

    @PostMapping
    public Theatre addTheatre(@RequestBody Theatre theatre) {
        return theatreService.addTheatre(theatre);
    }

    @GetMapping
    public List<Theatre> getAllTheatres() {
        return theatreService.getAllTheatres();
    }

    @GetMapping("/{id}")
    public Theatre getTheatreById(@PathVariable Long id) {
        Theatre theatre = theatreService.getTheatreById(id);
        if (theatre == null) {
            throw new ResourceNotFoundException("Theatre not found with id " + id);
        }
        return theatre;
    }

    // PUT = replace the theatre's details. The id in the URL decides which row changes.
    @PutMapping("/{id}")
    public Theatre updateTheatre(@PathVariable Long id, @RequestBody Theatre updated) {
        if (theatreService.getTheatreById(id) == null) {
            throw new ResourceNotFoundException("Theatre not found with id " + id);
        }
        updated.setId(id);
        return theatreService.addTheatre(updated);
    }
}