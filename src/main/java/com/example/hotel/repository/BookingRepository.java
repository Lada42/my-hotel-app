package com.example.hotel.repository;

import com.example.hotel.entity.Booking;
import com.example.hotel.entity.Client;
import com.example.hotel.entity.Room;
import com.example.hotel.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;


import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Integer> {
    List<Booking> findByUser(User user);
    List<Booking> findByClient(Client client);
    @Query("SELECT b FROM Booking b WHERE b.bookingId = :id AND b.user = :user")
    Optional<Booking> findByIdAndUser(@Param("id") int id, @Param("user") User user);
    @Query("SELECT CASE WHEN COUNT(b) > 0 THEN true ELSE false END FROM Booking b WHERE b.bookingId = :id AND b.user = :user AND b.paymentStatus = 'NOT_PAID' AND b.checkIn > CURRENT_DATE")
    boolean canEdit(@Param("id") int id, @Param("user") User user);
    @Query("SELECT b FROM Booking b WHERE b.room = :room AND ((b.checkIn BETWEEN :checkIn AND :checkOut) OR (b.checkOut BETWEEN :checkIn AND :checkOut) OR (b.checkIn <= :checkIn AND b.checkOut >= :checkOut))")
    List<Booking> findByRoomAndDates(@Param("room") Room room, @Param("checkIn") Date checkIn, @Param("checkOut") Date checkOut);
}