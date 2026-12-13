package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#containsAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_containsAll_11_SDTest {

    @Test
    public void testContainsAll() {
        // Prepare a case‑insensitive set with mixed content
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");
        set.add(42);               // non‑String element
        set.add(null);             // null element (allowed by the set)

        // 1. All strings match case‑insensitively
        List<String> matchingStrings = Arrays.asList("hello", "WORLD");
        assertTrue("Set should contain all matching strings (case‑insensitive)",
                set.containsAll(matchingStrings));

        // 2. A collection that contains a non‑present element should fail
        List<String> nonMatchingStrings = Arrays.asList("hello", "Java");
        assertFalse("Set should not contain all elements when one is missing",
                set.containsAll(nonMatchingStrings));

        // 3. Verify that non‑String elements are compared using normal equality
        List<Object> mixed = Arrays.asList("HELLO", 42);
        assertTrue("Set should contain the integer 42 and the string 'HELLO' case‑insensitively",
                set.containsAll(mixed));

        // 4. Null collection must cause NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
