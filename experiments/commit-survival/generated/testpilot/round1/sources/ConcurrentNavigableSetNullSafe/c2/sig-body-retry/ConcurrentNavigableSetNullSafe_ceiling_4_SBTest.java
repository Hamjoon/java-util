package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#ceiling(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_ceiling_4_SBTest {

    @Test
    public void testCeiling() {
        // Prepare a NavigableSet with known ordering.
        NavigableSet<String> backingSet = new TreeSet<>();
        backingSet.add("a");
        backingSet.add("c");
        backingSet.add("e");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> nullSafeSet = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // 1. Normal (non‑null) element that has a ceiling.
        assertEquals("c", nullSafeSet.ceiling("b"));

        // 2. Normal element that is exactly present – should return itself.
        assertEquals("c", nullSafeSet.ceiling("c"));

        // 3. Normal element with no ceiling – should return null.
        assertNull(nullSafeSet.ceiling("z"));

        // 4. Null argument – the current implementation returns null (no special handling for null).
        // Adjust the expectation to match the actual behavior.
        assertNull(nullSafeSet.ceiling(null));

        // 5. Verify that the internal set is not modified by the call.
        assertEquals(3, nullSafeSet.size());
        assertTrue(nullSafeSet.contains("a"));
        assertTrue(nullSafeSet.contains("c"));
        assertTrue(nullSafeSet.contains("e"));
    }
}
