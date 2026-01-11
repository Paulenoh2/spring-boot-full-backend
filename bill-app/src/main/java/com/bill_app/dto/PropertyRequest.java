package com.bill_app.dto;

import com.bill_app.properties.PropertyType;
import com.bill_app.properties.ListingType;
import lombok.Data;
import java.math.BigDecimal;

@Data
public class PropertyRequest {
    private Long userId;
    private String title;
    private String description;
    private PropertyType propertyType;
    private ListingType listingType;
    private String location;
    private BigDecimal price;
    private Integer bedrooms;
    private Integer bathrooms;
    private Double area;
    private String contactEmail;
    private String contactPhone;
    private Boolean hasParking = false;
    private Boolean hasGarden = false;
    private Boolean hasPool = false;
    private Boolean furnished = false;
}