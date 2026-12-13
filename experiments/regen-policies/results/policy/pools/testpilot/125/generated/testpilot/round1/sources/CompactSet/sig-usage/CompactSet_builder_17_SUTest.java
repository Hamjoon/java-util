package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class CompactSet_builder_17_SUTest {

    @Test
    public void testBuilder() {
        // Builder with case‑insensitive, sorted order and a custom compact size
        CompactSet<String> sortedSet = CompactSet.<String>builder()
                .caseSensitive(false)
                .sortedOrder()
                .compactSize(70)
                .build();

        // Adding elements – "Apple" should be considered the same as "apple"
        assertTrue(sortedSet.add("Banana"));
        assertTrue(sortedSet.add("apple"));
        // duplicate (different case) – should not increase size
        assertFalse(sortedSet.add("Apple"));
        assertEquals(2, sortedSet.size());

        // Verify iteration order is case‑insensitive sorted (apple, Banana)
        Iterator<String> it = sortedSet.iterator();
        assertEquals("apple", it.next());
        assertEquals("Banana", it.next());
        assertFalse(it.hasNext());

        // Builder with insertion order
        CompactSet<String> insertionSet = CompactSet.<String>builder()
                .insertionOrder()
                .build();

        assertTrue(insertionSet.add("first"));
        assertTrue(insertionSet.add("second"));
        assertTrue(insertionSet.add("third"));
        assertEquals(3, insertionSet.size());

        // Verify iteration respects insertion order
        Iterator<String> it2 = insertionSet.iterator();
        assertEquals("first", it2.next());
        assertEquals("second", it2.next());
        assertEquals("third", it2.next());
        assertFalse(it2.hasNext());
    }
}
