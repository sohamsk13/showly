package com.showly.web;

import com.showly.entity.City;
import com.showly.entity.Movie;
import com.showly.service.CatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final CatalogService catalog;

    public CatalogController(CatalogService catalog) { this.catalog = catalog; }

    @GetMapping("/cities")
    public List<City> cities() { return catalog.cities(); }

    @GetMapping("/movies")
    public List<Movie> movies(@RequestParam Long cityId) { return catalog.moviesInCity(cityId); }

    @GetMapping("/events")
    public List<Map<String, Object>> events(@RequestParam Long cityId) { return catalog.eventsInCity(cityId); }

    @GetMapping("/movies/{id}")
    public Map<String, Object> movie(@PathVariable Long id, @RequestParam(required = false) Long cityId) {
        return catalog.movieDetail(id, cityId);
    }

    @GetMapping("/events/{id}")
    public Map<String, Object> event(@PathVariable Long id) { return catalog.eventDetail(id); }

    @GetMapping("/shows/{id}/seats")
    public Map<String, Object> seats(@PathVariable Long id) { return catalog.seatMap(id); }
}
