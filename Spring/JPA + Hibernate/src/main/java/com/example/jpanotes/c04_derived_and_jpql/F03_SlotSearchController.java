package com.example.jpanotes.c04_derived_and_jpql;

import com.example.jpanotes.c02_entity_mapping.F02_Slot;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Chapter 4 Web Controller — interactive runner for derived queries, JPQL @Query,
 * and Java-vs-DB filtering comparison.
 *
 * Notice all query params are optional with sensible defaults so opening /c04/search
 * immediately shows live query results against the seeded slots (101–104).
 */
@Controller
@RequestMapping("/c04")
public class F03_SlotSearchController {

    private final F02_SlotSearchService searchService;

    public F03_SlotSearchController(F02_SlotSearchService searchService) {
        this.searchService = searchService;
    }

    @GetMapping("/search")
    public String search(
            @RequestParam(defaultValue = "compare") String mode,
            @RequestParam(defaultValue = "Room") String location,
            @RequestParam(defaultValue = "Lab") String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime after,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime before,
            Model model) {

        LocalDateTime effectiveAfter = after != null ? after : LocalDateTime.of(2026, 12, 1, 0, 0);
        LocalDateTime effectiveBefore = before != null ? before : LocalDateTime.of(2027, 1, 31, 23, 59);

        // Always populate the main side-by-side comparison (Java vs Derived vs JPQL).
        model.addAttribute("comparison", searchService.compareUpcomingSearch(location, effectiveAfter));

        // Also run the selected standalone query pattern so learners can try every operator.
        List<F02_Slot> modeResults;
        List<F02_Slot> modeJpqlMirror = List.of();
        String modeLabel;
        String modeQueryHint;

        switch (mode) {
            case "exact" -> {
                modeResults = searchService.findExactLocation(location);
                modeJpqlMirror = searchService.findExactLocationJpql(location);
                modeLabel = "Exact Match (findByLocation vs @Query)";
                modeQueryHint = "SELECT s FROM F02_Slot s WHERE s.location = :loc ORDER BY s.startsAt ASC";
            }
            case "startingWith" -> {
                modeResults = searchService.findLocationStartingWith(location);
                modeLabel = "Prefix Match (findByLocationStartingWithIgnoreCase)";
                modeQueryHint = "Derived: WHERE LOWER(location) LIKE LOWER(CONCAT(:prefix, '%'))";
            }
            case "before" -> {
                modeResults = searchService.findBefore(effectiveBefore);
                modeLabel = "Before Date (findByStartsAtBefore)";
                modeQueryHint = "Derived: WHERE starts_at < :before";
            }
            case "after" -> {
                modeResults = searchService.findAfter(effectiveAfter);
                modeLabel = "After Date (findByStartsAtAfter)";
                modeQueryHint = "Derived: WHERE starts_at > :after";
            }
            case "between" -> {
                modeResults = searchService.findBetween(effectiveAfter, effectiveBefore);
                modeJpqlMirror = searchService.findBetweenJpql(effectiveAfter, effectiveBefore);
                modeLabel = "Date Range (findByStartsAtBetween vs @Query)";
                modeQueryHint = "SELECT s FROM F02_Slot s WHERE s.startsAt BETWEEN :start AND :end ORDER BY s.startsAt ASC";
            }
            case "or" -> {
                modeResults = searchService.findByLocationOrTitle(keyword);
                modeLabel = "OR Filter (findByLocationContainingIgnoreCaseOrTitleContainingIgnoreCase)";
                modeQueryHint = "Derived: WHERE LOWER(location) LIKE %:kw% OR LOWER(title) LIKE %:kw%";
            }
            case "ordered" -> {
                modeResults = searchService.findLocationContaining(location);
                modeLabel = "Containing + Ordered (findByLocationContainingIgnoreCaseOrderByStartsAtAsc)";
                modeQueryHint = "Derived: WHERE LOWER(location) LIKE %:loc% ORDER BY starts_at ASC";
            }
            default -> {
                mode = "compare";
                modeResults = searchService.findAllOrdered();
                modeLabel = "All Slots Chronologically (findAllByOrderByStartsAtAsc)";
                modeQueryHint = "Derived: SELECT * FROM slots ORDER BY starts_at ASC";
            }
        }

        model.addAttribute("mode", mode);
        model.addAttribute("location", location);
        model.addAttribute("keyword", keyword);
        model.addAttribute("after", effectiveAfter);
        model.addAttribute("before", effectiveBefore);
        model.addAttribute("modeResults", modeResults);
        model.addAttribute("modeJpqlMirror", modeJpqlMirror);
        model.addAttribute("modeLabel", modeLabel);
        model.addAttribute("modeQueryHint", modeQueryHint);

        return "c04_derived_and_jpql/01_slot_search";
    }
}
