package com.example.jpanotes.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Dashboard controller routing to all six interactive JPA & Hibernate study chapters.
 *
 * Intentionally avoids querying the database so the home index loads instantly and acts
 * as a clean navigation hub into each chapter's live examples.
 */
@Controller
public class HomeController {

    /** Metadata card displayed on templates/index.html for each chapter. */
    public record ChapterLink(
            String code,
            String pkg,
            String title,
            String summary,
            String path
    ) {}

    @GetMapping("/")
    public String home(Model model) {
        List<ChapterLink> chapters = List.of(
                new ChapterLink(
                        "01",
                        "c01_orm_and_stack",
                        "ORM & Persistence Stack",
                        "Object-relational mismatch, benefits vs limitations, and Controller -> Service -> Spring Data -> JPA -> Hibernate -> JDBC -> MySQL.",
                        "/c01/stack"
                ),
                new ChapterLink(
                        "02",
                        "c02_entity_mapping",
                        "Entity Mapping",
                        "@Entity, @Table, @Id, GenerationType.IDENTITY, @Column, @Transient status, protected no-arg constructor, and generated vs assigned IDs.",
                        "/c02/entities"
                ),
                new ChapterLink(
                        "03",
                        "c03_spring_data_crud",
                        "Spring Data CRUD & Optional",
                        "JpaRepository<F02_Slot, Long> with save(), findAll(), findById() Optional, dirty-check updates, deleteById(), existsById(), and count().",
                        "/c03/slots"
                ),
                new ChapterLink(
                        "04",
                        "c04_derived_and_jpql",
                        "Derived Queries & JPQL",
                        "Containing, StartingWith, After/Before, Between, And/Or, OrderByStartsAtAsc, @Query with :loc / :time & @Param, and Java vs DB filtering.",
                        "/c04/search"
                ),
                new ChapterLink(
                        "05",
                        "c05_entity_relationships",
                        "Entity Relationships",
                        "Unidirectional @ManyToOne (FetchType.LAZY), @JoinColumn, @Enumerated(EnumType.STRING), findByStudent_Id, and existsBySlot_IdAndStatus.",
                        "/c05/bookings"
                ),
                new ChapterLink(
                        "06",
                        "c06_transactions",
                        "Transactions & Atomicity",
                        "@Transactional commit vs rollback on unchecked exceptions, dirty checking on cancelBooking(), and live before/after DB row verification.",
                        "/c06/transactions"
                )
        );
        model.addAttribute("chapters", chapters);
        return "index";
    }
}
