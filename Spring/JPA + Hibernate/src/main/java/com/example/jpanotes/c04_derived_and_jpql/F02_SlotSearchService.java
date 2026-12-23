package com.example.jpanotes.c04_derived_and_jpql;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

/**
 * Chapter 4 — Service comparing **Java-side filtering** vs **Database-side filtering**.
 *
 * WHY DATABASE FILTERING WINS:
 * - Java filtering ({@code findAll().stream().filter(...)}) pulls EVERY row across the network
 *   into JVM heap memory, forces Hibernate to hydrate objects you immediately throw away, and
 *   cannot leverage MySQL B-tree indexes. With 4 seeded rows it looks fine; with 400,000 rows
 *   it causes latency spikes and OutOfMemoryError.
 * - Derived queries and JPQL push the WHERE and ORDER BY clauses down to MySQL so only the
 *   matching rows travel back over JDBC.
 *
 * WHEN TO PICK WHICH:
 * - Derived query: 1–2 simple conditions (e.g., findByLocation, findByStartsAtAfter).
 * - JPQL @Query: 3+ conditions, OR precedence ambiguity, CONCAT/LOWER expressions,
 *   JOIN FETCH, or aggregate projections.
 */
@Service
@Transactional(readOnly = true)
public class F02_SlotSearchService {

    /** Side-by-side comparison payload rendered in Chapter 4's template. */
    public record UpcomingComparison(
            List<F02_Slot> javaFiltered,
            int totalRowsLoadedForJavaFilter,
            List<F02_Slot> derivedQueryResult,
            List<F02_Slot> jpqlQueryResult,
            long upcomingTotalCount
    ) {}

    private final F01_SlotQueryRepository queryRepository;

    public F02_SlotSearchService(F01_SlotQueryRepository queryRepository) {
        this.queryRepository = queryRepository;
    }

    /**
     * Intentionally demonstrates the anti-pattern (fetching everything into Java) alongside
     * both recommended DB-side approaches (derived query and JPQL).
     */
    public UpcomingComparison compareUpcomingSearch(String locationKeyword, LocalDateTime afterTime) {
        String safeKeyword = locationKeyword == null ? "" : locationKeyword.trim();
        String lowerKeyword = safeKeyword.toLowerCase(Locale.ROOT);

        // ANTI-PATTERN at scale: loads all rows from MySQL, then discards non-matching rows in RAM.
        List<F02_Slot> allRows = queryRepository.findAll();
        List<F02_Slot> javaFiltered = allRows.stream()
                .filter(s -> s.getLocation().toLowerCase(Locale.ROOT).contains(lowerKeyword))
                .filter(s -> s.getStartsAt().isAfter(afterTime))
                .sorted((a, b) -> compareByStartsAt(a, b))
                .toList();

        // RECOMMENDED (Option A): Spring Data derived query pushes BOTH WHERE and ORDER BY to MySQL.
        List<F02_Slot> derivedResult = queryRepository
                .findByLocationContainingIgnoreCaseAndStartsAtAfterOrderByStartsAtAsc(safeKeyword, afterTime);

        // RECOMMENDED (Option B): Explicit JPQL @Query handles WHERE + ORDER BY in MySQL cleanly.
        List<F02_Slot> jpqlResult = queryRepository.findUpcomingByLocationJpql(safeKeyword, afterTime);

        long upcomingCount = queryRepository.countUpcomingSlotsJpql(afterTime);
        return new UpcomingComparison(javaFiltered, allRows.size(), derivedResult, jpqlResult, upcomingCount);
    }

    public List<F02_Slot> findAllOrdered() {
        return queryRepository.findAllByOrderByStartsAtAsc();
    }

    public List<F02_Slot> findExactLocation(String location) {
        return queryRepository.findByLocation(location);
    }

    public List<F02_Slot> findExactLocationJpql(String location) {
        return queryRepository.findByExactLocationJpql(location);
    }

    public List<F02_Slot> findLocationContaining(String keyword) {
        return queryRepository.findByLocationContainingIgnoreCaseOrderByStartsAtAsc(keyword);
    }

    public List<F02_Slot> findLocationStartingWith(String prefix) {
        return queryRepository.findByLocationStartingWithIgnoreCase(prefix);
    }

    public List<F02_Slot> findAfter(LocalDateTime time) {
        return queryRepository.findByStartsAtAfter(time);
    }

    public List<F02_Slot> findBefore(LocalDateTime time) {
        return queryRepository.findByStartsAtBefore(time);
    }

    public List<F02_Slot> findBetween(LocalDateTime start, LocalDateTime end) {
        return queryRepository.findByStartsAtBetween(start, end);
    }

    public List<F02_Slot> findBetweenJpql(LocalDateTime start, LocalDateTime end) {
        return queryRepository.findBetweenJpql(start, end);
    }

    public List<F02_Slot> findByLocationOrTitle(String keyword) {
        return queryRepository.findByLocationContainingIgnoreCaseOrTitleContainingIgnoreCase(keyword, keyword);
    }

    /**
     * Explicit null-safe comparator avoids unchecked @NonNull receiver conversions
     * when IDEs enable strict annotation-based null analysis on method references.
     */
    private static int compareByStartsAt(F02_Slot a, F02_Slot b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return 1;
        }
        if (b == null) {
            return -1;
        }
        LocalDateTime t1 = a.getStartsAt();
        LocalDateTime t2 = b.getStartsAt();
        if (t1 == null && t2 == null) {
            return 0;
        }
        if (t1 == null) {
            return 1;
        }
        if (t2 == null) {
            return -1;
        }
        return t1.compareTo(t2);
    }
}
