package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@link CompactSet#toString()} implementation.
 */
public class CompactSet_toString_16_SBUTest {

    @Test
    public void testToString() {
        // 1. Empty CompactSet should produce "[]"
        CompactSet<String> emptySet = new CompactSet<>();
        assertEquals("[]", emptySet.toString());

        // 2. Non‑empty CompactSet should produce the same string as a regular HashSet
        CompactSet<String> compactSet = new CompactSet<>();
        compactSet.add("apple");
        compactSet.add("banana");
        compactSet.add("cherry");

        // Build a regular HashSet with the same elements.
        Set<String> referenceSet = new HashSet<>();
        referenceSet.add("apple");
        referenceSet.add("banana");
        referenceSet.add("cherry");

        // The string representations should be identical because CompactSet delegates to
        // map.keySet().toString(), which uses the same iteration order as HashSet's keySet().
        assertEquals(referenceSet.toString(), compactSet.toString());

        // 3. Verify that the string contains all elements (order‑agnostic check)
        String result = compactSet.toString();
        assertTrue("Result should start with '['", result.startsWith("["));
        assertTrue("Result should end with ']'", result.endsWith("]"));
        for (String element : referenceSet) {
            assertTrue("Result should contain element: " + element, result.contains(element));
        }
    }
}
