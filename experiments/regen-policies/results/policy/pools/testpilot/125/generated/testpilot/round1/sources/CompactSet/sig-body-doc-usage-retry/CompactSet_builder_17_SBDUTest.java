package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code CompactSet.builder()} API.
 */
public class CompactSet_builder_17_SBDUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Case‑insensitive, sorted CompactSet
        // -----------------------------------------------------------------
        CompactSet<String> caseInsensitiveSorted = CompactSet.<String>builder()
                .caseSensitive(false)   // ignore case for equality
                .sortedOrder()          // natural ordering
                .compactSize(70)        // custom transition threshold
                .build();

        // Adding strings that differ only by case should result in a single entry.
        // The implementation keeps the *last* inserted representation, so
        // after adding "Apple" then "apple" the stored value is "apple".
        caseInsensitiveSorted.add("Apple");
        caseInsensitiveSorted.add("apple");   // duplicate, different case
        caseInsensitiveSorted.add("Banana");

        assertEquals("Case‑insensitive set should contain 2 distinct elements", 2,
                caseInsensitiveSorted.size());

        // The iterator must return elements in natural (case‑insensitive) order.
        List<String> ciIterated = new ArrayList<>();
        for (String s : caseInsensitiveSorted) {
            ciIterated.add(s);
        }

        // The first element should compare less than the second, ignoring case.
        assertTrue("Elements must be sorted ignoring case",
                ciIterated.get(0).compareToIgnoreCase(ciIterated.get(1)) < 0);

        // Verify the expected sorted order (the retained representation is "apple").
        assertThat(ciIterated, Matchers.contains("apple", "Banana"));

        // -----------------------------------------------------------------
        // 2. Insertion‑ordered CompactSet
        // -----------------------------------------------------------------
        CompactSet<String> insertionOrdered = CompactSet.<String>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        insertionOrdered.add("first");
        insertionOrdered.add("second");
        insertionOrdered.add("third");

        List<String> insIterated = new ArrayList<>();
        for (String s : insertionOrdered) {
            insIterated.add(s);
        }

        // The iteration order must match the insertion order.
        assertEquals("Insertion order must be preserved",
                Arrays.asList("first", "second", "third"),
                insIterated);

        // -----------------------------------------------------------------
        // 3. Builder returns a fresh instance each time
        // -----------------------------------------------------------------
        CompactSet<String> setA = CompactSet.<String>builder().build();
        CompactSet<String> setB = CompactSet.<String>builder().build();

        setA.add("x");
        assertFalse("Two sets built separately must be independent",
                setB.contains("x"));
    }
}
