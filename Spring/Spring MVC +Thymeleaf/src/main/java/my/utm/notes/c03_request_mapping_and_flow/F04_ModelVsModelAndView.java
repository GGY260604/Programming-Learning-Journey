package my.utm.notes.c03_request_mapping_and_flow;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

/**
 * CHAPTER 03 - FILE 04: Returning Model + String vs. ModelAndView
 * ============================================================================
 * CONCEPT:
 * Two equivalent ways for a @Controller method to pass data and choose a view:
 * 1. Modern / Idiomatic Style: accept `Model` as a parameter, add attributes,
 *    and `return "logical/view/name"` as a `String`.
 * 2. Classic Style: instantiate and `return new ModelAndView("logical/view/name")`
 *    which bundles both the view name and model map into one return object.
 *
 * REQUEST FLOW:
 * - GET /c03/f04/model -> populates Model, returns String view name
 * - GET /c03/f04/mav   -> populates ModelAndView, returns ModelAndView object
 * Both resolve to templates/c03_request_mapping_and_flow/F04_model_vs_mav.html.
 *
 * TRY IN BROWSER:
 * - String + Model: http://localhost:8080/c03/f04/model
 * - ModelAndView:   http://localhost:8080/c03/f04/mav
 */
@Controller("c03F04Controller")
@RequestMapping("/c03/f04")
public class F04_ModelVsModelAndView {

    @GetMapping("/model")
    public String usingModelParameter(Model model) {
        model.addAttribute("approach", "String return + Model parameter");
        model.addAttribute("explanation", "Spring injects an empty Model; the method returns the logical view name.");
        return "c03_request_mapping_and_flow/F04_model_vs_mav";
    }

    @GetMapping("/mav")
    public ModelAndView usingModelAndView() {
        ModelAndView mav = new ModelAndView("c03_request_mapping_and_flow/F04_model_vs_mav");
        mav.addObject("approach", "ModelAndView return object");
        mav.addObject("explanation", "Controller constructs ModelAndView with both the view name and model attributes.");
        return mav;
    }
}
