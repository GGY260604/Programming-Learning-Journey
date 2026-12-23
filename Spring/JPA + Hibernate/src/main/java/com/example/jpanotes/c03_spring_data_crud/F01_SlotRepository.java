package com.example.jpanotes.c03_spring_data_crud;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Chapter 3 — Spring Data JPA Repository for {@link F02_Slot}.
 *
 * WHY THIS IS AN INTERFACE WITH ZERO IMPLEMENTATION CODE:
 * At startup, Spring Data JPA generates a dynamic proxy backed by {@code SimpleJpaRepository},
 * which delegates to JPA's {@code EntityManager}. Extending {@code JpaRepository<F02_Slot, Long>}
 * immediately gives us:
 *   - save(entity) / saveAll(entities)
 *   - findById(id) -> Optional<F02_Slot>
 *   - findAll() / findAll(Sort) / findAll(Pageable)
 *   - existsById(id)
 *   - count()
 *   - deleteById(id) / delete(entity)
 *
 * TYPE PARAMETERS:
 * - First parameter  (F02_Slot): the managed @Entity class.
 * - Second parameter (Long):     the type of its @Id field (MUST match F02_Slot.id).
 *
 * KEY RULE:
 * You do NOT need @Repository on interfaces extending JpaRepository — Spring Data detects them
 * automatically and translates persistence exceptions into Spring's DataAccessException hierarchy.
 */
public interface F01_SlotRepository extends JpaRepository<F02_Slot, Long> {

    /**
     * Ordered read executed directly in SQL (ORDER BY starts_at ASC).
     * Avoids both raw string Sort.by("startsAt") warnings and strict IDE null-analysis
     * warnings on TypedPropertyPath method references.
     */
    List<F02_Slot> findAllByOrderByStartsAtAsc();

    /** Ordered read executed directly in SQL (ORDER BY id ASC). */
    List<F02_Slot> findAllByOrderByIdAsc();
}
