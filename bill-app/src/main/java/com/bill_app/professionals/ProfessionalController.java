package com.bill_app.professionals;

import com.bill_app.dto.ProfessionalRequest;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services/professionals")
@RequiredArgsConstructor
public class ProfessionalController {

    private final ProfessionalService service;
    private final UserRepository userRepo;

    @GetMapping("/user/{userId}")
    public List<Professional> getByUser(@PathVariable Long userId) {
        return service.getByUserId(userId);
    }

    @GetMapping
    public List<Professional> getAll() {
        return service.findAll();
    }

    @GetMapping("/search")
    public List<Professional> search(
            @RequestParam(required = false) String professionType,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String searchQuery
    ) {
        return service.searchProfessionals(professionType, location, searchQuery);
    }

    @PostMapping
    public Professional create(@RequestBody ProfessionalRequest req) {
        User user = userRepo.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Professional professional = new Professional();
        professional.setUser(user);
        professional.setName(req.getName());
        professional.setProfessionType(req.getProfessionType());
        professional.setSpecialization(req.getSpecialization());
        professional.setLocation(req.getLocation());
        professional.setProfileImageUrl(req.getProfileImageUrl());
        professional.setRating(req.getRating());
        professional.setAvailability(req.getAvailability());
        professional.setEmail(req.getEmail());
        professional.setPhoneNumber(req.getPhoneNumber());

        return service.createProfessional(professional);
    }

    @PutMapping("/{id}")
    public Professional update(@PathVariable Long id, @RequestBody ProfessionalRequest req) {
        User user = userRepo.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Professional professional = new Professional();
        professional.setUser(user);
        professional.setName(req.getName());
        professional.setProfessionType(req.getProfessionType());
        professional.setSpecialization(req.getSpecialization());
        professional.setLocation(req.getLocation());
        professional.setProfileImageUrl(req.getProfileImageUrl());
        professional.setRating(req.getRating());
        professional.setAvailability(req.getAvailability());
        professional.setEmail(req.getEmail());
        professional.setPhoneNumber(req.getPhoneNumber());

        return service.updateProfessional(id, professional)
                .orElseThrow(() -> new RuntimeException("Professional not found"));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.deleteProfessional(id);
    }
}
