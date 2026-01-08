package movieticketing;

import movieticketing.enums.PaymentMethod;
import movieticketing.enums.SeatType;
import movieticketing.models.Booking;
import movieticketing.models.Movie;
import movieticketing.models.Screen;
import movieticketing.models.Seat;
import movieticketing.models.Show;
import movieticketing.models.Theater;
import movieticketing.models.User;
import movieticketing.services.BookingService;
import movieticketing.services.SearchService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class MovieTicketBookingSystem {
    private static MovieTicketBookingSystem instance;

    private final Map<String, Movie> movies;
    private final Map<String, Theater> theaters;
    private final Map<String, Show> shows;
    private final Map<String, User> users;
    private final SearchService searchService;
    private final BookingService bookingService;
    private final AtomicInteger showCounter;

    private MovieTicketBookingSystem() {
        this.movies = new ConcurrentHashMap<>();
        this.theaters = new ConcurrentHashMap<>();
        this.shows = new ConcurrentHashMap<>();
        this.users = new ConcurrentHashMap<>();
        this.searchService = new SearchService();
        this.bookingService = BookingService.getInstance();
        this.showCounter = new AtomicInteger(0);
    }

    public static synchronized MovieTicketBookingSystem getInstance() {
        if (instance == null) {
            instance = new MovieTicketBookingSystem();
        }
        return instance;
    }

    // Movie Management
    public void addMovie(Movie movie) {
        movies.put(movie.getMovieId(), movie);
        System.out.println("Movie added: " + movie.getTitle());
    }

    public Movie getMovie(String movieId) {
        return movies.get(movieId);
    }

    public List<Movie> getAllMovies() {
        return new ArrayList<>(movies.values());
    }

    // Theater Management
    public void addTheater(Theater theater) {
        theaters.put(theater.getTheaterId(), theater);
        System.out.println("Theater added: " + theater.getName());
    }

    public Theater getTheater(String theaterId) {
        return theaters.get(theaterId);
    }

    // User Management
    public void registerUser(User user) {
        users.put(user.getUserId(), user);
        System.out.println("User registered: " + user.getName());
    }

    public User getUser(String userId) {
        return users.get(userId);
    }

    // Show Management
    public Show createShow(String movieId, String theaterId, String screenId,
                          LocalDateTime startTime, double priceMultiplier) {
        Movie movie = movies.get(movieId);
        Theater theater = theaters.get(theaterId);

        if (movie == null || theater == null) {
            System.out.println("Error: Movie or Theater not found.");
            return null;
        }

        Screen screen = theater.getScreenById(screenId);
        if (screen == null) {
            System.out.println("Error: Screen not found.");
            return null;
        }

        String showId = "SH" + String.format("%06d", showCounter.incrementAndGet());
        Show show = new Show(showId, movie, screen, theater, startTime, priceMultiplier);
        shows.put(showId, show);
        searchService.indexShow(show);

        System.out.println("Show created: " + show);
        return show;
    }

    public Show getShow(String showId) {
        return shows.get(showId);
    }

    // Search functionality
    public List<Show> searchShows(String city) {
        return searchService.searchByCity(city);
    }

    public List<Show> searchShows(String city, String movieId) {
        return searchService.searchByCityAndMovie(city, movieId);
    }

    // Booking functionality
    public Booking bookTickets(String userId, String showId, List<String> seatIds) {
        User user = users.get(userId);
        Show show = shows.get(showId);

        if (user == null || show == null) {
            System.out.println("Error: User or Show not found.");
            return null;
        }

        return bookingService.createBooking(user, show, seatIds);
    }

    public boolean confirmBooking(Booking booking, PaymentMethod paymentMethod) {
        return bookingService.confirmBooking(booking, paymentMethod);
    }

    public boolean cancelBooking(String bookingId) {
        return bookingService.cancelBooking(bookingId);
    }

    // Display Methods
    public void displayAvailableSeats(String showId) {
        Show show = shows.get(showId);
        if (show == null) {
            System.out.println("Show not found.");
            return;
        }

        System.out.println("\n=== Available Seats for " + show.getMovie().getTitle() + " ===");
        System.out.println("Show Time: " + show.getStartTime());
        System.out.println("Screen: " + show.getScreen().getName());

        Map<SeatType, List<Seat>> seatsByType = show.getAvailableSeats().stream()
                .collect(Collectors.groupingBy(Seat::getType));

        for (SeatType type : SeatType.values()) {
            List<Seat> seats = seatsByType.getOrDefault(type, Collections.emptyList());
            System.out.println(type + " (Rs." + show.calculatePrice(new Seat("temp", 1, 1, type)) +
                             "): " + seats.size() + " available");
        }
    }
}
