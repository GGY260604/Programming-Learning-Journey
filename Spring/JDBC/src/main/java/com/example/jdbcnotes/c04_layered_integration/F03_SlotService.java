package com.example.jdbcnotes.c04_layered_integration;

import com.example.jdbcnotes.c01_persistence_basics.Slot;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Chapter 04 (LO4): Service layer orchestrating rules while staying JDBC-agnostic.
 *
 * LAYERED ARCHITECTURE FLOW:
 *   Controller (HTTP / Thymeleaf)
 *        │  delegates use-cases
 *        ▼
 *   Service (business rules, input normalization, validation)   <-- this class
 *        │  calls interface F01_SlotRepository
 *        ▼
 *   Repository (SQL / JDBC / ResultSet mapping)
 *        │  borrows pooled Connection via DataSource
 *        ▼
 *   MySQL (notes_db.slots)
 *
 * WHY NOT CALL F02_JdbcSlotRepository DIRECTLY?
 * Notice the constructor parameter type is the interface `F01_SlotRepository`,
 * NOT `F02_JdbcSlotRepository`. Spring automatically injects the active implementation
 * here (JDBC) and will seamlessly inject a JPA repository later without modifying
 * this service!
 *
 * COMMON PITFALL:
 * Putting SQL queries inside controllers or business validation inside repositories
 * tangles concerns together, making changes and unit testing much harder.
 */
@Service
public class F03_SlotService {

    private final F01_SlotRepository slotRepository;

    public F03_SlotService(F01_SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    public List<Slot> getAllSlots() {
        return slotRepository.findAll();
    }

    public List<Slot> searchByLocation(String rawLocation) {
        if (rawLocation == null || rawLocation.isBlank()) {
            return slotRepository.findAll();
        }
        return slotRepository.findByLocation(rawLocation.trim());
    }

    public Slot registerSlot(String rawService, String rawLocation, LocalDateTime startsAt) {
        String service = rawService == null ? "" : rawService.trim();
        String location = rawLocation == null ? "" : rawLocation.trim();

        if (service.isEmpty()) {
            throw new IllegalArgumentException("Service name must not be blank.");
        }
        if (location.isEmpty()) {
            throw new IllegalArgumentException("Location must not be blank.");
        }
        if (service.length() > 100 || location.length() > 100) {
            throw new IllegalArgumentException("Service and location must be 100 characters or fewer.");
        }
        if (startsAt == null) {
            throw new IllegalArgumentException("Start date/time is required.");
        }

        return slotRepository.create(new Slot(service, location, startsAt));
    }
}
