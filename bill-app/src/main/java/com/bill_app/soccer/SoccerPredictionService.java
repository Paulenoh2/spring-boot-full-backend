package com.bill_app.soccer;

import com.bill_app.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SoccerPredictionService {

    private final SoccerPredictionRepository repo;
    private final UserRepository userRepo;

    public List<SoccerPrediction> getByUserId(Long userId) {
        return repo.findByUserUserId(userId);
    }

    public SoccerPrediction create(SoccerPrediction prediction) {
        return repo.save(prediction);
    }

    public Optional<SoccerPrediction> update(Long id, SoccerPrediction prediction) {
        return repo.findById(id).map(existing -> {

            existing.setEntries(prediction.getEntries());

            // ✅ UPDATE GAME CODE IF PROVIDED
            if (prediction.getGameCode() != null) {
                existing.setGameCode(prediction.getGameCode());
            }

            return repo.save(existing);
        });
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }

    public List<SoccerPrediction> findAll() {
        return repo.findAll();
    }
}
