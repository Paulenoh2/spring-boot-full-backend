package com.bill_app.soccer_code;

import com.bill_app.dto.CodePredictionRequest;
import com.bill_app.soccer_code.CodePrediction;
import com.bill_app.soccer_code.CodePredictionService;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services/code")
@RequiredArgsConstructor
public class CodePredictionController {

    private final CodePredictionService service;
    private final UserRepository userRepo;

    // ================= GET ALL =================
    @GetMapping
    public List<CodePrediction> getAll() {
        return service.findAll();
    }

    // ================= GET BY USER =================
    @GetMapping("/user/{userId}")
    public List<CodePrediction> getByUser(@PathVariable Long userId) {
        return service.getByUserId(userId);
    }

    // ================= CREATE =================
    @PostMapping
    public CodePrediction create(@RequestBody CodePredictionRequest req) {
        User user = userRepo.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        CodePrediction prediction = new CodePrediction();
        prediction.setUser(user);
        prediction.setProvider(req.getProvider());
        prediction.setCode(req.getCode());
        prediction.setDescription(req.getDescription());

        return service.create(prediction);
    }

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public CodePrediction update(@PathVariable Long id,
                                 @RequestBody CodePredictionRequest req) {

        CodePrediction prediction = new CodePrediction();
        prediction.setProvider(req.getProvider());
        prediction.setCode(req.getCode());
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
