package com.example.hotel.controller.user;

import com.example.hotel.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/rooms")
@PreAuthorize("hasRole('USER')")
public class RoomController {

    @Autowired
    private RoomRepository roomRepository;

    @GetMapping
    public String listRoomTypes(Model model) {
        List<String> types = roomRepository.findDistinctTypes();
        List<Map<String, Object>> roomTypesInfo = new ArrayList<>();
        for (String type : types) {
            Map<String, Object> typeInfo = new HashMap<>();
            typeInfo.put("type", type);
            Double minPrice = roomRepository.findMinPriceByType(type);
            typeInfo.put("price", minPrice != null ? minPrice : 0);
            typeInfo.put("description", getDescriptionForType(type));
            roomTypesInfo.add(typeInfo);
        }
        model.addAttribute("roomTypes", roomTypesInfo);
        return "rooms_list";
    }

    private String getDescriptionForType(String type) {
        switch (type.toLowerCase()) {
            case "standard": return "Уютный номер со всеми удобствами";
            case "deluxe": return "Просторный номер с улучшенной планировкой";
            case "suite": return "Роскошный люкс с гостиной зоной";
            default: return "Комфортабельный номер";
        }
    }


}