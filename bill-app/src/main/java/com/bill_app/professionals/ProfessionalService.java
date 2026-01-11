package com.bill_app.professionals;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProfessionalService {

    private final ProfessionalRepository repo;

    public List<Professional> getByUserId(Long userId) {
        return repo.findByUserUserId(userId);
    }

    public List<Professional> findAll() {
        return repo.findAll();
    }

    public Professional createProfessional(Professional professional) {
        return repo.save(professional);
    }

    public Optional<Professional> updateProfessional(Long id, Professional professional) {
        return repo.findById(id).map(existing -> {
            existing.setName(professional.getName());
            existing.setProfessionType(professional.getProfessionType());
            existing.setSpecialization(professional.getSpecialization());
            existing.setLocation(professional.getLocation());
            existing.setProfileImageUrl(professional.getProfileImageUrl());
            existing.setRating(professional.getRating());
            existing.setAvailability(professional.getAvailability());
            existing.setEmail(professional.getEmail());
            existing.setPhoneNumber(professional.getPhoneNumber());
            return repo.save(existing);
        });
    }

    public void deleteProfessional(Long id) {
        repo.deleteById(id);
    }

    public List<Professional> searchProfessionals(String professionType, String location, String searchQuery) {
        location = location != null ? location : "";
        searchQuery = searchQuery != null ? searchQuery : "";

        if (professionType != null && !professionType.equalsIgnoreCase("ALL")) {
            return repo.findByProfessionTypeAndLocationContainingIgnoreCaseAndNameContainingIgnoreCase(
                    professionType, location, searchQuery
            );
        }
        return repo.findByLocationContainingIgnoreCaseAndNameContainingIgnoreCase(location, searchQuery);
    }
}
