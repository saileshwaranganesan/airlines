package com.example.demo.cli;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Flight;
import com.example.demo.entity.Passenger;
import com.example.demo.entity.Payment;
import com.example.demo.entity.Seat;
import com.example.demo.entity.User;
import com.example.demo.enums.BookingStatus;
import com.example.demo.enums.FlightStatus;
import com.example.demo.enums.PaymentStatus;
import com.example.demo.enums.SeatClass;
import com.example.demo.enums.SeatStatus;
import com.example.demo.enums.UserRole;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.FlightRepository;
import com.example.demo.repository.PassengerRepository;
import com.example.demo.repository.PaymentRepository;
import com.example.demo.repository.SeatRepository;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.FlightService;

@Component
public class MainCLI {
    private static final DateTimeFormatter DT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Autowired private FlightService flightService;
    @Autowired private FlightRepository flightRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private PassengerRepository passengerRepository;
    @Autowired private SeatRepository seatRepository;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private PaymentRepository paymentRepository;

    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        System.out.println("Airline Admin CLI");
        while (true) {
            System.out.println("\n1.Users 2.Passengers 3.Flights 4.Seats 5.Bookings 6.Payments 0.Exit");
            switch (readInt("Choose: ")) {
                case 1 -> users();
                case 2 -> passengers();
                case 3 -> flights();
                case 4 -> seats();
                case 5 -> bookings();
                case 6 -> payments();
                case 0 -> { return; }
                default -> { }
            }
        }
    }

    private void users() {
        System.out.println("\nUsers: 1.List 2.Create 3.Update 4.Delete 0.Back");
        switch (readInt("Choose: ")) {
            case 1 -> userRepository.findAll().forEach(u -> println(u.getId(), u.getEmail(), u.getName(), u.getRole()));
            case 2 -> {
                User u = new User();
                u.setEmail(read("Email: ")); u.setName(read("Name: ")); u.setPassword(read("Password: "));
                u.setRole(enumVal(UserRole.class, read("Role(PASSENGER/ADMIN/STAFF): "), UserRole.PASSENGER));
                userRepository.save(u);
            }
            case 3 -> {
                User u = userRepository.findById(readLong("User id: ")).orElse(null);
                if (u == null) return;
                u.setEmail(read("Email: ")); u.setName(read("Name: ")); u.setPassword(read("Password: "));
                u.setRole(enumVal(UserRole.class, read("Role: "), u.getRole()));
                userRepository.save(u);
            }
            case 4 -> {
                Long id = readLong("User id: ");
                if (passengerRepository.findById(id).isPresent()) return;
                userRepository.deleteById(id);
            }
            default -> { }
        }
    }

    private void passengers() {
        System.out.println("\nPassengers: 1.List 2.Create 3.Update 4.Delete 0.Back");
        switch (readInt("Choose: ")) {
            case 1 -> passengerRepository.findAll().forEach(p -> println(p.getId(), p.getName(), p.getEmail(), p.getPassportNumber()));
            case 2 -> {
                Passenger p = new Passenger();
                p.setEmail(read("Email: ")); p.setName(read("Name: ")); p.setPassword(read("Password: "));
                p.setRole(UserRole.PASSENGER); p.setPhone(read("Phone: ")); p.setPassportNumber(read("Passport: "));
                p.setDateOfBirth(LocalDate.parse(read("DOB(yyyy-MM-dd): "))); passengerRepository.save(p);
            }
            case 3 -> {
                Passenger p = passengerRepository.findById(readLong("Passenger id: ")).orElse(null);
                if (p == null) return;
                p.setName(read("Name: ")); p.setEmail(read("Email: ")); p.setPassword(read("Password: "));
                p.setPhone(read("Phone: ")); p.setPassportNumber(read("Passport: "));
                p.setDateOfBirth(LocalDate.parse(read("DOB(yyyy-MM-dd): "))); passengerRepository.save(p);
            }
            case 4 -> passengerRepository.deleteById(readLong("Passenger id: "));
            default -> { }
        }
    }

    private void flights() {
        System.out.println("\nFlights: 1.List 2.Create 3.Update 4.Delete 0.Back");
        switch (readInt("Choose: ")) {
            case 1 -> flightRepository.findAll().forEach(f -> println(f.getId(), f.getFlightNumber(), f.getSourceCity() + "->" + f.getDestinationCity(), f.getStatus()));
            case 2 -> flightService.createFlight(read("Flight no: "), read("Airline: "), read("Source: "), read("Destination: "),
                    LocalDateTime.parse(read("Departure(yyyy-MM-dd HH:mm): "), DT), LocalDateTime.parse(read("Arrival(yyyy-MM-dd HH:mm): "), DT),
                    readInt("Total seats: "), readDouble("Price: "));
            case 3 -> {
                Flight f = flightRepository.findById(readLong("Flight id: ")).orElse(null);
                if (f == null) return;
                f.setAirline(read("Airline: ")); f.setSourceCity(read("Source: ")); f.setDestinationCity(read("Destination: "));
                f.setDepartureTime(LocalDateTime.parse(read("Departure(yyyy-MM-dd HH:mm): "), DT));
                f.setArrivalTime(LocalDateTime.parse(read("Arrival(yyyy-MM-dd HH:mm): "), DT));
                f.setStatus(enumVal(FlightStatus.class, read("Status: "), f.getStatus()));
                f.setPricePerSeat(readDouble("Price: ")); f.setBasePricePerSeat(f.getPricePerSeat());
                flightRepository.save(f);
            }
            case 4 -> flightRepository.deleteById(readLong("Flight id: "));
            default -> { }
        }
    }

    private void seats() {
        System.out.println("\nSeats: 1.List 2.Create 3.Update 4.Delete 0.Back");
        switch (readInt("Choose: ")) {
            case 1 -> seatRepository.findAll().forEach(s -> println(s.getId(), "flight=" + s.getFlight().getId(), s.getSeatNumber(), s.getSeatClass(), s.getStatus()));
            case 2 -> {
                Flight f = flightRepository.findById(readLong("Flight id: ")).orElse(null);
                if (f == null) return;
                Seat s = new Seat(); s.setFlight(f); s.setSeatNumber(read("Seat no: "));
                s.setSeatClass(enumVal(SeatClass.class, read("Class(ECONOMY/BUSINESS/FIRST_CLASS): "), SeatClass.ECONOMY));
                s.setStatus(enumVal(SeatStatus.class, read("Status: "), SeatStatus.AVAILABLE));
                seatRepository.save(s); f.setTotalSeats(f.getTotalSeats() + 1);
                if (s.getStatus() == SeatStatus.AVAILABLE) f.setAvailableSeats(f.getAvailableSeats() + 1);
                flightRepository.save(f);
            }
            case 3 -> {
                Seat s = seatRepository.findById(readLong("Seat id: ")).orElse(null);
                if (s == null) return;
                SeatStatus old = s.getStatus();
                s.setSeatNumber(read("Seat no: ")); s.setSeatClass(enumVal(SeatClass.class, read("Class: "), s.getSeatClass()));
                s.setStatus(enumVal(SeatStatus.class, read("Status: "), s.getStatus())); seatRepository.save(s);
                Flight f = s.getFlight();
                if (old != s.getStatus()) {
                    if (old == SeatStatus.AVAILABLE) f.setAvailableSeats(f.getAvailableSeats() - 1);
                    if (s.getStatus() == SeatStatus.AVAILABLE) f.setAvailableSeats(f.getAvailableSeats() + 1);
                    flightRepository.save(f);
                }
            }
            case 4 -> {
                Seat s = seatRepository.findById(readLong("Seat id: ")).orElse(null);
                if (s == null) return;
                boolean used = bookingRepository.findAll().stream().anyMatch(b -> b.getSeat().getId().equals(s.getId()));
                if (used) return;
                Flight f = s.getFlight();
                if (s.getStatus() == SeatStatus.AVAILABLE) f.setAvailableSeats(f.getAvailableSeats() - 1);
                f.setTotalSeats(f.getTotalSeats() - 1); seatRepository.delete(s); flightRepository.save(f);
            }
            default -> { }
        }
    }

    private void bookings() {
        System.out.println("\nBookings: 1.List 2.Create 3.Update 4.Delete 0.Back");
        switch (readInt("Choose: ")) {
            case 1 -> bookingRepository.findAll().forEach(b -> println(b.getId(), b.getBookingReference(), "p=" + b.getPassenger().getId(), "f=" + b.getFlight().getId(), "s=" + b.getSeat().getId(), b.getStatus()));
            case 2 -> {
                Passenger p = passengerRepository.findById(readLong("Passenger id: ")).orElse(null);
                Flight f = flightRepository.findById(readLong("Flight id: ")).orElse(null);
                Seat s = seatRepository.findById(readLong("Seat id: ")).orElse(null);
                if (p == null || f == null || s == null || !s.getFlight().getId().equals(f.getId())) return;
                Booking b = new Booking();
                b.setBookingReference("BK" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
                b.setPassenger(p); b.setFlight(f); b.setSeat(s); b.setFare(f.getPricePerSeat());
                b.setStatus(enumVal(BookingStatus.class, read("Status(PENDING/CONFIRMED/CANCELLED): "), BookingStatus.PENDING));
                bookingRepository.save(b); applyBookingEffect(b.getStatus(), s);
            }
            case 3 -> {
                Booking b = bookingRepository.findById(readLong("Booking id: ")).orElse(null);
                if (b == null) return;
                BookingStatus old = b.getStatus();
                b.setStatus(enumVal(BookingStatus.class, read("Status: "), b.getStatus())); b.setFare(readDouble("Fare: "));
                bookingRepository.save(b); if (old != b.getStatus()) applyBookingEffect(b.getStatus(), b.getSeat());
            }
            case 4 -> {
                Booking b = bookingRepository.findById(readLong("Booking id: ")).orElse(null);
                if (b == null) return;
                if (b.getStatus() == BookingStatus.CONFIRMED) { b.getSeat().setStatus(SeatStatus.AVAILABLE); seatRepository.save(b.getSeat()); }
                bookingRepository.delete(b); recalcAvailable(b.getFlight().getId());
            }
            default -> { }
        }
    }

    private void payments() {
        System.out.println("\nPayments: 1.List 2.Create 3.Update 4.Delete 0.Back");
        switch (readInt("Choose: ")) {
            case 1 -> paymentRepository.findAll().forEach(p -> println(p.getId(), "booking=" + p.getBooking().getId(), "passenger=" + p.getPassenger().getId(), p.getAmount(), p.getStatus()));
            case 2 -> {
                Booking b = bookingRepository.findById(readLong("Booking id: ")).orElse(null);
                Passenger p = passengerRepository.findById(readLong("Passenger id: ")).orElse(null);
                if (b == null || p == null) return;
                Payment pay = new Payment();
                pay.setBooking(b); pay.setPassenger(p); pay.setAmount(readDouble("Amount: "));
                pay.setPaymentMethod(read("Method: "));
                pay.setStatus(enumVal(PaymentStatus.class, read("Status(PENDING/COMPLETED/FAILED): "), PaymentStatus.PENDING));
                pay.setTransactionId("TXN" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());
                pay.setPaymentDate(LocalDateTime.now()); paymentRepository.save(pay);
            }
            case 3 -> {
                Payment p = paymentRepository.findById(readLong("Payment id: ")).orElse(null);
                if (p == null) return;
                p.setAmount(readDouble("Amount: ")); p.setPaymentMethod(read("Method: "));
                p.setStatus(enumVal(PaymentStatus.class, read("Status: "), p.getStatus())); paymentRepository.save(p);
            }
            case 4 -> paymentRepository.deleteById(readLong("Payment id: "));
            default -> { }
        }
    }

    private void applyBookingEffect(BookingStatus status, Seat seat) {
        if (status == BookingStatus.CONFIRMED) seat.setStatus(SeatStatus.BOOKED);
        if (status == BookingStatus.PENDING) seat.setStatus(SeatStatus.LOCKED);
        if (status == BookingStatus.CANCELLED) seat.setStatus(SeatStatus.AVAILABLE);
        seatRepository.save(seat); recalcAvailable(seat.getFlight().getId());
    }

    private void recalcAvailable(Long flightId) {
        Flight f = flightRepository.findById(flightId).orElse(null);
        if (f == null) return;
        f.setAvailableSeats((int) seatRepository.countAvailableSeatsByFlight(flightId).longValue());
        flightRepository.save(f);
    }

    private <T extends Enum<T>> T enumVal(Class<T> type, String v, T def) {
        try { return Enum.valueOf(type, v.trim().toUpperCase()); }
        catch (IllegalArgumentException | NullPointerException e) { return def; }
    }

    private String read(String p) { System.out.print(p); return scanner.nextLine().trim(); }
    private int readInt(String p) { System.out.print(p); return readInt(); }
    private long readLong(String p) { System.out.print(p); return readLong(); }
    private double readDouble(String p) { System.out.print(p); return readDouble(); }

    private int readInt() {
        try { return Integer.parseInt(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private long readLong() {
        try { return Long.parseLong(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private double readDouble() {
        try { return Double.parseDouble(scanner.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private void println(Object... vals) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vals.length; i++) {
            if (i > 0) sb.append(" | ");
            sb.append(vals[i]);
        }
        System.out.println(sb);
    }
}
