package com.bill_app.properties;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByOwnerUserId(Long userId);

    // Keep your existing search methods
    List<Property> findByListingType(ListingType listingType);
    List<Property> findByLocationContainingIgnoreCase(String location);
    List<Property> findByPropertyType(PropertyType propertyType);
}