package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

public class CompactSet_toString_17_SBTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CompactSet<Integer> empty = new CompactSet<>();
        assertEquals("[]", empty.toString());

        // Non‑empty set – order is not guaranteed, so verify contents only
        CompactSet<String> set = new CompactSet<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");

        String result = set.toString();

        // Basic format check
        assertTrue("Result should start with '[' and end with ']'", result.startsWith("[") && result.endsWith("]"));

        // Extract the comma‑separated elements, ignoring order
        String inner = result.substring(1, result.length() - 1).trim();
        Set<String> actualElements = new HashSet<>();
        if (!inner.isEmpty()) {
            for (String token : inner.split(",\\s*")) {
                actualElements.add(token);
            }
        }

        Set<String> expectedElements = new HashSet<>(Arrays.asList("apple", "banana", "cherry"));
        assertEquals("Set contents should match expected elements", expectedElements, actualElements);
    }
}
