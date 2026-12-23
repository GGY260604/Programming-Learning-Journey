package com.example.jpanotes.c03_spring_data_crud;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Chapter 3 — Service demonstrating core JpaRepository CRUD operations & Optional handling.
 *
 * PATTERNS & RULES HIGHLIGHTED:
 * 1) Constructor injection keeps dependencies immutable ({@code private final}) and easy to test.
 * 2) Class-level {@code @Transactional(readOnly = true)} optimizes reads (Hibernate can skip
 *    dirty-checking snapshots); write methods override it with {@code @Transactional}.
 * 3) {@code findById(id)} returns {@code Optional<F02_Slot>} instead of null so callers are forced
 *    to handle the "not found" case explicitly (never call {@code .get()} blindly!).
 * 4) {@code updateLocation(...)} mutates the managed entity inside {@code @Transactional}.
 *    When the transaction commits, Hibernate's dirty checking emits the SQL UPDATE automatically
 *    even without calling {@code slotRepository.save(slot)}!
 *
 * COMMON PITFALLS:
 * - Calling {@code slotRepository.deleteById(id)} on a slot still referenced by a booking FK:
 *   MySQL rejects the DELETE and Spring throws {@code DataIntegrityViolationException}.
 * - Expecting {@code findById} to return null or calling {@code optional.get()} without checking:
 *   leads to {@code NoSuchElementException} in production. Use {@code orElseThrow(...)},
 *   {@code map(...)}, or {@code ifPresent(...)}.
 */
@Service
@Transactional(readOnly = true)
public class F02_SlotCrudService {

    private final F01_SlotRepository slotRepository;

    public F02_SlotCrudService(F01_SlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    /**
     * CREATE — {@code save()} calls EntityManager.persist() when {@code id == null}.
     * Because F02_Slot uses GenerationType.IDENTITY, MySQL executes INSERT immediately so the
     * returned managed entity already has its generated primary key populated.
     */
    @Transactional
    public F02_Slot createSlot(String title, String location, LocalDateTime startsAt, int capacity) {
        F02_Slot slot = new F02_Slot(title, location, startsAt, capacity);
        return slotRepository.save(slot);
    }

    /**
     * READ (all) — returns all slots ordered by startsAt ascending in SQL.
     * Uses a repository ordered finder instead of raw string Sort.by("startsAt") or a
     * TypedPropertyPath method reference, keeping both Spring Tools and strict IDE null
     * analysis completely warning-free.
     * For large tables in production, prefer Pageable pagination instead of unbounded reads.
     */
    public List<F02_Slot> findAllSlots() {
        return slotRepository.findAllByOrderByStartsAtAsc();
    }

    /**
     * READ (one) — {@code findById()} returns {@code Optional<F02_Slot>}.
     * Returning Optional makes absence explicit in the method signature.
     */
    public Optional<F02_Slot> findSlotById(Long id) {
        return slotRepository.findById(id);
    }

    /**
     * UPDATE — loads a managed entity via findById(), mutates its location, and relies on
     * Hibernate dirty checking to emit SQL UPDATE on transaction commit.
     * Calling save() here is harmless but unnecessary for an already-managed entity.
     */
    @Transactional
    public F02_Slot updateLocation(Long id, String newLocation) {
        F02_Slot slot = slotRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Slot not found with id=" + id));
        slot.changeLocation(newLocation);
        return slot;
    }

    /**
     * DELETE — checks existence first with {@code existsById(id)} to return a friendly message,
     * then executes {@code deleteById(id)}.
     * Returns true if deleted, false if no slot existed with that ID.
     * Throws DataIntegrityViolationException if a booking row still references this slot via FK.
     */
    @Transactional
    public boolean deleteSlot(Long id) {
        if (!slotRepository.existsById(id)) {
            return false;
        }
        slotRepository.deleteById(id);
        return true;
    }

    /**
     * EXISTS — lighter intent than loading the full row just to check presence.
     */
    public boolean slotExists(Long id) {
        return slotRepository.existsById(id);
    }

    /**
     * COUNT — executes SELECT COUNT(*) FROM slots in SQL (never load findAll().size()!).
     */
    public long countSlots() {
        return slotRepository.count();
    }
}
