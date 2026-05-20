package com.example.hotel.controller.rest;

import com.example.hotel.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api")
public class AvailabilityController {

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping("/occupied-dates")
    public List<String> getOccupiedDates() {
        List<com.example.hotel.entity.Booking> bookings = bookingRepository.findAll();
        Set<String> occupiedDates = new HashSet<>();
        for (com.example.hotel.entity.Booking b : bookings) {
            LocalDate start = b.getCheckIn().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            LocalDate end = b.getCheckOut().toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            while (start.isBefore(end)) {
                occupiedDates.add(start.toString());
                start = start.plusDays(1);
            }
        }
        return new ArrayList<>(occupiedDates);
    }
}