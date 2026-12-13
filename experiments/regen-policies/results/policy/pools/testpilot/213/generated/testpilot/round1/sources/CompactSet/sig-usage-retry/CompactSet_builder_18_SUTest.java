package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code CompactSet.builder()} fluent API.
 *
 * The test verifies that the builder correctly configures:
 * <ul>
 *   <li>case‑insensitivity</li>
 *   <li>sorted iteration order</li>
 *   <li>insertion order</li>
 *   <li>the compact size threshold (exercise the builder, not the internal threshold logic)</li>
 * </ul>
 */
public class CompactSet_builder_18_SUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Build a case‑insensitive, sorted CompactSet with a custom compactSize
        // -----------------------------------------------------------------
        CompactSet<String> ciSorted = CompactSet.<String>builder()
                .caseSensitive(false)   // ignore case when comparing elements
                .sortedOrder()          // natural sorted iteration order
                .compactSize(5)         // custom transition threshold (just exercised)
                .build();

        // Add elements that differ only by case
        ciSorted.add("b");
        ciSorted.add("A");
        ciSorted.add("c");
        ciSorted.add("a");   // duplicate of "A" when case‑insensitive

        // Because the set is case‑insensitive, "A" and "a" are considered equal
        assertEquals("Case‑insensitive set should contain 3 distinct elements", 3, ciSorted.size());

        // The iteration order must be sorted (ignoring case)
        List<String> ciSortedIter = new ArrayList<>();
        for (String s : ciSorted) {
            ciSortedIter.add(s);
        }
        // The set keeps the first inserted representation of a duplicate,
        // therefore the expected order contains "A" (the first inserted) rather than "a".
        assertEquals("Sorted order (case‑insensitive) is incorrect",
                Arrays.asList("A", "b", "c"),
                ciSortedIter);

        // -----------------------------------------------------------------
        // 2. Build an insertion‑ordered CompactSet (default case‑sensitive)
        // -----------------------------------------------------------------
        CompactSet<String> insertion = CompactSet.<String>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        insertion.add("b");
        insertion.add("a");
        insertion.add("c");

        // Verify insertion order is preserved
        List<String> insertionIter = new ArrayList<>();
        for (String s : insertion) {
            insertionIter.add(s);
        }
        assertEquals("Insertion order is not preserved",
                Arrays.asList("b", "a", "c"),
                insertionIter);

        // Default case‑sensitivity: "A" and "a" are distinct
        insertion.add("A");
        assertTrue("Set should contain lower‑case 'a'", insertion.contains("a"));
        assertTrue("Set should contain upper‑case 'A'", insertion.contains("A"));
        assertEquals("Size should reflect distinct case‑sensitive entries", 4, insertion.size());
    }
}
