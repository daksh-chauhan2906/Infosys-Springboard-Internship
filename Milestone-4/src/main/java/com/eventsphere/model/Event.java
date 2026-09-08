package com.eventsphere.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Event name is required")
    @Size(max = 150)
    private String name;

    // nullable = true allows ddl-auto=update to add this column to existing rows without failing.
    // @NotNull is Bean Validation — enforced at the web/service layer, not at the DB column level.
    @NotNull(message = "Start date/time is required")
    @Column(nullable = true)
    private LocalDateTime startDateTime;

    @NotNull(message = "End date/time is required")
    @Column(nullable = true)
    private LocalDateTime endDateTime;

    @Size(max = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    private EventStatus status;

    @Column(unique = true, length = 20)
    private String registrationCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "venue_id")
    private Venue venue;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organizer_id")
    private Organizer organizer;

    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ResourceAllocation> resourceAllocations;

    public Event() {
        this.resourceAllocations = new ArrayList<>();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDateTime getStartDateTime() { return startDateTime; }
    public void setStartDateTime(LocalDateTime startDateTime) { this.startDateTime = startDateTime; }

    public LocalDateTime getEndDateTime() { return endDateTime; }
    public void setEndDateTime(LocalDateTime endDateTime) { this.endDateTime = endDateTime; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }

    public String getRegistrationCode() { return registrationCode; }
    public void setRegistrationCode(String registrationCode) { this.registrationCode = registrationCode; }

    public Venue getVenue() { return venue; }
    public void setVenue(Venue venue) { this.venue = venue; }

    public Organizer getOrganizer() { return organizer; }
    public void setOrganizer(Organizer organizer) { this.organizer = organizer; }

    public List<ResourceAllocation> getResourceAllocations() { return resourceAllocations; }
    public void setResourceAllocations(List<ResourceAllocation> ra) { this.resourceAllocations = ra; }

    // Convenience accessors for display (templates, reports)
    public LocalDate getDate() {
        return startDateTime != null ? startDateTime.toLocalDate() : null;
    }

    public LocalTime getTime() {
        return startDateTime != null ? startDateTime.toLocalTime() : null;
    }
}
