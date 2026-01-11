package com.bill_app.number;

import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class NumberPredictionService {

    private final NumberPredictionRepository repo;
    private final UserRepository userRepo;

    public List<NumberPrediction> getByUserId(Long userId) {
        return repo.findByUserUserId(userId);
    }

    public NumberPrediction create(NumberPrediction prediction) {
        return repo.save(prediction);
    }

    public Optional<NumberPrediction> update(Long id, NumberPrediction prediction) {
        return repo.findById(id).map(existing -> {
            existing.setNumbers(prediction.getNumbers());
            existing.setProvider(prediction.getProvider());
            existing.setDescription(prediction.getDescription());
            return repo.save(existing);
        });
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public List<NumberPrediction> findAll() {
        return repo.findAll();
    }
}
