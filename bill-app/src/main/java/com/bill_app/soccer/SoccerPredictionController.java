package com.bill_app.soccer;

import com.bill_app.dto.SoccerPredictionRequest;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/services/soccer")
@RequiredArgsConstructor
public class SoccerPredictionController {

    private final SoccerPredictionRepository repo;
    private final SoccerPredictionService service;
    private final UserRepository userRepo;

    @GetMapping("/user/{userId}")
    public List<SoccerPrediction> getByUser(@PathVariable Long userId) {
        // More efficient: query the database directly for user's predictions
        Optional<User> user = userRepo.findById(userId);
        if (user.isPresent()) {
            return repo.findByUserUserId(user.get().getUserId());
        } else {
            throw new RuntimeException("User not found with ID: " + userId);
        }
    }

    @PostMapping
    public SoccerPrediction create(@RequestBody SoccerPredictionRequest req) {
        User user = userRepo.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        SoccerPrediction prediction = new SoccerPrediction();
        prediction.setUser(user);
        prediction.setEntries(req.getEntries());

        return repo.save(prediction);
    }

    @PutMapping("/{id}")
    public SoccerPrediction update(@PathVariable Long id, @RequestBody SoccerPredictionRequest req) {
        SoccerPrediction existing = repo.findById(id)
                .orElseThrow(() -> new RuntimeException("Prediction not found"));

        // Only update entries, keep the original user
        existing.setEntries(req.getEntries());

        return repo.save(existing);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        repo.deleteById(id);
    }

    @GetMapping
    public List<SoccerPrediction> getAll() {
        return service.findAll();
    }
}