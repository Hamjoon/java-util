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

        // 2. Non‑empty CompactSet should contain the same elements as a regular HashSet,
        //    but the order is not guaranteed, so we compare the contents rather than the raw string.
        CompactSet<String> compactSet = new CompactSet<>();
        compactSet.add("apple");
        compactSet.add("banana");
        compactSet.add("cherry");

        // Build a regular HashSet with the same elements.
        Set<String> referenceSet = new HashSet<>();
        referenceSet.add("apple");
        referenceSet.add("banana");
        referenceSet.add("cherry");

        // Verify that the string representation contains exactly the same elements,
        // ignoring order.
        String compactString = compactSet.toString();
        // Strip the surrounding brackets and split on ", "
        String inner = compactString.substring(1, compactString.length() - 1).trim();
        Set<String> elementsInString = new HashSet<>();
        if (!inner.isEmpty()) {
            for (String token : inner.split(",\\s*")) {
                elementsInString.add(token);
            }
        }
        assertEquals("String representation should contain exactly the set elements",
                     referenceSet, elementsInString);

        // 3. Verify that the string contains all elements (order‑agnostic check)
        assertTrue("Result should start with '['", compactString.startsWith("["));
        assertTrue("Result should end with ']'", compactString.endsWith("]"));
        for (String element : referenceSet) {
            assertTrue("Result should contain element: " + element, compactString.contains(element));
        }
    }
}
