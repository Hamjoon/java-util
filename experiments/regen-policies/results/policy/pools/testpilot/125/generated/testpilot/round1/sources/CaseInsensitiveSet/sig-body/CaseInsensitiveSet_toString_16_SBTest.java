package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SBTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("[]", set.toString());

        // Add elements with differing case
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, case‑insensitive

        // Verify that the duplicate was ignored
        assertEquals(2, set.size());

        // The toString() result should contain exactly the two distinct elements,
        // but the order depends on the underlying map implementation.
        String result = set.toString();

        // Accept either order: [Apple, banana] or [banana, Apple]
        assertTrue(
                result.matches("\\[(Apple, banana|banana, Apple)\\]"));
    }
}
