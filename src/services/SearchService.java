package movieticketing.services;

import movieticketing.models.Show;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SearchService {
    private final Map<String, List<Show>> showsByCity;
    private final Map<String, List<Show>> showsByMovie;

    public SearchService() {
        this.showsByCity = new HashMap<>();
        this.showsByMovie = new HashMap<>();
    }

    public void indexShow(Show show) {
        String city = show.getTheater().getAddress().getCity().toLowerCase();
        showsByCity.computeIfAbsent(city, k -> new ArrayList<>()).add(show);

        String movieId = show.getMovie().getMovieId();
        showsByMovie.computeIfAbsent(movieId, k -> new ArrayList<>()).add(show);
    }

    public List<Show> searchByCity(String city) {
        return showsByCity.getOrDefault(city.toLowerCase(), Collections.emptyList());
    }

    public List<Show> searchByMovie(String movieId) {
        return showsByMovie.getOrDefault(movieId, Collections.emptyList());
    }

    public List<Show> searchByCityAndMovie(String city, String movieId) {
        return searchByCity(city).stream()
                .filter(show -> show.getMovie().getMovieId().equals(movieId))
                .collect(Collectors.toList());
    }

    public List<Show> searchByDateRange(String city, LocalDateTime start, LocalDateTime end) {
        return searchByCity(city).stream()
                .filter(show -> !show.getStartTime().isBefore(start) && !show.getStartTime().isAfter(end))
                .collect(Collectors.toList());
    }
}
