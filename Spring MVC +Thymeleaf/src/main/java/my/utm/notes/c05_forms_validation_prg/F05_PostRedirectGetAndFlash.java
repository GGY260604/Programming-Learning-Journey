package my.utm.notes.c05_forms_validation_prg;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * CHAPTER 05 - FILE 05: Post/Redirect/Get (PRG) Pattern & Flash Attributes
 * ============================================================================
 * CONCEPT:
 * - Returning an HTML view directly from POST causes duplicate form submissions
 *   if the user refreshes the browser (F5).
 * - PRG Pattern solves this:
 *   1. POST /c05/f05/new -> saves data, stores a one-time message via
 *      `redirectAttributes.addFlashAttribute("flashMessage", ...)`, and returns
 *      `"redirect:/c05/f05/detail/" + id` (HTTP 302).
 *   2. Browser follows redirect with GET /c05/f05/detail/{id}.
 *   3. Flash attribute survives exactly one redirect and is then cleared.
 *   4. Refreshing the detail page only re-runs the safe GET request.
 *
 * TRY IN BROWSER:
 * - Open PRG form: http://localhost:8080/c05/f05/new
 */
@Controller("c05F05Controller")
@RequestMapping("/c05/f05")
public class F05_PostRedirectGetAndFlash {

    private final AtomicLong idGenerator = new AtomicLong(100);

    @GetMapping("/new")
    public String showForm(Model model) {
        model.addAttribute("prgForm", new PrgSubmissionForm());
        return "c05_forms_validation_prg/F05_prg_form";
    }

    @PostMapping("/new")
    public String handlePost(
            @Valid @ModelAttribute("prgForm") PrgSubmissionForm form,
            BindingResult result,
            RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "c05_forms_validation_prg/F05_prg_form";
        }

        long createdId = idGenerator.incrementAndGet();
        // Flash attributes live in session just long enough for the next GET request
        redirectAttributes.addFlashAttribute("flashMessage",
                "Created ticket #" + createdId + " for " + form.getTitle() + " (via PRG!).");
        redirectAttributes.addFlashAttribute("createdTitle", form.getTitle());

        return "redirect:/c05/f05/detail/" + createdId;
    }

    @GetMapping("/detail/{id}")
    public String showDetail(@PathVariable("id") long id, Model model) {
        model.addAttribute("ticketId", id);
        return "c05_forms_validation_prg/F05_prg_detail";
    }

    public static class PrgSubmissionForm {
        @NotBlank(message = "Title is required")
        private String title;

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }
    }
}
