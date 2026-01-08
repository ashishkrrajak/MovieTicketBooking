package movieticketing;

import movieticketing.enums.NotificationType;
import movieticketing.enums.PaymentMethod;
import movieticketing.models.Address;
import movieticketing.models.Booking;
import movieticketing.models.Movie;
import movieticketing.models.Screen;
import movieticketing.models.Show;
import movieticketing.models.Theater;
import movieticketing.models.User;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        MovieTicketBookingSystem system = MovieTicketBookingSystem.getInstance();

        System.out.println("========================================");
        System.out.println("   MOVIE TICKET BOOKING SYSTEM DEMO");
        System.out.println("========================================\n");

        // 1. Add Movies
        System.out.println("--- Adding Movies ---");
        Movie movie1 = new Movie("MOV001", "Inception", "A thief enters dreams to plant ideas",
                148, "English", "Sci-Fi", LocalDateTime.of(2024, 7, 16, 0, 0), "PG-13");
        Movie movie2 = new Movie("MOV002", "The Dark Knight", "Batman faces the Joker",
                152, "English", "Action", LocalDateTime.of(2024, 7, 18, 0, 0), "PG-13");

        system.addMovie(movie1);
        system.addMovie(movie2);

        // 2. Add Theaters
        System.out.println("\n--- Adding Theaters ---");
        Address address1 = new Address("123 Main St", "Mumbai", "Maharashtra", "400001", "India");
        Theater theater1 = new Theater("TH001", "PVR Phoenix", address1);
        theater1.addScreen(new Screen("SCR001", "Screen 1 - IMAX", 10, 15, true, true));
        theater1.addScreen(new Screen("SCR002", "Screen 2", 8, 12, false, false));

        Address address2 = new Address("456 Park Ave", "Mumbai", "Maharashtra", "400002", "India");
        Theater theater2 = new Theater("TH002", "INOX Nariman Point", address2);
        theater2.addScreen(new Screen("SCR003", "Screen 1 - Dolby", 12, 16, false, true));

        system.addTheater(theater1);
        system.addTheater(theater2);

        // 3. Register Users
        System.out.println("\n--- Registering Users ---");
        User user1 = new User("USR001", "John Doe", "john@email.com", "+91-9876543210");
        user1.addNotificationPreference(NotificationType.SMS);
        user1.addNotificationPreference(NotificationType.PUSH_NOTIFICATION);

        User user2 = new User("USR002", "Jane Smith", "jane@email.com", "+91-9876543211");

        system.registerUser(user1);
        system.registerUser(user2);

        // 4. Create Shows
        System.out.println("\n--- Creating Shows ---");
        LocalDateTime showTime1 = LocalDateTime.of(2024, 12, 15, 14, 30);
        LocalDateTime showTime2 = LocalDateTime.of(2024, 12, 15, 18, 0);
        LocalDateTime showTime3 = LocalDateTime.of(2024, 12, 15, 21, 30);

        Show show1 = system.createShow("MOV001", "TH001", "SCR001", showTime1, 1.0);
        Show show2 = system.createShow("MOV001", "TH001", "SCR001", showTime2, 1.2); // Peak hour
        Show show3 = system.createShow("MOV002", "TH002", "SCR003", showTime3, 1.5); // Weekend

        // 5. Search Shows
        System.out.println("\n--- Searching Shows in Mumbai ---");
        List<Show> mumbaiShows = system.searchShows("Mumbai");
        for (Show show : mumbaiShows) {
            System.out.println("  " + show);
        }

        // 6. Display Available Seats
        system.displayAvailableSeats(show1.getShowId());

        // 7. Book Tickets
        System.out.println("\n--- Booking Tickets ---");
        List<String> selectedSeats = Arrays.asList(
                "SCR001-R5S7", "SCR001-R5S8", "SCR001-R5S9"
        );
        Booking booking = system.bookTickets("USR001", show1.getShowId(), selectedSeats);

        // 8. Confirm Booking with Payment
        if (booking != null) {
            System.out.println("\n--- Processing Payment ---");
            system.confirmBooking(booking, PaymentMethod.CREDIT_CARD);
        }

        // 9. Display Updated Seat Availability
        system.displayAvailableSeats(show1.getShowId());

        // 10. Another Booking
        System.out.println("\n--- Second Booking ---");
        List<String> moreSeats = Arrays.asList("SCR001-R8S10", "SCR001-R8S11");
        Booking booking2 = system.bookTickets("USR002", show1.getShowId(), moreSeats);
        if (booking2 != null) {
            system.confirmBooking(booking2, PaymentMethod.UPI);
        }

        // 11. Cancel a Booking
        System.out.println("\n--- Cancelling First Booking ---");
        system.cancelBooking(booking.getBookingId());

        // 12. Final Seat Status
        system.displayAvailableSeats(show1.getShowId());

        System.out.println("\n========================================");
        System.out.println("          DEMO COMPLETED");
        System.out.println("========================================");
    }
}
