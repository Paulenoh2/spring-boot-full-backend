
package com.bill_app.number;

import com.bill_app.dto.NumberPredictionRequest;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services/number")
@RequiredArgsConstructor
public class NumberPredictionController {

    private final NumberPredictionRepository repo;
    private final NumberPredictionService service;
    private final UserRepository userRepo;

    // ================= GET ALL =================
    @GetMapping
    public List<NumberPrediction> getAll() {
        return service.findAll();
    }

    // ================= GET BY USER =================
    @GetMapping("/user/{userId}")
    public List<NumberPrediction> getByUser(@PathVariable Long userId) {
        return service.getByUserId(userId);
    }

    // ================= CREATE =================
    @PostMapping
    public NumberPrediction create(@RequestBody NumberPredictionRequest req) {
        User user = userRepo.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        NumberPrediction prediction = new NumberPrediction();
        prediction.setUser(user);
        prediction.setProvider(req.getProvider());
        prediction.setNumbers(req.getNumbers());
        prediction.setDescription(req.getDescription());

        return service.create(prediction);
    }

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public NumberPrediction update(@PathVariable Long id,
                                   @RequestBody NumberPredictionRequest req) {
        NumberPrediction prediction = new NumberPrediction();
        prediction.setProvider(req.getProvider());
        prediction.setNumbers(req.getNumbers());
        prediction.setDescription(req.getDescription());

        return service.update(id, prediction)
                .orElseThrow(() -> new RuntimeException("Prediction not found"));
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
