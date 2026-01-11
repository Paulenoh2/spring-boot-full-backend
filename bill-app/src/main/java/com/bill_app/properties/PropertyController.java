package com.bill_app.properties;

import com.bill_app.dto.PropertyRequest;
import com.bill_app.user.User;
import com.bill_app.user.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/services/properties")
@RequiredArgsConstructor
public class PropertyController {

    private final PropertyService propertyService;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    // ✅ Simple CRUD endpoints (like number prediction)
    @GetMapping("/user/{userId}")
    public List<Property> getByUser(@PathVariable Long userId) {
        return propertyService.getByUserId(userId);
    }

    @GetMapping
    public List<Property> getAll() {
        return propertyService.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Property> getById(@PathVariable Long id) {
        return propertyService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Simple JSON creation (without images)
    @PostMapping("/create")
    public Property createSimple(@RequestBody PropertyRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Property property = new Property();
        property.setOwner(user);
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

        return propertyService.create(property);
    }

    // ✅ File upload endpoint (your existing functionality)
    @PostMapping("/upload")
    public ResponseEntity<Property> createWithImages(
            @RequestHeader("Authorization") String token,
            @RequestPart("property") String propertyJson,
            @RequestPart(value = "images", required = false) List<MultipartFile> images
    ) throws IOException {
        PropertyRequest request = objectMapper.readValue(propertyJson, PropertyRequest.class);
        Property property = propertyService.savePropertyWithImages(token, request, images);
        return ResponseEntity.ok(property);
    }

    @PutMapping("/{id}")
    public Property update(@PathVariable Long id, @RequestBody PropertyRequest request) {
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Property property = new Property();
        property.setOwner(user);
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

        return propertyService.update(id, property)
                .orElseThrow(() -> new RuntimeException("Property not found"));
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        propertyService.delete(id);
    }
}