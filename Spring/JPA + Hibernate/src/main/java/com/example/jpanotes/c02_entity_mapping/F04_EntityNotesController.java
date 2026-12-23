package com.example.jpanotes.c02_entity_mapping;

import com.example.jpanotes.c03_spring_data_crud.F01_SlotRepository;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Chapter 2 Web Controller — demonstrates @Entity mapping rules and @Transient computation.
 *
 * Notice how the page pairs:
 * - Real rows fetched from MySQL ({@code slots} and {@code students})
 * - Calculated @Transient {@code F01_SlotStatus} values computed in Java at render time
 * - Annotation reference cards explaining why each mapping rule exists
 *
 * NOTE ON EntityManager:
 * Here we inject EntityManager solely to display the seeded {@code F03_Student} rows without
 * creating an extra StudentRepository file beyond the project layout. Under the hood, every
 * Spring Data JpaRepository delegates to this exact same transactional EntityManager.
 */
@Controller
@RequestMapping("/c02")
public class F04_EntityNotesController {

    /** Small view record documenting each core JPA entity-mapping annotation. */
    public record MappingRule(String annotation, String example, String purposeAndPitfall) {}

    private final F01_SlotRepository slotRepository;
    private final EntityManager entityManager;

    public F04_EntityNotesController(F01_SlotRepository slotRepository, EntityManager entityManager) {
        this.slotRepository = slotRepository;
        this.entityManager = entityManager;
    }

    @GetMapping("/entities")
    public String showEntityRules(Model model) {
        List<F02_Slot> slots = slotRepository.findAll();
        List<F03_Student> students = entityManager
                .createQuery("SELECT s FROM F03_Student s ORDER BY s.id", F03_Student.class)
                .getResultList();

        List<MappingRule> rules = List.of(
                new MappingRule(
                        "@Entity",
                        "@Entity public class F02_Slot",
                        "Registers the class with JPA. Without a custom name, JPQL references it as F02_Slot (not the SQL table name slots)."
                ),
                new MappingRule(
                        "@Table",
                        "@Table(name = \"slots\")",
                        "Explicitly connects the entity to the physical MySQL table name. Prevents surprises from naming strategies or SQL reserved words."
                ),
                new MappingRule(
                        "@Id + @GeneratedValue",
                        "@GeneratedValue(strategy = GenerationType.IDENTITY)",
                        "Marks the primary key and delegates generation to MySQL AUTO_INCREMENT. Note: IDENTITY forces INSERT immediately so Hibernate knows the ID."
                ),
                new MappingRule(
                        "@Column",
                        "@Column(name = \"starts_at\", nullable = false)",
                        "Maps camelCase Java fields to snake_case SQL columns and expresses length/nullability/uniqueness matching ddl-auto=validate."
                ),
                new MappingRule(
                        "@Transient",
                        "@Transient private F01_SlotStatus status;",
                        "Excludes a field from persistence completely. Hibernate skips it in SELECT, INSERT, UPDATE, and schema validation."
                ),
                new MappingRule(
                        "protected no-arg ctor",
                        "protected F02_Slot() {}",
                        "Mandatory for JPA reflection and lazy-loading proxies. Keeping it protected avoids uninitialized object creation in app code."
                )
        );

        model.addAttribute("rules", rules);
        model.addAttribute("slots", slots);
        model.addAttribute("students", students);
        return "c02_entity_mapping/01_entity_rules";
    }
}
