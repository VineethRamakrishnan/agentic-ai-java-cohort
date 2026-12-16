package com.telusko.airline.service;

import com.telusko.airline.enums.BookingStatus;
import com.telusko.airline.enums.CabinClass;
import com.telusko.airline.enums.FlightStatus;
import com.telusko.airline.enums.Role;
import com.telusko.airline.model.Airport;
import com.telusko.airline.model.Booking;
import com.telusko.airline.model.AppUser;
import com.telusko.airline.model.Flight;
import com.telusko.airline.model.KnowledgeArticle;
import com.telusko.airline.repository.AirportRepository;
import com.telusko.airline.repository.AppUserRepository;
import com.telusko.airline.repository.BookingRepository;
import com.telusko.airline.repository.FlightRepository;
import com.telusko.airline.repository.KnowledgeArticleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

/**
 * Puts enough data in the database for every feature to be demonstrable on a clean checkout.
 * <p>
 * The dates are the part worth explaining. Flights are generated relative to today rather
 * than written as fixed dates, because a seeder with hard coded dates works on the afternoon
 * it was written and produces an empty search forever afterwards. Everything here is
 * "tomorrow", "in three days", "in two weeks", so the app is always demonstrable.
 * <p>
 * Runs once. Every block checks whether its table is already populated, so restarting the
 * app does not add a second copy of the fleet.
 */
@Component
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final AirportRepository airports;
    private final FlightRepository flights;
    private final AppUserRepository users;
    private final BookingRepository bookings;
    private final KnowledgeArticleRepository articles;
    private final KnowledgeIndexService knowledgeIndexService;
    private final BookingService bookingService;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(AirportRepository airports, FlightRepository flights, AppUserRepository users,
                      BookingRepository bookings, KnowledgeArticleRepository articles,
                      KnowledgeIndexService knowledgeIndexService, BookingService bookingService,
                      PasswordEncoder passwordEncoder) {
        this.airports = airports;
        this.flights = flights;
        this.users = users;
        this.bookings = bookings;
        this.articles = articles;
        this.knowledgeIndexService = knowledgeIndexService;
        this.bookingService = bookingService;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Deliberately not {@code @Transactional}.
     * <p>
     * It was, and that was a bug. Each repository call opens its own transaction, which is
     * what a seeder wants: five independent steps, and a failure in one does not undo the
     * four before it. Wrapping the whole thing in one transaction also breaks in a way that
     * is genuinely hard to read, because {@link BookingService#book} is itself transactional
     * and joins the outer one. When it throws, it marks that shared transaction rollback
     * only. Catching the exception here does not undo the mark, so the seeder appears to
     * finish and then the commit fails with UnexpectedRollbackException, pointing at a line
     * that had nothing to do with it.
     */
    @Override
    public void run(ApplicationArguments args) {
        seedAirports();
        seedUsers();
        seedFlights();
        seedBookings();
        refreshDisruption();
        seedKnowledge();
    }

    /**
     * Makes sure there is always a cancelled and a delayed flight still in the future.
     * <p>
     * Seed data goes stale, and this is the way it goes stale that actually hurts. The
     * disruption desk is the centrepiece of this application, and it is demonstrated against
     * a flight the seeder cancelled. Run the app four days later and that flight has departed:
     * the supervisor now reports a flight that is gone, the rebooking agent has nothing
     * sensible to offer, and the best feature in the project looks broken for a reason
     * nobody would guess from the screen.
     * <p>
     * So rather than cancelling a flight once and hoping, this runs on every start and
     * re-points the disruption at a future flight whenever the old one has gone. It does
     * nothing at all on the common path, which is a database seeded today.
     */
    private void refreshDisruption() {
        LocalDateTime now = LocalDateTime.now();

        Flight cancelled = earliestFuture(FlightStatus.CANCELLED, now);
        Flight delayed = earliestFuture(FlightStatus.DELAYED, now);

        if (cancelled == null || delayed == null) {
            // Five days out, not three, and never the morning departure.
            //
            // Both parts are there because of a demo that broke. The first version cancelled
            // the earliest flight three days ahead, which is exactly the 07:15 the headline
            // search asks for: "cheapest morning flight to Goa in three days" then returned
            // nothing, because the only morning flight that day had just been cancelled by
            // the thing meant to make the app more demonstrable.
            //
            // Five days still leaves a passenger comfortably inside the refund window, and
            // skipping the morning slot keeps the search demo and the disruption demo out of
            // each other's way.
            List<Flight> candidates = bookableAfter(now.plusDays(5).toLocalDate().atStartOfDay());

            if (candidates.isEmpty()) {
                log.warn("No future flights left to disrupt. The schedule has run out: drop the "
                        + "database volume and restart to reseed.");
                return;
            }

            if (cancelled == null) {
                cancelled = candidates.get(0);
                cancelled.setStatus(FlightStatus.CANCELLED);
                flights.save(cancelled);
                log.info("Refreshed the disruption: {} is now cancelled", cancelled.getFlightNumber());
            }

            if (delayed == null && candidates.size() > 1) {
                delayed = candidates.get(1);
                delayed.setStatus(FlightStatus.DELAYED);
                delayed.setDelayMinutes(260);
                flights.save(delayed);
            }
        }

        // Outside the block above on purpose, and this is the fix for a real failure.
        //
        // The first version only booked the passenger on the run that did the cancelling. A
        // run that cancelled the flight and then died before booking anyone left a permanent
        // dead end: every later start saw a cancelled flight in the future, decided there was
        // nothing to do, and the disruption desk had no passenger to work with. Doing it every
        // time is idempotent and cannot get stuck half done.
        if (cancelled != null) {
            bookDemoPassengerOnto(cancelled);
        }
    }

    private Flight earliestFuture(FlightStatus status, LocalDateTime now) {
        return flights.findByStatus(status).stream()
                .filter(f -> f.getDepartureTime().isAfter(now))
                .min(java.util.Comparator.comparing(Flight::getDepartureTime))
                .orElse(null);
    }

    private List<Flight> bookableAfter(LocalDateTime from) {
        return flights.findAll().stream()
                .filter(f -> f.getStatus() == FlightStatus.SCHEDULED)
                .filter(f -> f.getDepartureTime().isAfter(from))
                .filter(f -> f.getOrigin().getCode().equals("BOM"))
                .filter(f -> f.getDestination().getCode().equals("GOI"))
                // Leave the morning departures alone. They are what the headline search demo
                // asks for, and a cancelled one makes that search come back empty.
                .filter(f -> f.getDepartureTime().getHour() >= 12)
                .sorted(java.util.Comparator.comparing(Flight::getDepartureTime))
                .toList();
    }

    /**
     * Puts the demo passenger on the cancelled flight, unless somebody is on it already.
     * <p>
     * Cancelling a flight nobody is booked on gives the disruption desk nothing to work with,
     * which is the same dead end from the other direction.
     * <p>
     * The check counts bookings on that one flight rather than walking a passenger's bookings
     * and reading each flight's status. That version was the obvious one to write and it threw
     * LazyInitializationException on startup: the seeder is not transactional, so a Flight
     * reached through Booking is a proxy with no session behind it. Asking the repository a
     * direct question never loads a proxy at all.
     */
    private void bookDemoPassengerOnto(Flight cancelled) {
        AppUser ramesh = users.findByEmail("ramesh@example.com").orElse(null);
        if (ramesh == null) {
            return;
        }

        boolean somebodyIsOnIt =
                !bookings.findByFlightIdAndStatus(cancelled.getId(), BookingStatus.CONFIRMED).isEmpty();

        if (somebodyIsOnIt) {
            return;
        }

        bookings.save(new Booking(seedPnr(), ramesh, cancelled, "12A", cancelled.getFare()));
        log.info("Booked the demo passenger onto the cancelled {}", cancelled.getFlightNumber());
    }

    private void seedAirports() {
        if (airports.count() > 0) {
            return;
        }

        airports.saveAll(List.of(
                new Airport("BOM", "Mumbai", "Chhatrapati Shivaji Maharaj International", "India"),
                new Airport("DEL", "Delhi", "Indira Gandhi International", "India"),
                new Airport("GOI", "Goa", "Manohar International", "India"),
                new Airport("BLR", "Bengaluru", "Kempegowda International", "India"),
                new Airport("MAA", "Chennai", "Chennai International", "India"),
                new Airport("CCU", "Kolkata", "Netaji Subhas Chandra Bose International", "India"),
                new Airport("SXR", "Srinagar", "Sheikh ul-Alam International", "India"),
                new Airport("HYD", "Hyderabad", "Rajiv Gandhi International", "India")));

        log.info("Seeded {} airports", airports.count());
    }

    private void seedUsers() {
        if (users.count() > 0) {
            return;
        }

        // The password is the same for all three and printed nowhere. It is in the README,
        // which is the right place for a demo credential.
        String password = passwordEncoder.encode("telusko123");

        AppUser ramesh = new AppUser("ramesh@example.com", password, "Ramesh Kumar", Role.USER);
        ramesh.setTier("GOLD");

        AppUser priya = new AppUser("priya@example.com", password, "Priya Sharma", Role.USER);
        priya.setTier("SILVER");

        AppUser admin = new AppUser("admin@telusko.com", password, "Ops Desk", Role.ADMIN);

        users.saveAll(List.of(ramesh, priya, admin));
        log.info("Seeded {} users", users.count());
    }

    /**
     * Thirty one way routes, six departures a day, for the next 60 days.
     * <p>
     * One flight is cancelled and one is delayed on purpose, so the disruption supervisor has
     * something real to work with the moment the app starts. Without them the flagship
     * feature would have nothing to demonstrate until somebody remembered to cancel a flight.
     */
    private void seedFlights() {

        Map<String, Airport> byCode = airports.findAll().stream()
                .collect(java.util.stream.Collectors.toMap(
                        Airport::getCode, a -> a
                ));

        LocalDate today = LocalDate.now();

        // Origin, destination and base fare.
        List<Object[]> routes = List.of(

                // Mumbai routes
                new Object[]{"BOM", "GOI", 3200},
                new Object[]{"GOI", "BOM", 3400},

                new Object[]{"BOM", "DEL", 5600},
                new Object[]{"DEL", "BOM", 5800},

                new Object[]{"BOM", "BLR", 4100},
                new Object[]{"BLR", "BOM", 4200},

                new Object[]{"BOM", "MAA", 4600},
                new Object[]{"MAA", "BOM", 4500},

                new Object[]{"BOM", "HYD", 3800},
                new Object[]{"HYD", "BOM", 3900},

                new Object[]{"BOM", "CCU", 6200},
                new Object[]{"CCU", "BOM", 6100},

                // Bengaluru routes
                new Object[]{"BLR", "GOI", 2900},
                new Object[]{"GOI", "BLR", 3100},

                new Object[]{"BLR", "DEL", 6500},
                new Object[]{"DEL", "BLR", 6400},

                new Object[]{"BLR", "HYD", 2800},
                new Object[]{"HYD", "BLR", 2900},

                new Object[]{"BLR", "MAA", 2500},
                new Object[]{"MAA", "BLR", 2600},

                new Object[]{"BLR", "CCU", 5700},
                new Object[]{"CCU", "BLR", 5800},

                new Object[]{"BLR", "SXR", 8500},
                new Object[]{"SXR", "BLR", 8700},

                // Other routes
                new Object[]{"DEL", "SXR", 6400},
                new Object[]{"SXR", "DEL", 6300},

                new Object[]{"DEL", "GOI", 5900},
                new Object[]{"GOI", "DEL", 6000},

                new Object[]{"HYD", "GOI", 3500},
                new Object[]{"GOI", "HYD", 3600}
        );

        // Six departures every day.
        List<LocalTime> departures = List.of(
                LocalTime.of(6, 0),
                LocalTime.of(7, 15),
                LocalTime.of(10, 30),
                LocalTime.of(14, 30),
                LocalTime.of(17, 30),
                LocalTime.of(20, 45)
        );

        // Load existing flights to avoid duplicate records.
        List<Flight> existingFlights = flights.findAll();

        java.util.Set<String> existingNumbers =
                new java.util.HashSet<>();

        java.util.Set<String> existingSchedules =
                new java.util.HashSet<>();

        for (Flight flight : existingFlights) {

            existingNumbers.add(flight.getFlightNumber());

            String key = flight.getOrigin().getCode()
                    + "|" + flight.getDestination().getCode()
                    + "|" + flight.getDepartureTime();

            existingSchedules.add(key);
        }

        // Start from a new range to avoid conflicts
        // with previously generated flight numbers.
        int flightNumber = 1000;

        List<Flight> newFlights = new java.util.ArrayList<>();

        // Generate flights for the next 60 days.
        for (int dayOffset = 1; dayOffset <= 60; dayOffset++) {

            LocalDate date = today.plusDays(dayOffset);

            for (Object[] route : routes) {

                Airport origin = byCode.get((String) route[0]);
                Airport destination = byCode.get((String) route[1]);

                int baseFare = (int) route[2];

                for (int slot = 0; slot < departures.size(); slot++) {

                    LocalDateTime departure =
                            date.atTime(departures.get(slot));

                    String scheduleKey = origin.getCode()
                            + "|" + destination.getCode()
                            + "|" + departure;

                    // Do not recreate an existing flight.
                    if (existingSchedules.contains(scheduleKey)) {
                        continue;
                    }

                    // Two business-class departures per day.
                    boolean businessClass = slot == 3 || slot == 4;

                    CabinClass cabin = businessClass
                            ? CabinClass.BUSINESS
                            : CabinClass.ECONOMY;

                    // Different fares for different departure times.
                    int fare = baseFare + (slot * 200);

                    if (businessClass) {
                        fare = fare * 3;
                    }

                    // Find a unique flight number.
                    while (existingNumbers.contains("TL" + flightNumber)) {
                        flightNumber++;
                    }

                    String number = "TL" + flightNumber++;

                    Flight flight = new Flight(
                            number,
                            origin,
                            destination,
                            departure,
                            departure.plusMinutes(
                                    durationFor(
                                            origin.getCode(),
                                            destination.getCode()
                                    )
                            ),
                            cabin,
                            BigDecimal.valueOf(fare),
                            businessClass ? 12 : 60
                    );

                    newFlights.add(flight);

                    existingNumbers.add(number);
                    existingSchedules.add(scheduleKey);
                }
            }
        }

        // Save newly generated flights.
        flights.saveAll(newFlights);

        // Preserve existing disruption scenarios.
        // Only create the initial disruption on an empty database.
        if (existingFlights.isEmpty()) {
            seedDisruption();
        }

        log.info("Added {} new flights", newFlights.size());
        log.info("Total flights: {}", flights.count());
    }
    private void seedDisruption() {
        LocalDateTime from = LocalDate.now().plusDays(4).atStartOfDay();
        LocalDateTime to = from.plusDays(1);

        List<Flight> candidates = flights.findAll().stream()
                .filter(f -> f.getDepartureTime().isAfter(from) && f.getDepartureTime().isBefore(to))
                .filter(f -> f.getOrigin().getCode().equals("BOM") && f.getDestination().getCode().equals("GOI"))
                .toList();

        if (candidates.isEmpty()) {
            return;
        }

        Flight cancelled = candidates.get(0);
        cancelled.setStatus(FlightStatus.CANCELLED);
        flights.save(cancelled);

        if (candidates.size() > 1) {
            Flight delayed = candidates.get(1);
            delayed.setStatus(FlightStatus.DELAYED);
            // Over four hours, which is the threshold where the policy grants a full refund
            // as well as rebooking. Chosen so the compensation agent has to read the policy
            // rather than falling into the "no compensation" branch.
            delayed.setDelayMinutes(260);
            flights.save(delayed);
        }

        log.info("Seeded disruption on {}", cancelled.getFlightNumber());
    }

    /**
     * Books each demo passenger onto a few flights, including the cancelled one.
     * <p>
     * Ramesh is deliberately on the cancelled flight. That is the booking to use when
     * demonstrating the disruption supervisor, and it means the demo works on a clean
     * database with no setup steps.
     */
    private void seedBookings() {
        if (bookings.count() > 0) {
            return;
        }

        AppUser ramesh = users.findByEmail("ramesh@example.com").orElseThrow();
        AppUser priya = users.findByEmail("priya@example.com").orElseThrow();

        flights.findByStatus(FlightStatus.CANCELLED).stream().findFirst()
                .ifPresent(cancelled -> bookOn(ramesh, cancelled));

        flights.findByStatus(FlightStatus.DELAYED).stream().findFirst()
                .ifPresent(delayed -> bookOn(priya, delayed));

        // One healthy booking each, so "my trips" is not a list of nothing but problems,
        // and so the supervisor can be shown finding no disruption at all.
        flights.findAll().stream()
                .filter(f -> f.getStatus() == FlightStatus.SCHEDULED)
                .filter(f -> f.getCabinClass() == CabinClass.ECONOMY)
                .limit(2)
                .forEach(flight -> bookOn(flight.getFare().intValue() % 2 == 0 ? ramesh : priya, flight));

        log.info("Seeded {} bookings", bookings.count());
    }

    /**
     * Books a passenger onto a flight, going around the booking rules when it has to.
     * <p>
     * A cancelled flight is refused by {@link BookingService#book}, and rightly so: nobody
     * should be able to buy a seat on a flight that is not operating. But the whole point of
     * the seed data is a passenger who was already booked when the airline cancelled, so for
     * those the row is written directly.
     * <p>
     * The status is checked rather than the exception being caught. Catching it would work
     * and would be the wrong shape, because {@code book} is transactional: by the time the
     * exception arrives the transaction is already marked rollback only, and the catch
     * cannot undo that.
     */
    private void bookOn(AppUser passenger, Flight flight) {
        if (flight.getStatus() == FlightStatus.CANCELLED || flight.getSeatsAvailable() <= 0) {
            bookings.save(new Booking(seedPnr(), passenger, flight, "12A", flight.getFare()));
            return;
        }

        bookingService.book(passenger, flight.getFlightNumber(), null);
    }

    /** Readable and obviously synthetic, so a seeded booking is recognisable in the data. */
    private String seedPnr() {
        return "SEED" + String.format("%02d", bookings.count() + 1);
    }

    /**
     * Loads the markdown files from resources and indexes them.
     * <p>
     * The policy text lives in files rather than in a Java string so that it can be edited
     * without recompiling, and so the diff on a policy change reads like a policy change.
     */
    private void seedKnowledge() {
        if (articles.count() > 0) {
            log.info("Knowledge base already present, reindexing {} articles", articles.count());
            knowledgeIndexService.reindexAll();
            return;
        }

        try {
            Resource[] files = new PathMatchingResourcePatternResolver()
                    .getResources("classpath:knowledge/*.md");

            for (Resource file : files) {
                String slug = file.getFilename().replace(".md", "");
                String body = new String(file.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

                articles.save(new KnowledgeArticle(slug, titleOf(body, slug), topicOf(slug), body));
            }

            log.info("Seeded {} knowledge articles", articles.count());
            knowledgeIndexService.reindexAll();

        } catch (IOException ex) {
            // The app is still usable: tools, bookings and the agents all work, and only the
            // policy answers are missing. Failing startup over it would be worse.
            log.warn("Could not load the knowledge base: {}", ex.getMessage());
        }
    }

    /** The first markdown heading, which is a better title than the filename. */
    private static String titleOf(String body, String fallback) {
        for (String line : body.split("\n")) {
            if (line.startsWith("# ")) {
                return line.substring(2).trim();
            }
        }
        return fallback;
    }

    private static String topicOf(String slug) {
        return slug.startsWith("destination-") ? "DESTINATION" : slug.toUpperCase().replace('-', '_');
    }

    /**
     * Rough block times in minutes. Only has to be plausible, not accurate: it decides
     * arrival times in the UI and whether a "fastest flight" question has an answer.
     */
    private static long durationFor(
            String origin, String destination) {

        String route = origin + destination;

        return switch (route) {

            case "BOMGOI", "GOIBOM" -> 65;

            case "BOMDEL", "DELBOM" -> 135;

            case "BOMBLR", "BLRBOM" -> 95;

            case "BOMMAA", "MAABOM" -> 110;

            case "BOMHYD", "HYDBOM" -> 90;

            case "BOMCCU", "CCUBOM" -> 165;

            case "BLRGOI", "GOIBLR" -> 75;

            case "BLRDEL", "DELBLR" -> 165;

            case "BLRHYD", "HYDBLR" -> 70;

            case "BLRMAA", "MAABLR" -> 60;

            case "BLRCCU", "CCUBLR" -> 150;

            case "BLRSXR", "SXRBLR" -> 210;

            case "DELSXR", "SXRDEL" -> 80;

            case "DELGOI", "GOIDEL" -> 155;

            case "HYDGOI", "GOIHYD" -> 80;

            default -> 120;
        };
    }
}
