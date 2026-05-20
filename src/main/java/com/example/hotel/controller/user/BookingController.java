package com.example.hotel.controller.user;

import com.example.hotel.entity.*;
import com.example.hotel.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.text.SimpleDateFormat;
import java.util.*;

@Controller
@RequestMapping("/bookings")
@PreAuthorize("hasRole('USER')")
public class BookingController {

    @Autowired
    private RoomRepository roomRepository;
    @Autowired
    private ClientRepository clientRepository;
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/select-dates")
    public String showDateForm(Model model) {
        model.addAttribute("today", new java.sql.Date(System.currentTimeMillis()));
        return "select_dates";
    }


    @GetMapping("/new")
    public String showBookingForm(@RequestParam String roomType,
                                  @RequestParam String checkIn,
                                  @RequestParam String checkOut,
                                  Model model) {
        model.addAttribute("roomType", roomType);
        model.addAttribute("checkIn", checkIn);
        model.addAttribute("checkOut", checkOut);
        return "booking_form";
    }

    @PostMapping("/new")
    public String createBooking(@RequestParam String roomType,
                                @RequestParam String firstName,
                                @RequestParam String lastName,
                                @RequestParam String email,
                                @RequestParam String phone,
                                @RequestParam String checkIn,
                                @RequestParam String checkOut,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date checkInDate = sdf.parse(checkIn);
            Date checkOutDate = sdf.parse(checkOut);
            Date today = new Date();

            if (checkInDate.before(today)) {
                redirectAttributes.addFlashAttribute("error", "Дата заезда не может быть раньше сегодняшнего дня.");
                return "redirect:/bookings/select-dates";
            }
            if (!checkOutDate.after(checkInDate)) {
                redirectAttributes.addFlashAttribute("error", "Дата выезда должна быть позже даты заезда.");
                return "redirect:/bookings/select-dates";
            }

            // Поиск свободной комнаты выбранного типа на указанные даты
            List<Room> availableRooms = roomRepository.findAvailableRoomsByTypeAndDates(roomType, checkInDate, checkOutDate);
            if (availableRooms.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Нет свободных комнат выбранного типа на указанные даты.");
                return "redirect:/bookings/select-dates";
            }
            Room room = availableRooms.get(0); // берём первую подходящую

            Client client = new Client(firstName, lastName, email, phone);
            clientRepository.save(client);

            User currentUser = userRepository.findByName(auth.getName()).orElseThrow();
            Booking booking = new Booking();
            booking.setRoom(room);
            booking.setClient(client);
            booking.setUser(currentUser);
            booking.setCheckIn(checkInDate);
            booking.setCheckOut(checkOutDate);
            booking.setPaymentStatus("NOT_PAID");
            bookingRepository.save(booking);

            redirectAttributes.addFlashAttribute("success", "Комната " + room.getRoomNumber() + " успешно забронирована!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/bookings/my";
    }

    @GetMapping("/my")
    public String myBookings(Authentication auth, Model model) {
        User currentUser = userRepository.findByName(auth.getName()).orElseThrow();
        List<Booking> bookings = bookingRepository.findByUser(currentUser);
        model.addAttribute("bookings", bookings);
        return "my_bookings";
    }

    @GetMapping("/cancel/{id}")
    public String cancelBooking(@PathVariable int id, Authentication auth, RedirectAttributes redirectAttributes) {
        Booking booking = bookingRepository.findById(id).orElse(null);
        if (booking != null && booking.getUser().getName().equals(auth.getName())) {
            bookingRepository.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Бронирование отменено");
        } else {
            redirectAttributes.addFlashAttribute("error", "Не удалось отменить бронирование");
        }
        return "redirect:/bookings/my";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable int id, Authentication auth, Model model, RedirectAttributes redirectAttributes) {
        User currentUser = userRepository.findByName(auth.getName()).orElseThrow();
        Booking booking = bookingRepository.findByIdAndUser(id, currentUser).orElse(null);
        if (booking == null || !"NOT_PAID".equals(booking.getPaymentStatus()) || booking.getCheckIn().before(new Date())) {
            redirectAttributes.addFlashAttribute("error", "Бронирование нельзя редактировать.");
            return "redirect:/bookings/my";
        }
        // Список всех типов комнат (или только доступных на новые даты, но для простоты – все типы)
        List<String> allTypes = roomRepository.findDistinctTypes();
        model.addAttribute("availableTypes", allTypes);
        model.addAttribute("booking", booking);
        return "booking_edit";
    }

    @GetMapping("/pay/{id}")
    public String payBooking(@PathVariable int id, Authentication auth, RedirectAttributes redirectAttributes) {
        User currentUser = userRepository.findByName(auth.getName()).orElseThrow();
        Booking booking = bookingRepository.findByIdAndUser(id, currentUser).orElse(null);
        if (booking == null) {
            redirectAttributes.addFlashAttribute("error", "Бронирование не найдено.");
            return "redirect:/bookings/my";
        }
        if ("PAID".equals(booking.getPaymentStatus())) {
            redirectAttributes.addFlashAttribute("error", "Бронирование уже оплачено.");
            return "redirect:/bookings/my";
        }
        booking.setPaymentStatus("PAID");
        bookingRepository.save(booking);
        redirectAttributes.addFlashAttribute("success", "Бронирование оплачено!");
        return "redirect:/bookings/my";
    }

    @PostMapping("/edit/{id}")
    public String updateBooking(@PathVariable int id,
                                @RequestParam String roomType,
                                @RequestParam String checkIn,
                                @RequestParam String checkOut,
                                Authentication auth,
                                RedirectAttributes redirectAttributes) {
        try {
            User currentUser = userRepository.findByName(auth.getName()).orElseThrow();
            Booking booking = bookingRepository.findByIdAndUser(id, currentUser).orElse(null);
            if (booking == null) {
                redirectAttributes.addFlashAttribute("error", "Бронирование не найдено.");
                return "redirect:/bookings/my";
            }
            if ("PAID".equals(booking.getPaymentStatus())) {
                redirectAttributes.addFlashAttribute("error", "Оплаченное бронирование нельзя изменить.");
                return "redirect:/bookings/my";
            }

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date newCheckIn = sdf.parse(checkIn);
            Date newCheckOut = sdf.parse(checkOut);
            Date today = new Date();

            if (newCheckIn.before(today)) {
                redirectAttributes.addFlashAttribute("error", "Дата заезда не может быть раньше сегодня.");
                return "redirect:/bookings/edit/" + id;
            }
            if (!newCheckOut.after(newCheckIn)) {
                redirectAttributes.addFlashAttribute("error", "Дата выезда должна быть позже даты заезда.");
                return "redirect:/bookings/edit/" + id;
            }

            List<Room> availableRooms = roomRepository.findAvailableRoomsByTypeAndDates(roomType, newCheckIn, newCheckOut);
            if (availableRooms.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Выбранный тип комнаты недоступен на новые даты.");
                return "redirect:/bookings/edit/" + id;
            }
            Room newRoom = availableRooms.get(0);

            booking.setRoom(newRoom);
            booking.setCheckIn(newCheckIn);
            booking.setCheckOut(newCheckOut);
            bookingRepository.save(booking);

            redirectAttributes.addFlashAttribute("success", "Бронирование успешно изменено!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Ошибка: " + e.getMessage());
        }
        return "redirect:/bookings/my";
    }
    @GetMapping("/api/available-rooms")
    @ResponseBody
    public List<Map<String, Object>> getAvailableRoomTypes(@RequestParam String checkIn,
                                                           @RequestParam String checkOut) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        try {
            Date checkInDate = sdf.parse(checkIn);
            Date checkOutDate = sdf.parse(checkOut);
            List<Object[]> results = roomRepository.findAvailableRoomTypesWithMinPriceByDates(checkInDate, checkOutDate);
            List<Map<String, Object>> types = new ArrayList<>();
            for (Object[] row : results) {
                Map<String, Object> map = new HashMap<>();
                map.put("type", row[0]);
                map.put("price", row[1]);
                types.add(map);
            }
            return types;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}