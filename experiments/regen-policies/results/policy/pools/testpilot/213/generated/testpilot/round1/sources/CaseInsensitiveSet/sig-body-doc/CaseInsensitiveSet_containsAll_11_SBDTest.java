package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#containsAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_containsAll_11_SBDTest {

    @Test
    public void testContainsAll() {
        // Prepare a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");

        // 1. Collection with same elements but different case → should be true
        List<String> sameElementsDifferentCase = Arrays.asList("hello", "WORLD");
        assertTrue("Set should contain all elements irrespective of case", set.containsAll(sameElementsDifferentCase));

        // 2. Collection that includes an element not present in the set → should be false
        List<String> containsMissingElement = Arrays.asList("hello", "world", "extra");
        assertFalse("Set should not contain a missing element", set.containsAll(containsMissingElement));

        // 3. Null collection should trigger NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when collection is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
