package com.example.demo.service;

import com.example.demo.entity.Booking;
import com.example.demo.entity.Flight;
import com.example.demo.entity.Seat;
import com.example.demo.repository.BookingRepository;
import com.example.demo.repository.FlightRepository;
import com.example.demo.repository.SeatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.stream.Collectors;

@Service
public class ReportService {
    
    @Autowired
    private FlightRepository flightRepository;
    
    @Autowired
    private BookingRepository bookingRepository;
    
    @Autowired
    private SeatRepository seatRepository;
    
    public void printMostProfitableFlights() {
        List<Flight> flights = flightRepository.findAllScheduledFlights();
        
        if (flights.isEmpty()) {
            System.out.println("No flights available for report.");
            return;
        }
        
        Map<Flight, Double> flightRevenue = new LinkedHashMap<>();
        
        for (Flight flight : flights) {
            List<Booking> bookings = bookingRepository.findConfirmedBookingsByFlight(flight.getId());
            double revenue = bookings.stream()
                .mapToDouble(Booking::getFare)
                .sum();
            flightRevenue.put(flight, revenue);
        }
        
        // Sort by revenue (descending)
        var sortedFlights = flightRevenue.entrySet().stream()
            .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
            .collect(Collectors.toList());
        
        System.out.println("\n========================================");
        System.out.println("    MOST PROFITABLE FLIGHTS REPORT");
        System.out.println("========================================");
        System.out.printf("%-15s %-20s %-20s %-10s\n", "Flight", "Route", "Bookings", "Revenue");
        System.out.println("----------------------------------------");
        
        for (var entry : sortedFlights) {
            Flight f = entry.getKey();
            Double revenue = entry.getValue();
            long bookingCount = bookingRepository.countConfirmedBookingsByFlight(f.getId());
            System.out.printf("%-15s %-20s %-10d ₹%-10.2f\n", 
                f.getFlightNumber(), 
                f.getSourceCity() + "-" + f.getDestinationCity(),
                bookingCount,
                revenue);
        }
        System.out.println("========================================\n");
    }
    
    public void printHighestBookingRoutes() {
        List<Flight> flights = flightRepository.findAllScheduledFlights();
        
        if (flights.isEmpty()) {
            System.out.println("No flights available for report.");
            return;
        }
        
        // Group by route and count bookings
        Map<String, Long> routeBookings = new LinkedHashMap<>();
        
        for (Flight flight : flights) {
            String route = flight.getSourceCity() + " → " + flight.getDestinationCity();
            long bookingCount = bookingRepository.countConfirmedBookingsByFlight(flight.getId());
            routeBookings.put(route, routeBookings.getOrDefault(route, 0L) + bookingCount);
        }
        
        // Sort by booking count (descending)
        var sortedRoutes = routeBookings.entrySet().stream()
            .sorted((a, b) -> Long.compare(b.getValue(), a.getValue()))
            .collect(Collectors.toList());
        
        System.out.println("\n========================================");
        System.out.println("    HIGHEST BOOKING ROUTES REPORT");
        System.out.println("========================================");
        System.out.printf("%-30s %-15s\n", "Route", "Total Bookings");
        System.out.println("----------------------------------------");
        
        for (var entry : sortedRoutes) {
            System.out.printf("%-30s %-15d\n", entry.getKey(), entry.getValue());
        }
        System.out.println("========================================\n");
    }
    
    public void printSeatOccupancyReport(Long flightId) {
        Flight flight = flightRepository.findById(flightId).orElse(null);
        if (flight == null) {
            System.out.println("Flight not found!");
            return;
        }
        
        List<Seat> seats = seatRepository.findBookedSeatsByFlight(flightId);
        long bookedSeats = seats.size();
        long availableSeats = seatRepository.countAvailableSeatsByFlight(flightId);
        long totalSeats = flight.getTotalSeats();
        
        double occupancyPercentage = (bookedSeats * 100.0) / totalSeats;
        
        System.out.println("\n========================================");
        System.out.println("    SEAT OCCUPANCY REPORT");
        System.out.println("========================================");
        System.out.println("Flight: " + flight.getFlightNumber());
        System.out.println("Route: " + flight.getSourceCity() + " → " + flight.getDestinationCity());
        System.out.println("Departure: " + flight.getDepartureTime());
        System.out.println("----------------------------------------");
        System.out.println("Total Seats: " + totalSeats);
        System.out.println("Booked Seats: " + bookedSeats);
        System.out.println("Available Seats: " + availableSeats);
        System.out.println("Occupancy: " + String.format("%.2f%%", occupancyPercentage));
        System.out.println("Current Price: ₹" + flight.getPricePerSeat());
        System.out.println("========================================\n");
    }
    
    public void printRevenueStatistics() {
        List<Flight> flights = flightRepository.findAllScheduledFlights();
        
        if (flights.isEmpty()) {
            System.out.println("No flights available for report.");
            return;
        }
        
        double totalRevenue = 0;
        long totalBookings = 0;
        
        for (Flight flight : flights) {
            List<Booking> bookings = bookingRepository.findConfirmedBookingsByFlight(flight.getId());
            totalBookings += bookings.size();
            for (Booking booking : bookings) {
                totalRevenue += booking.getFare();
            }
        }
        
        double avgTicketPrice = totalBookings > 0 ? totalRevenue / totalBookings : 0;
        
        System.out.println("\n========================================");
        System.out.println("    REVENUE STATISTICS REPORT");
        System.out.println("========================================");
        System.out.println("Total Confirmed Bookings: " + totalBookings);
        System.out.println("Total Revenue: ₹" + String.format("%.2f", totalRevenue));
        System.out.println("Average Ticket Price: ₹" + String.format("%.2f", avgTicketPrice));
        System.out.println("========================================\n");
    }
}
