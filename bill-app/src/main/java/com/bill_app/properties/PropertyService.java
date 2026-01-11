package com.bill_app.properties;

import com.bill_app.dto.PropertyRequest;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import com.bill_app.utility.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;

    // ✅ Simple CRUD methods (like number prediction)
    public List<Property> getByUserId(Long userId) {
        return propertyRepository.findByOwnerUserId(userId);
    }

    public List<Property> findAll() {
        return propertyRepository.findAll();
    }

    public Optional<Property> findById(Long id) {
        return propertyRepository.findById(id);
    }

    public Property create(Property property) {
        return propertyRepository.save(property);
    }

    public Optional<Property> update(Long id, Property property) {
        return propertyRepository.findById(id).map(existing -> {
            existing.setTitle(property.getTitle());
            existing.setDescription(property.getDescription());
            existing.setPropertyType(property.getPropertyType());
            existing.setListingType(property.getListingType());
            existing.setLocation(property.getLocation());
            existing.setPrice(property.getPrice());
            existing.setBedrooms(property.getBedrooms());
            existing.setBathrooms(property.getBathrooms());
            existing.setArea(property.getArea());
            existing.setContactEmail(property.getContactEmail());
            existing.setContactPhone(property.getContactPhone());
            existing.setHasParking(property.getHasParking());
            existing.setHasGarden(property.getHasGarden());
            existing.setHasPool(property.getHasPool());
            existing.setFurnished(property.getFurnished());
            return propertyRepository.save(existing);
        });
    }

    public void delete(Long id) {
        propertyRepository.deleteById(id);
    }

    // ✅ File upload method (your existing functionality)
    public Property savePropertyWithImages(String token, PropertyRequest request, List<MultipartFile> images) throws IOException {
        String email = jwtUtil.extractUsername(token.substring(7));
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Property property = new Property();
        property.setOwner(currentUser);
        property.setTitle(request.getTitle());
        property.setDescription(request.getDescription());
        property.setPropertyType(request.getPropertyType());
        property.setListingType(request.getListingType());
        property.setLocation(request.getLocation());
        property.setPrice(request.getPrice());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setArea(request.getArea());
        property.setContactEmail(request.getContactEmail());
        property.setContactPhone(request.getContactPhone());
        property.setHasParking(request.getHasParking());
        property.setHasGarden(request.getHasGarden());
        property.setHasPool(request.getHasPool());
        property.setFurnished(request.getFurnished());

        if (images != null && !images.isEmpty()) {
            List<String> urls = new ArrayList<>();
            Path uploadPath = Paths.get("uploads");

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            for (MultipartFile image : images) {
                String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
                Path filePath = uploadPath.resolve(fileName);
                Files.copy(image.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                urls.add("/uploads/" + fileName);
            }
            property.setImageUrls(urls);
        }

        return propertyRepository.save(property);
    }
}