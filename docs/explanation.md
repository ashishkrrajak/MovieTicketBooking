# Movie Ticket Booking System - Low Level Design

## Table of Contents
1. [Problem Statement](#problem-statement)
2. [Requirements](#requirements)
3. [Design Patterns Used](#design-patterns-used)
4. [Class Design](#class-design)
5. [UML Diagram Explanation](#uml-diagram-explanation)
6. [Code Walkthrough](#code-walkthrough)
7. [Key Design Decisions](#key-design-decisions)
8. [Concurrency Handling](#concurrency-handling)
9. [Extensibility](#extensibility)

---

## Problem Statement

Design a movie ticket booking system (similar to BookMyShow) that can:
- Manage multiple theaters with multiple screens
- Schedule movie shows at different times
- Allow users to search for movies and shows
- Enable seat selection and booking
- Process payments through multiple methods
- Send booking notifications via multiple channels

---

## Requirements

### Functional Requirements
1. **Theater Management**
   - Support multiple theaters in different cities
   - Each theater has multiple screens with different capacities
   - Screens can have different types (IMAX, 3D, Dolby Atmos)

2. **Movie & Show Management**
   - Add and manage movies with metadata (duration, language, genre)
   - Create shows for movies at specific screens and times
   - Support dynamic pricing (peak hours, weekends)

3. **Seat Management**
   - Different seat types (Regular, Premium, VIP, Recliner)
   - Real-time seat availability
   - Seat reservation with timeout

4. **Booking Flow**
   - Search movies by city, theater, or movie name
   - Select show and seats
   - Process payment
   - Confirm booking

5. **Payment Processing**
   - Support multiple payment methods (Credit Card, Debit Card, UPI, Wallet)
   - Handle payment failures and refunds

6. **Notifications**
   - Send booking confirmation via Email, SMS, Push Notification
   - Notify on cancellation with refund details

### Non-Functional Requirements
1. Handle concurrent seat bookings without double-booking
2. Scalable to support multiple cities and theaters
3. Extensible for new payment methods and notification channels
4. Low latency for seat availability checks

---

## Design Patterns Used

### 1. Singleton Pattern
**Used in:** `MovieTicketBookingSystem`, `BookingService`

**Why:** Ensures a single instance of the booking system exists, providing a centralized point of control for all operations.

```java
public static synchronized MovieTicketBookingSystem getInstance() {
    if (instance == null) {
        instance = new MovieTicketBookingSystem();
    }
    return instance;
}
```

### 2. Strategy Pattern
**Used in:** Payment Processing

**Why:** Different payment methods (Credit Card, UPI, Wallet) have different processing logic. Strategy pattern allows:
- Adding new payment methods without modifying existing code
- Uniform interface for all payment types
- Easy testing of individual payment processors

```java
interface PaymentProcessor {
    boolean processPayment(Payment payment);
    boolean refundPayment(Payment payment);
}
```

### 3. Factory Pattern
**Used in:** `PaymentProcessorFactory`

**Why:** Creates the appropriate payment processor based on the payment method, decoupling the creation logic from the booking service.

```java
public static PaymentProcessor getProcessor(PaymentMethod method) {
    return processors.get(method);
}
```

### 4. Observer Pattern
**Used in:** Notification System

**Why:** Multiple notification channels need to be triggered when a booking is confirmed or cancelled. Observer pattern allows:
- Multiple observers (Email, SMS, Push) to subscribe to booking events
- Easy addition of new notification channels
- User-specific notification preferences

```java
interface NotificationObserver {
    void notify(Booking booking, String message);
}
```

### 5. Facade Pattern
**Used in:** `MovieTicketBookingSystem`, `BookingService`

**Why:** Provides a simplified interface to the complex subsystem of theaters, shows, payments, and notifications.

---

## Class Design

### Core Entities

| Class | Responsibility |
|-------|---------------|
| `Movie` | Stores movie metadata (title, duration, genre, etc.) |
| `Theater` | Represents a physical theater with multiple screens |
| `Screen` | Represents a screen with seats and capabilities (3D, Dolby) |
| `Seat` | Individual seat with type, position, and status |
| `Show` | A movie showing at a specific screen and time |
| `User` | Customer with profile and notification preferences |
| `Booking` | Represents a booking with seats, payment, and status |
| `Payment` | Payment details and transaction status |

### Service Classes

| Class | Responsibility |
|-------|---------------|
| `BookingService` | Orchestrates the booking workflow |
| `SearchService` | Indexes and searches shows by various criteria |
| `NotificationService` | Manages notification delivery |
| `PaymentProcessorFactory` | Creates payment processors |
| `MovieTicketBookingSystem` | Main facade for the system |

### Value Objects

| Class | Responsibility |
|-------|---------------|
| `Address` | Immutable address representation |

---

## UML Diagram Explanation

### Key Relationships

#### Composition (Strong Has-A)
- `Theater` **contains** `Screen` (screens cannot exist without theater)
- `Screen` **contains** `Seat` (seats are part of screen)
- `Booking` **has** `Payment` (payment is part of booking)

#### Aggregation (Weak Has-A)
- `Show` **references** `Movie`, `Screen`, `Theater`
- `Booking` **references** `Show`, `User`, `Seat`

#### Interface Implementations
- `CreditCardPaymentProcessor`, `UPIPaymentProcessor`, etc. implement `PaymentProcessor`
- `EmailNotification`, `SMSNotification`, etc. implement `NotificationObserver`

---

## Code Walkthrough

### 1. Creating a Show

```java
public Show createShow(String movieId, String theaterId, String screenId,
                       LocalDateTime startTime, double priceMultiplier) {
    // 1. Validate movie and theater exist
    Movie movie = movies.get(movieId);
    Theater theater = theaters.get(theaterId);
    Screen screen = theater.getScreenById(screenId);

    // 2. Create show with dynamic pricing
    Show show = new Show(showId, movie, screen, theater, startTime, priceMultiplier);

    // 3. Index for search
    searchService.indexShow(show);

    return show;
}
```

### 2. Seat Reservation Flow

```java
// Thread-safe seat reservation in Show class
public synchronized boolean reserveSeats(List<String> seatIds) {
    // 1. Check all seats are available (atomic check)
    for (String seatId : seatIds) {
        if (seatStatusMap.get(seatId) != SeatStatus.AVAILABLE) {
            return false;
        }
    }

    // 2. Reserve all seats (atomic update)
    for (String seatId : seatIds) {
        seatStatusMap.put(seatId, SeatStatus.RESERVED);
    }
    return true;
}
```

### 3. Booking Confirmation with Payment

```java
public boolean confirmBooking(Booking booking, PaymentMethod paymentMethod) {
    // 1. Create payment object
    Payment payment = new Payment(paymentId, booking.getTotalAmount(), paymentMethod);

    // 2. Get appropriate processor (Strategy Pattern)
    PaymentProcessor processor = PaymentProcessorFactory.getProcessor(paymentMethod);

    // 3. Process payment
    boolean success = processor.processPayment(payment);

    if (success) {
        // 4. Confirm booking and seats
        booking.confirm(payment);

        // 5. Send notifications (Observer Pattern)
        notificationService.sendBookingConfirmation(booking);
    }

    return success;
}
```

### 4. Price Calculation

```java
public double calculatePrice(Seat seat) {
    // Base price from seat type
    double basePrice = seat.getType().getBasePrice();

    // Apply multiplier (peak hours, weekends)
    double finalPrice = basePrice * priceMultiplier;

    // Add surcharges for premium features
    if (screen.is3D()) finalPrice += 50;
    if (screen.isDolbyAtmos()) finalPrice += 30;

    return finalPrice;
}
```

---

## Key Design Decisions

### 1. Seat Status Per Show
Each show maintains its own seat status map rather than seats having global status. This allows:
- Same seat to have different statuses across different shows
- Easier cleanup when shows expire
- Better concurrency control per show

### 2. Two-Phase Booking
Booking uses a two-phase approach:
1. **Reserve Phase:** Seats are temporarily reserved (can timeout)
2. **Confirm Phase:** After payment, seats are permanently booked

This prevents users from holding seats indefinitely without paying.

### 3. Dynamic Pricing
Price multiplier is stored per show, allowing:
- Higher prices for peak hours (evening shows)
- Weekend/holiday surcharges
- Special pricing for premieres

### 4. Notification Preferences
Users can choose their notification channels:
```java
user.addNotificationPreference(NotificationType.EMAIL);
user.addNotificationPreference(NotificationType.SMS);
```

Only selected channels receive notifications.

---

## Concurrency Handling

### Thread-Safe Seat Reservation

```java
// Using synchronized for atomic check-and-update
public synchronized boolean reserveSeats(List<String> seatIds) {
    // All-or-nothing reservation
}
```

### Concurrent Data Structures

```java
// ConcurrentHashMap for thread-safe access
private final Map<String, Booking> bookings = new ConcurrentHashMap<>();
private final Map<String, SeatStatus> seatStatusMap = new ConcurrentHashMap<>();
```

### Atomic Counters

```java
// AtomicInteger for thread-safe ID generation
private final AtomicInteger bookingCounter = new AtomicInteger(0);
```

---

## Extensibility

### Adding New Payment Methods
1. Create new class implementing `PaymentProcessor`
2. Register in `PaymentProcessorFactory`
3. No changes needed in `BookingService`

```java
class CryptoPaymentProcessor implements PaymentProcessor {
    @Override
    public boolean processPayment(Payment payment) {
        // Crypto payment logic
    }
}
```

### Adding New Notification Channels
1. Create new class implementing `NotificationObserver`
2. Register in `NotificationService`
3. Add to `NotificationType` enum

```java
class WhatsAppNotification implements NotificationObserver {
    @Override
    public void notify(Booking booking, String message) {
        // WhatsApp notification logic
    }
}
```

### Adding New Seat Types
1. Add to `SeatType` enum with base price
2. Update seat allocation logic in `Screen`

### Adding New Features
- **Coupons/Discounts:** Create `DiscountStrategy` interface
- **Loyalty Points:** Add to `User` class
- **Food Ordering:** Create `FoodOrder` class linked to `Booking`
- **Reviews/Ratings:** Create `Review` class linked to `Movie`

---

## Time and Space Complexity

| Operation | Time Complexity | Space Complexity |
|-----------|----------------|------------------|
| Search shows by city | O(1) | O(S) |
| Get available seats | O(N) | O(1) |
| Reserve seats | O(K) | O(1) |
| Confirm booking | O(K) | O(1) |

Where S = number of shows, N = seats per screen, K = seats being booked

---

## Interview Tips

1. **Start with Requirements:** Clarify if the system needs real-time updates, multiple cities, seat selection UI, etc.

2. **Identify Core Entities:** Movie, Theater, Screen, Seat, Show, Booking, User, Payment

3. **Apply Design Patterns:**
   - Singleton for system instance
   - Strategy for payments
   - Observer for notifications
   - Factory for object creation

4. **Discuss Concurrency:** Double-booking prevention is crucial in ticket booking systems

5. **Consider Edge Cases:**
   - Payment failure after seat reservation
   - Seat selection timeout
   - Concurrent booking of same seats
   - Cancellation and refund flow

6. **Trade-offs:**
   - Pessimistic vs. Optimistic locking for seats
   - Caching vs. Real-time seat status
   - Sync vs. Async notifications

---

## References
- Design Patterns: Elements of Reusable Object-Oriented Software (Gang of Four)
- Clean Architecture by Robert C. Martin
- Building Microservices by Sam Newman
