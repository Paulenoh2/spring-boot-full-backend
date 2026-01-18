package com.bill_app.soccer_code;

import com.bill_app.soccer_code.CodePrediction;
import com.bill_app.soccer_code.CodePredictionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CodePredictionService {

    private final CodePredictionRepository repo;

    public List<CodePrediction> findAll() {
        return repo.findAll();
    }

    public List<CodePrediction> getByUserId(Long userId) {
        return repo.findByUserId(userId);
    }

    public CodePrediction create(CodePrediction prediction) {
        return repo.save(prediction);
    }

    public Optional<CodePrediction> update(Long id, CodePrediction prediction) {
        return repo.findById(id).map(existing -> {
            existing.setProvider(prediction.getProvider());
            existing.setCode(prediction.getCode());
            existing.setDescription(prediction.getDescription());
            return repo.save(existing);
        });
    }

    public void delete(Long id) {
        repo.deleteById(id);
    }
}
