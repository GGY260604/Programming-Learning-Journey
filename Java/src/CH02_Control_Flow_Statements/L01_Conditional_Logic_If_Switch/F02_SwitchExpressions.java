// Package declaration mirroring our src/ directory structure
package CH02_Control_Flow_Statements.L01_Conditional_Logic_If_Switch;

/**
 * File Name: F02_SwitchExpressions.java
 * Class Name: F02_SwitchExpressions
 * Purpose: Demonstrates modern Java switch expressions using arrow syntax (->),
 * multi-label cases, and value-returning switch blocks.
 */
public class F02_SwitchExpressions {

    public static void main(String[] args) {
        System.out.println("=== 1. Modern Switch Expression with Arrow Syntax (->) ===");
        String dayOfWeek = "WEDNESDAY";

        // Modern switch does not require 'break' statements. No fall-through bugs!
        String scheduleType = switch (dayOfWeek) {
            case "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY" -> "Weekday: Office Work";
            case "FRIDAY" -> "Weekday: Casual Friday & Sprint Review";
            case "SATURDAY", "SUNDAY" -> "Weekend: Rest and Personal Projects";
            default -> throw new IllegalArgumentException("Invalid day: " + dayOfWeek);
        };

        System.out.println("Day: " + dayOfWeek + " -> " + scheduleType);

        System.out.println("\n=== 2. Switch Expression with Code Blocks (yield keyword) ===");
        int month = 4; // April
        int year = 2026;

        // When a switch case requires multi-line logic, use curly braces {} and the
        // 'yield' keyword to return a value.
        int daysInMonth = switch (month) {
            case 1, 3, 5, 7, 8, 10, 12 -> {
                System.out.println("Month has 31 days.");
                yield 31; // 'yield' returns the value from this case block
            }
            case 4, 6, 9, 11 -> {
                System.out.println("Month has 30 days.");
                yield 30;
            }
            case 2 -> {
                boolean isLeapYear = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0);
                int days = isLeapYear ? 29 : 28;
                System.out.println("February check. Leap year? " + isLeapYear);
                yield days;
            }
            default -> {
                System.out.println("Unknown month number.");
                yield 0;
            }
        };

        System.out.println("Total days in month " + month + " of year " + year + ": " + daysInMonth);
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. Traditional Switch vs. Modern Switch Expressions:
 * - Traditional switch statements act as *statements* (control flow chunks),
 * requiring explicit
 * `break` lines to stop accidental fall-throughs.
 * - Modern switch expressions act as *expressions* (they evaluate down to a
 * resulting value),
 * use clean `->` arrow syntax, automatically isolate scopes per case, and throw
 * compile-time
 * errors if exhaustive matching isn't covered (or a `default` case is omitted).
 * 
 * 2. The `yield` Keyword:
 * - When a switch branch requires a multi-statement code block `{ ... }`, the
 * standard `return`
 * keyword would exit the entire enclosing method. Instead, Java uses `yield`
 * specifically
 * to return a value out of the active switch branch.
 * 
 * 3. Why this matters for Spring & Modern Java:
 * - Modern Java features like switch expressions lead to cleaner, more
 * declarative code when handling
 * request routing, state machines, or parsing configuration parameters in
 * Spring backend services.
 * =============================================================================
 * ===
 */