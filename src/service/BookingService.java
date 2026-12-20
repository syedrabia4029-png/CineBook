/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package service;

import exception.InvalidInputException;
import exception.SeatUnavailableException;
import model.*;

import java.util.*;

// Implemented by: [Bisma Afzaal] (Roll No: [26SP-052-CS])
public class BookingService {
    public static final String[] TIME_SLOTS =
            {"12:00 PM", "04:00 PM", "08:00 PM"};

    private final List<User> users = new ArrayList<>();
    private final List<Movie> movies = new ArrayList<>();
    private final List<Booking> bookings = new ArrayList<>();
    private final Map<String, Showtime> showtimes = new HashMap<>();
    private final Hall hall = new Hall("Hall 1", 6, 8, 2);

    public BookingService() {
        loadUsers();
        loadMovies();
        loadBookings();
        rebuildShowtimes();
    }

    // ---------------- loading from files ----------------

    private void loadUsers() {
        for (String line : FileService.readLines(FileService.USERS_FILE)) {
            String[] p = line.split("\\|", -1);
            if (p.length < 4) continue;
            if (p[0].equalsIgnoreCase("Admin")) {
                users.add(new Admin(p[1], p[2], p[3]));
            } else {
                users.add(new Customer(p[1], p[2], p[3]));
            }
        }
        if (users.isEmpty()) {            // first run: create default accounts
            users.add(new Admin("admin", "admin123", "Cinema Manager"));
            users.add(new Customer("demo", "1234", "Demo Customer"));
            saveUsers();
        }
    }

    private void loadMovies() {
        for (String line : FileService.readLines(FileService.MOVIES_FILE)) {
            String[] p = line.split("\\|", -1);
            if (p.length < 5) continue;
            try {
                movies.add(new Movie(Integer.parseInt(p[0]), p[1], p[2],
                        Integer.parseInt(p[3]), Double.parseDouble(p[4])));
            } catch (NumberFormatException | InvalidInputException e) {
                System.out.println("Skipping bad movie line: " + line);
            }
        }
        if (movies.isEmpty()) {           // first run: sample movies
            movies.add(new Movie(1, "Inception", "Sci-Fi", 148, 1200));
            movies.add(new Movie(2, "The Dark Knight", "Action", 152, 1000));
            movies.add(new Movie(3, "Interstellar", "Sci-Fi", 169, 1100));
            movies.add(new Movie(4, "Coco", "Animation", 105, 800));
            movies.add(new Movie(5, "Avatar", "Sci-Fi", 162, 1300));
            movies.add(new Movie(6, "Joker", "Drama", 122, 900));
            movies.add(new Movie(7, "Spider-Man: No Way Home", "Action", 148, 1200));
            movies.add(new Movie(8, "Toy Story 3", "Animation", 103, 800));
            movies.add(new Movie(9, "The Avengers", "Action", 143, 1100));
            movies.add(new Movie(10, "Frozen", "Animation", 102, 800));
            movies.add(new Movie(11, "Titanic", "Romance", 195, 1000));
            movies.add(new Movie(12, "Oppenheimer", "Drama", 180, 1400));
            saveMovies();
        }
    }

    private void loadBookings() {
        for (String line : FileService.readLines(FileService.BOOKINGS_FILE)) {
            try {
                Booking b = Booking.fromFileString(line);
                if (b != null) bookings.add(b);
            } catch (NumberFormatException e) {
                System.out.println("Skipping bad booking line: " + line);
            }
        }
    }

    // ---------------- saving to files ----------------

    private void saveUsers() {
        List<String> lines = new ArrayList<>();
        for (User u : users) lines.add(u.toFileString());
        FileService.writeLines(FileService.USERS_FILE, lines);
    }

    private void saveMovies() {
        List<String> lines = new ArrayList<>();
        for (Movie m : movies) lines.add(m.toFileString());
        FileService.writeLines(FileService.MOVIES_FILE, lines);
    }

    // ---------------- showtimes and seats ----------------

    private String key(int movieId, String time) {
        return movieId + "@" + time;
    }

    // Creates fresh showtimes, then marks seats from saved bookings.
    private void rebuildShowtimes() {
        showtimes.clear();
        for (Movie m : movies) createShowtimesFor(m);
        for (Booking b : bookings) {
            Showtime st = showtimes.get(key(b.getMovieId(), b.getShowTime()));
            if (st == null) continue;
            for (String label : b.getSeats().split(",")) {
                Seat seat = st.findSeat(label);
                if (seat == null) continue;
                try {
                    seat.book();
                } catch (SeatUnavailableException e) {
                    // duplicate record in the file: seat already booked
                }
            }
        }
    }

    private void createShowtimesFor(Movie movie) {
        for (String slot : TIME_SLOTS) {
            showtimes.put(key(movie.getId(), slot),
                    new Showtime(movie.getId(), slot, hall));
        }
    }

    public Showtime getShowtime(int movieId, String time) {
        return showtimes.get(key(movieId, time));
    }

    // ---------------- users ----------------

    public User login(String username, String password, String role) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)
                    && u.checkPassword(password)
                    && u.getRole().equalsIgnoreCase(role)) {
                return u;
            }
        }
        return null;
    }

    public boolean registerCustomer(String fullName, String username,
                                    String password) {
        fullName = clean(fullName);
        username = clean(username);
        password = clean(password);
        if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
            return false;
        }
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) return false;
        }
        users.add(new Customer(username, password, fullName));
        saveUsers();
        return true;
    }

    // ---------------- movies (admin) ----------------

    public List<Movie> getMovies() {
        return new ArrayList<>(movies);
    }

    public Movie findMovie(int id) {
        for (Movie m : movies) {
            if (m.getId() == id) return m;
        }
        return null;
    }

    // Throws InvalidInputException if a value is not acceptable.
    public Movie addMovie(String title, String genre, int minutes,
                          double price) {
        Movie m = new Movie(nextMovieId(), clean(title), clean(genre),
                minutes, price);
        movies.add(m);
        createShowtimesFor(m);
        saveMovies();
        return m;
    }

    public boolean updateMovie(int id, String title, String genre,
                               int minutes, double price) {
        Movie m = findMovie(id);
        if (m == null) return false;
        String newTitle = clean(title);
        String newGenre = clean(genre);
        // build a temporary Movie first: if any value is bad, it throws
        // InvalidInputException before the real movie is touched
        new Movie(id, newTitle, newGenre, minutes, price);
        m.setTitle(newTitle);
        m.setGenre(newGenre);
        m.setDurationMinutes(minutes);
        m.setTicketPrice(price);
        saveMovies();
        return true;
    }

    public boolean deleteMovie(int id) {
        Movie m = findMovie(id);
        if (m == null) return false;
        movies.remove(m);
        for (String slot : TIME_SLOTS) showtimes.remove(key(id, slot));
        saveMovies();
        return true;
    }

    private int nextMovieId() {
        int max = 0;
        for (Movie m : movies) max = Math.max(max, m.getId());
        return max + 1;
    }

    // ---------------- booking ----------------

    // Removes duplicates such as "A1 A1" but keeps the order.
    private List<String> unique(List<String> labels) {
        return new ArrayList<>(new LinkedHashSet<>(labels));
    }

    public double calculateTotal(Movie movie, Showtime showtime,
                                 List<String> labels) {
        double total = 0;
        for (String label : unique(labels)) {
            Seat seat = showtime.findSeat(label);
            if (seat != null) {
                // polymorphism: Regular and VIP seats price themselves
                total += seat.calculatePrice(movie.getTicketPrice());
            }
        }
        return total;
    }
    // Overloaded method: same name, but takes ONE seat label instead of a list.
    public double calculateTotal(Movie movie, Showtime showtime, String label) {
    return calculateTotal(movie, showtime, java.util.Collections.singletonList(label));
    }
    
        // Overloaded: booking without a coupon
    public Booking bookSeats(Customer customer, Movie movie, Showtime showtime,
                             List<String> labels) throws SeatUnavailableException {
        return bookSeats(customer, movie, showtime, labels, null);
    }

        // 5-parameter version now just forwards to the new 6-parameter one
    public Booking bookSeats(Customer customer, Movie movie, Showtime showtime,
                             List<String> labels, Discountable coupon)
            throws SeatUnavailableException {
        return bookSeats(customer, movie, showtime, labels, coupon, 0);
    }

    // 'extras' = snacks and combos cost, added to the final total
    public Booking bookSeats(Customer customer, Movie movie, Showtime showtime,
                             List<String> labels, Discountable coupon, double extras)
            throws SeatUnavailableException {
        List<String> chosen = unique(labels);
        if (chosen.isEmpty()) {
            throw new InvalidInputException("No seats selected.");
        }
        for (String label : chosen) {
            Seat seat = showtime.findSeat(label);
            if (seat == null || seat.isBooked()) {
                throw new SeatUnavailableException(label);
            }
        }
        double total = calculateTotal(movie, showtime, chosen);
        if (coupon != null) total = coupon.applyDiscount(total);
        total += extras;
        for (String label : chosen) {
            showtime.findSeat(label).book();
        }
        Booking booking = new Booking(nextBookingId(), customer.getUsername(),
                movie.getId(), movie.getTitle(), showtime.getTime(),
                String.join(",", chosen), total, Booking.now());
        bookings.add(booking);
        FileService.appendLine(FileService.BOOKINGS_FILE, booking.toFileString());
        return booking;
    }

    public Discountable findCoupon(String code) {
        if ("STUDENT10".equalsIgnoreCase(code)) return new PercentCoupon("STUDENT10", 10);
        if ("WELCOME200".equalsIgnoreCase(code)) return new FlatCoupon("WELCOME200", 200);
        return null;
    }

    public void cancelBooking(String bookingId, String username) {
        Booking found = null;
        for (Booking b : bookings) {
            if (b.getBookingId().equals(bookingId) && b.getUsername().equalsIgnoreCase(username)) found = b;
        }
        if (found == null) throw new InvalidInputException("Booking not found.");
        bookings.remove(found);
        List<String> lines = new ArrayList<>();
        for (Booking b : bookings) lines.add(b.toFileString());
        FileService.writeLines(FileService.BOOKINGS_FILE, lines);
        rebuildShowtimes();   // frees the cancelled seats
    }

    private String nextBookingId() {
        int max = 0;
        for (Booking b : bookings) {
            try {
                max = Math.max(max,
                        Integer.parseInt(b.getBookingId().substring(2)));
            } catch (NumberFormatException e) {
                // ignore ids in a different format
            }
        }
        return "CB" + String.format("%04d", max + 1);
    }

    // ---------------- reports ----------------

    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookings);
    }

    public List<Booking> getBookingsFor(String username) {
        List<Booking> result = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getUsername().equalsIgnoreCase(username)) result.add(b);
        }
        return result;
    }

    public double getTotalRevenue() {
        double total = 0;
        for (Booking b : bookings) total += b.getTotalPrice();
        return total;
    }

    public int getTotalTickets() {
        int count = 0;
        for (Booking b : bookings) count += b.getSeatCount();
        return count;
    }

    // movie title -> {tickets sold, revenue}
    public Map<String, double[]> getSalesByMovie() {
        Map<String, double[]> sales = new LinkedHashMap<>();
        for (Booking b : bookings) {
            double[] row = sales.computeIfAbsent(b.getMovieTitle(),
                    k -> new double[2]);
            row[0] += b.getSeatCount();
            row[1] += b.getTotalPrice();
        }
        return sales;
    }

    // '|' is our file separator, so it must not appear inside text
    private String clean(String text) {
        return text == null ? "" : text.replace("|", "/").trim();
    }
}
