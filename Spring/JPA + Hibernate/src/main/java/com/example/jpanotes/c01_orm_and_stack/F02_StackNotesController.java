package com.example.jpanotes.c01_orm_and_stack;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Chapter 1 Web Controller — renders the ORM & layered persistence stack overview.
 *
 * WHY THIS CONTROLLER EXISTS:
 * Serves a visual reference page at /c01/stack without hitting the database,
 * illustrating the exact path every request takes:
 *   Controller -> Service -> Spring Data JPA -> JPA -> Hibernate -> JDBC -> MySQL
 *
 * KEY RULE:
 * Controllers stay thin: gather view data (here static study notes from F01_OrmConceptNotes),
 * attach it to Spring's Model, and return a logical Thymeleaf template name matching
 * src/main/resources/templates/c01_orm_and_stack/01_stack_overview.html.
 */
@Controller
@RequestMapping("/c01")
public class F02_StackNotesController {

    @GetMapping("/stack")
    public String showStackOverview(Model model) {
        model.addAttribute("mismatches", F01_OrmConceptNotes.impedanceMismatches());
        model.addAttribute("tradeOffs", F01_OrmConceptNotes.benefitsAndLimitations());
        model.addAttribute("stackLayers", F01_OrmConceptNotes.persistenceStack());
        return "c01_orm_and_stack/01_stack_overview";
    }
}
