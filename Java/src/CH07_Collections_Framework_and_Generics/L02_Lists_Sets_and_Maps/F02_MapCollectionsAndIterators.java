// Package declaration mirroring our src/ directory structure
package CH07_Collections_Framework_and_Generics.L02_Lists_Sets_and_Maps;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * File Name: F02_MapCollectionsAndIterators.java
 * Class Name: F02_MapCollectionsAndIterators
 * Purpose: Demonstrates Map key-value collections (HashMap vs TreeMap),
 * map traversal patterns, and entry set iteration.
 */
public class F02_MapCollectionsAndIterators {

    public static void main(String[] args) {
        System.out.println("=== 1. HashMap Operations (Key-Value Pairs) ===");
        // Maps store key-value associations. Keys must be unique; values can be
        // duplicated.
        Map<String, String> countryCapitals = new HashMap<>();

        countryCapitals.put("USA", "Washington, D.C.");
        countryCapitals.put("Japan", "Tokyo");
        countryCapitals.put("Germany", "Berlin");
        countryCapitals.put("USA", "Washington D.C."); // Overwrites the previous USA value

        System.out.println("Capital of Japan: " + countryCapitals.get("Japan"));
        System.out.println("Contains key 'Germany'? " + countryCapitals.containsKey("Germany"));

        System.out.println("\n=== 2. Traversing a Map via Entry Set ===");
        // Iterating through key-value pairs using enhanced for-loop over entrySet()
        for (Map.Entry<String, String> entry : countryCapitals.entrySet()) {
            System.out.println("Country: " + entry.getKey() + " | Capital: " + entry.getValue());
        }

        System.out.println("\n=== 3. TreeMap (Sorted Keys) ===");
        // TreeMap sorts entries automatically based on the natural ordering of keys
        Map<String, Integer> stockPrices = new TreeMap<>();
        stockPrices.put("GOOGL", 1750);
        stockPrices.put("AAPL", 185);
        stockPrices.put("AMZN", 1450);
        stockPrices.put("MSFT", 420);

        System.out.println("Stock Prices sorted alphabetically by ticker symbol:");
        for (String ticker : stockPrices.keySet()) {
            System.out.println(ticker + ": $" + stockPrices.get(ticker));
        }
    }
}

/*
 * =============================================================================
 * ===
 * IMPORTANT THEORY & SYNTAX NOTES:
 * =============================================================================
 * ===
 * 1. HashMap vs. TreeMap:
 * - `HashMap`: Unordered map backed by a hash table. Provides $O(1)$ constant
 * time performance
 * for get and put operations on average. Allows one null key and multiple null
 * values.
 * - `TreeMap`: Sorted map backed by a Red-Black tree structure. Maintains keys
 * in sorted order
 * with $O(\log N)$ performance.
 * 
 * 2. Iterating Collections:
 * - Modern Java favors enhanced for-loops over `.entrySet()` or `.keySet()` for
 * clean readability
 * when processing maps.
 * 
 * 3. Why this matters for Spring Framework:
 * - Maps are used everywhere in Spring—from application property resolution
 * (`@Value`, `Map<String, String>`)
 * and caching layers to routing request parameters and managing bean scopes.
 * =============================================================================
 * ===
 */