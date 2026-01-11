package com.bill_app.properties;

import com.bill_app.user.User;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "properties")
public class Property {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PropertyType propertyType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ListingType listingType;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private BigDecimal price;

    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;

    @ElementCollection
    @CollectionTable(name = "property_images", joinColumns = @JoinColumn(name = "property_id"))
    @Column(name = "image_url")
    private List<String> imageUrls = new ArrayList<>();

    private String contactEmail;
    private String contactPhone;

    @Enumerated(EnumType.STRING)
    private AvailabilityStatus availability = AvailabilityStatus.AVAILABLE;

    private Boolean hasParking = false;
    private Boolean hasGarden = false;
    private Boolean hasPool = false;
    private Boolean furnished = false;

    // Link property to owner
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id", nullable = false)
    @JsonIgnoreProperties({"properties", "password"}) // prevent recursion and hide sensitive fields
    private User owner;
}
