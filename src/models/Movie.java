package movieticketing.models;

import java.time.LocalDateTime;

public class Movie {
    private final String movieId;
    private final String title;
    private final String description;
    private final int durationMinutes;
    private final String language;
    private final String genre;
    private final LocalDateTime releaseDate;
    private final String rating; // PG-13, R, etc.

    public Movie(String movieId, String title, String description, int durationMinutes,
                 String language, String genre, LocalDateTime releaseDate, String rating) {
        this.movieId = movieId;
        this.title = title;
        this.description = description;
        this.durationMinutes = durationMinutes;
        this.language = language;
        this.genre = genre;
        this.releaseDate = releaseDate;
        this.rating = rating;
    }

    // Getters
    public String getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getDurationMinutes() { return durationMinutes; }
    public String getLanguage() { return language; }
    public String getGenre() { return genre; }
    public LocalDateTime getReleaseDate() { return releaseDate; }
    public String getRating() { return rating; }

    @Override
    public String toString() {
        return title + " (" + language + ") - " + genre + " - " + durationMinutes + " mins";
    }
}
