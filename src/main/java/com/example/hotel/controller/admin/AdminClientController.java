package com.example.hotel.controller.admin;

import com.example.hotel.entity.Client;
import com.example.hotel.repository.BookingRepository;
import com.example.hotel.repository.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/clients")
@PreAuthorize("hasRole('ADMIN')")
public class AdminClientController {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private BookingRepository bookingRepository;

    @GetMapping
    public String listClients(Model model) {
        model.addAttribute("clients", clientRepository.findAll());
        return "admin/clients_list";
    }

    @GetMapping("/{id}/bookings")
    public String clientBookings(@PathVariable int id, Model model) {
        Client client = clientRepository.findById(id).orElseThrow();
        model.addAttribute("client", client);
        model.addAttribute("bookings", bookingRepository.findByClient(client));
        return "admin/client_bookings";
    }

    @GetMapping("/add")
    public String showAddForm(Model model) {
        model.addAttribute("client", new Client());
        return "admin/client_form";
    }

    @PostMapping("/add")
    public String addClient(@ModelAttribute Client client) {
        clientRepository.save(client);
        return "redirect:/admin/clients";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        Client client = clientRepository.findById(id).orElseThrow();
        model.addAttribute("client", client);
        return "admin/client_form";
    }

    @PostMapping("/edit/{id}")
    public String editClient(@PathVariable int id, @ModelAttribute Client client) {
        client.setClientId(id);
        clientRepository.save(client);
        return "redirect:/admin/clients";
    }

    @GetMapping("/delete/{id}")
    public String deleteClient(@PathVariable int id) {
        // можно добавить проверку на наличие бронирований
        clientRepository.deleteById(id);
        return "redirect:/admin/clients";
    }
}