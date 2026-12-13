package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code CompactSet.builder()} method and the resulting {@link CompactSet}
 * configurations (case‑sensitivity, ordering, and compact size).
 */
public class CompactSet_builder_18_SBDUTest {

    @Test
    public void testBuilder() {
        // --------------------------------------------------------------------
        // 1️⃣  Build a case‑insensitive, sorted CompactSet and verify its behavior
        // --------------------------------------------------------------------
        CompactSet<String> sorted = CompactSet.<String>builder()
                .caseSensitive(false)   // ignore case when comparing elements
                .sortedOrder()          // natural (alphabetical) order
                .compactSize(5)          // custom compact threshold (not directly observable)
                .build();

        // Add elements – note that "A" and "a" are considered equal
        sorted.add("b");
        sorted.add("A");
        sorted.add("c");
        sorted.add("a");   // duplicate of "A" under case‑insensitive comparison

        // Size should be 3 (b, A/a, c)
        assertEquals("Sorted set should contain three distinct elements", 3, sorted.size());

        // The iteration order must be alphabetical, case‑insensitively
        assertThat("Sorted set iteration order is incorrect",
                sorted, Matchers.contains("A", "b", "c"));

        // --------------------------------------------------------------------
        // 2️⃣  Build an insertion‑ordered CompactSet and verify its behavior
        // --------------------------------------------------------------------
        CompactSet<String> ordered = CompactSet.<String>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        ordered.add("first");
        ordered.add("second");
        ordered.add("third");

        // Size should be 3
        assertEquals("Ordered set should contain three elements", 3, ordered.size());

        // The iteration order must match the insertion order
        assertThat("Ordered set iteration order is incorrect",
                ordered, Matchers.contains("first", "second", "third"));
    }
}
