package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Tests for the CompactSet builder API.
 */
public class CompactSet_builder_17_SDUTest {

    @Test
    public void testBuilder() {
        // -----------------------------------------------------------------
        // 1. Case‑insensitive, sorted CompactSet
        // -----------------------------------------------------------------
        CompactSet<String> ciSorted = CompactSet.<String>builder()
                .caseSensitive(false)   // ignore case when comparing elements
                .sortedOrder()          // natural (sorted) ordering
                .compactSize(70)        // custom compact threshold (not verified here)
                .build();

        assertNotNull("Builder should produce a non‑null CompactSet", ciSorted);

        // Adding two strings that differ only by case should result in a single entry
        ciSorted.add("Apple");
        ciSorted.add("apple");
        assertEquals("Case‑insensitive set should contain only one element", 1, ciSorted.size());
        assertTrue("Set should contain the element added (case‑insensitive)", ciSorted.contains("Apple"));
        assertTrue("Set should contain the element added (case‑insensitive)", ciSorted.contains("apple"));

        // -----------------------------------------------------------------
        // 2. Insertion‑ordered CompactSet
        // -----------------------------------------------------------------
        CompactSet<String> insertion = CompactSet.<String>builder()
                .insertionOrder()   // preserve insertion order
                .build();

        assertNotNull("Builder should produce a non‑null CompactSet", insertion);

        // Add elements in a known order
        insertion.add("first");
        insertion.add("second");
        insertion.add("third");

        // Verify iteration follows insertion order
        Iterator<String> it = insertion.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        assertFalse("No more elements should be present", it.hasNext());
    }
}
