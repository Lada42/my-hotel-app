package com.example.hotel.controller.rest;

import com.example.hotel.entity.Booking;
import com.example.hotel.entity.Client;
import com.example.hotel.entity.Room;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.ClientRepository;
import com.example.hotel.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingRestController {

    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private ClientRepository clientRepository;

    @GetMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Booking> getBookingById(@PathVariable int id) {
        return bookingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Booking> createBooking(@RequestParam int roomId,
                                                 @RequestParam int clientId,
                                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkIn,
                                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkOut) {
        Room room = roomRepository.findById(roomId).orElse(null);
        Client client = clientRepository.findById(clientId).orElse(null);
        if (room == null || client == null) {
            return ResponseEntity.badRequest().build();
        }
        Booking booking = new Booking(room, client, checkIn, checkOut);
        Booking saved = bookingRepository.save(booking);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Booking> updateBooking(@PathVariable int id,
                                                 @RequestParam int roomId,
                                                 @RequestParam int clientId,
                                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkIn,
                                                 @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date checkOut) {
        return (ResponseEntity<Booking>) bookingRepository.findById(id)
                .map(booking -> {
                    Room room = roomRepository.findById(roomId).orElse(null);
                    Client client = clientRepository.findById(clientId).orElse(null);
                    if (room == null || client == null) return ResponseEntity.<Booking>badRequest().build();
                    booking.setRoom(room);
                    booking.setClient(client);
                    booking.setCheckIn(checkIn);
                    booking.setCheckOut(checkOut);
                    return ResponseEntity.ok(bookingRepository.save(booking));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteBooking(@PathVariable int id) {
        if (bookingRepository.existsById(id)) {
            bookingRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}