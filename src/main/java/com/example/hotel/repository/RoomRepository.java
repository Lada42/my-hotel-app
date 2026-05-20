package com.example.hotel.repository;

import com.example.hotel.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Date;
import java.util.List;

public interface RoomRepository extends JpaRepository<Room, Integer> {

    @Query("SELECT DISTINCT r.type FROM Room r")
    List<String> findDistinctTypes();

    @Query("SELECT MIN(r.price) FROM Room r WHERE r.type = :type")
    Double findMinPriceByType(@Param("type") String type);

    @Query("SELECT MAX(r.price) FROM Room r")
    Double findMaxPrice();

    @Query("SELECT DISTINCT r.type FROM Room r WHERE r.status = 'available'")
    List<String> findAvailableRoomTypes();

    @Query("SELECT r FROM Room r WHERE r.type = :type AND r.status = 'available'")
    List<Room> findAvailableRoomsByType(@Param("type") String type);

    // НОВЫЙ МЕТОД: все свободные комнаты на даты (без учёта типа)
    @Query("SELECT r FROM Room r WHERE r.status = 'available' AND NOT EXISTS (" +
            "SELECT b FROM Booking b WHERE b.room = r AND b.checkIn < :checkOut AND b.checkOut > :checkIn)")
    List<Room> findAvailableRoomsByDates(@Param("checkIn") Date checkIn, @Param("checkOut") Date checkOut);
    @Query("SELECT r FROM Room r WHERE r.type = :type AND r.status = 'available' AND NOT EXISTS (" +
            "SELECT b FROM Booking b WHERE b.room = r AND b.checkIn < :checkOut AND b.checkOut > :checkIn)")
    List<Room> findAvailableRoomsByTypeAndDates(@Param("type") String type,
                                                @Param("checkIn") Date checkIn,
                                                @Param("checkOut") Date checkOut);
    @Query("SELECT DISTINCT r.type, MIN(r.price) FROM Room r WHERE r.status = 'available' AND NOT EXISTS (" +
            "SELECT b FROM Booking b WHERE b.room = r AND b.checkIn < :checkOut AND b.checkOut > :checkIn) " +
            "GROUP BY r.type")
    List<Object[]> findAvailableRoomTypesWithMinPriceByDates(@Param("checkIn") Date checkIn, @Param("checkOut") Date checkOut);

}