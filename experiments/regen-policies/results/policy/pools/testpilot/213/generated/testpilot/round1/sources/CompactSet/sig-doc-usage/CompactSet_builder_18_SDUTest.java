package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code CompactSet.builder()} API.
 */
public class CompactSet_builder_18_SDUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Build a case‑insensitive, sorted CompactSet and verify its behaviour
        // -----------------------------------------------------------------
        CompactSet<String> ciSorted = CompactSet.<String>builder()
                .caseSensitive(false)   // ignore case for String elements
                .sortedOrder()          // natural (case‑insensitive) ordering
                .compactSize(5)         // arbitrary compact size
                .build();

        // add elements in a non‑sorted order, including a case‑duplicate
        ciSorted.add("b");
        ciSorted.add("A");
        ciSorted.add("c");
        ciSorted.add("a"); // duplicate of "A" when case‑insensitive

        // size must reflect that "A" and "a" are the same element
        assertEquals("Case‑insensitive set should treat \"A\" and \"a\" as one element", 3, ciSorted.size());

        // both forms must be reported as present
        assertTrue(ciSorted.contains("A"));
        assertTrue(ciSorted.contains("a"));

        // iteration order must be sorted (case‑insensitive)
        List<String> ciIterated = new ArrayList<>();
        for (String s : ciSorted) {
            ciIterated.add(s);
        }
        // The first inserted representation ("A") should be kept, then "b", then "c"
        List<String> ciExpected = Arrays.asList("A", "b", "c");
        assertEquals("Elements should be iterated in sorted order", ciExpected, ciIterated);

        // -----------------------------------------------------------------
        // 2. Build an insertion‑ordered CompactSet and verify its behaviour
        // -----------------------------------------------------------------
        CompactSet<String> insertion = CompactSet.<String>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        insertion.add("first");
        insertion.add("second");
        insertion.add("third");

        List<String> insIterated = new ArrayList<>();
        for (String s : insertion) {
            insIterated.add(s);
        }
        List<String> insExpected = Arrays.asList("first", "second", "third");
        assertEquals("Elements should be iterated in insertion order", insExpected, insIterated);
    }
}
