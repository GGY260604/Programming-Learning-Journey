package com.example.jpanotes.c04_derived_and_jpql;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Chapter 4 — Derived Query Methods & JPQL {@code @Query} with {@code @Param}.
 *
 * NOTE ON REPOSITORY DESIGN:
 * In a production application, you normally keep ONE {@code SlotRepository} per entity.
 * We split {@code F01_SlotQueryRepository} out from Chapter 3's {@code F01_SlotRepository}
 * solely so each chapter stays focused and easy to read on its own. Spring Data JPA cleanly
 * supports multiple repository interfaces targeting the same {@code F02_Slot} entity.
 *
 * DERIVED QUERIES vs JPQL (@Query):
 * - Derived query methods parse the Java method name at startup (e.g.,
 *   {@code findByLocationContainingIgnoreCase}). Great for short, readable filters — typos
 *   fail FAST at application boot instead of waiting for runtime!
 * - JPQL ({@code @Query}) lets you write explicit object-oriented queries when method names
 *   would grow painfully long or need custom expressions, joins, FETCH joins, or aggregates.
 *
 * CRITICAL JPQL RULE (most common mistake!):
 * Query the Java **entity name** ({@code F02_Slot}) and Java **field names** ({@code s.startsAt}),
 * NOT the SQL table name ({@code slots}) or SQL column name ({@code starts_at})!
 *
 * PARAMETER BINDING & SQL INJECTION SAFETY:
 * Named parameters ({@code :loc}, {@code :time}) bound via {@code @Param("loc")} compile down
 * to JDBC {@code PreparedStatement} placeholders ({@code ?}). Never concatenate user input into
 * a {@code @Query} string!
 */
public interface F01_SlotQueryRepository extends JpaRepository<F02_Slot, Long> {

    // -------------------------------------------------------------------------
    // 1) Derived Query Methods (parsed from method name by Spring Data JPA)
    // -------------------------------------------------------------------------

    /** Exact match: WHERE s.location = ? */
    List<F02_Slot> findByLocation(String location);

    /** Substring match: WHERE LOWER(s.location) LIKE LOWER('%' || ? || '%') */
    List<F02_Slot> findByLocationContainingIgnoreCase(String keyword);

    /** Prefix match: WHERE LOWER(s.location) LIKE LOWER(? || '%') (better index friendliness than leading %) */
    List<F02_Slot> findByLocationStartingWithIgnoreCase(String prefix);

    /** Date comparison: WHERE s.starts_at > ? */
    List<F02_Slot> findByStartsAtAfter(LocalDateTime time);

    /** Date comparison: WHERE s.starts_at < ? */
    List<F02_Slot> findByStartsAtBefore(LocalDateTime time);

    /** Inclusive range: WHERE s.starts_at BETWEEN ? AND ? */
    List<F02_Slot> findByStartsAtBetween(LocalDateTime start, LocalDateTime end);

    /** Combining conditions with AND + sorting directly in MySQL: ORDER BY s.starts_at ASC */
    List<F02_Slot> findByLocationContainingIgnoreCaseAndStartsAtAfterOrderByStartsAtAsc(
            String locationKeyword,
            LocalDateTime time
    );

    /** Combining conditions with OR: matches keyword in either location OR title */
    List<F02_Slot> findByLocationContainingIgnoreCaseOrTitleContainingIgnoreCase(String locKeyword, String titleKeyword);

    /** Sorting baked into the query name: ORDER BY s.starts_at ASC */
    List<F02_Slot> findByLocationContainingIgnoreCaseOrderByStartsAtAsc(String keyword);

    /** All rows ordered chronologically in SQL (not in Java memory!) */
    List<F02_Slot> findAllByOrderByStartsAtAsc();

    // -------------------------------------------------------------------------
    // 2) Explicit JPQL Queries (@Query + named @Param bindings)
    // -------------------------------------------------------------------------

    /**
     * Same behavior as the long derived query above, written cleanly as JPQL.
     * Notice Hibernate translates F02_Slot -> slots and s.startsAt -> starts_at.
     */
    @Query("""
            SELECT s
            FROM F02_Slot s
            WHERE LOWER(s.location) LIKE LOWER(CONCAT('%', :loc, '%'))
              AND s.startsAt > :time
            ORDER BY s.startsAt ASC
            """)
    List<F02_Slot> findUpcomingByLocationJpql(
            @Param("loc") String location,
            @Param("time") LocalDateTime time
    );

    /** Exact location match in JPQL, sorted chronologically. */
    @Query("SELECT s FROM F02_Slot s WHERE s.location = :loc ORDER BY s.startsAt ASC")
    List<F02_Slot> findByExactLocationJpql(@Param("loc") String location);

    /** Inclusive date-range filter using named JPQL parameters. */
    @Query("SELECT s FROM F02_Slot s WHERE s.startsAt BETWEEN :start AND :end ORDER BY s.startsAt ASC")
    List<F02_Slot> findBetweenJpql(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    /** Aggregate query executed inside MySQL so zero entity rows are transferred over the wire. */
    @Query("SELECT COUNT(s) FROM F02_Slot s WHERE s.startsAt > :time")
    long countUpcomingSlotsJpql(@Param("time") LocalDateTime time);
}
