package com.bill_app.conference;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Data
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @ElementCollection
    @CollectionTable(name = "event_descriptions", joinColumns = @JoinColumn(name = "event_id"))
    @Column(name = "description_item")
    private List<String> description; // ✅ list instead of string

    private String location;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private boolean allDay;
}
