package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#lower(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_lower_2_SBTest {

    @Test
    public void testLower() {
        // Create a null‑safe navigable set backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set – the wrapper should accept null safely
        set.add(null);
        set.add("a");
        set.add("b");

        // lower(null) → there is no element less than the sentinel representing null
        assertNull("lower(null) should be null when null is the smallest element", set.lower(null));

        // lower("a") → the greatest element less than "a" is the stored null element,
        // which is unmasked back to null
        assertNull("lower(\"a\") should return the stored null element (unmasked to null)", set.lower("a"));

        // lower("b") → should return "a"
        assertEquals("lower(\"b\") should return the element immediately before it", "a", set.lower("b"));

        // lower of a value not present but greater than the greatest element should return the greatest element
        assertEquals("lower(\"c\") should return the greatest element less than \"c\"", "b", set.lower("c"));

        // lower of the smallest non‑null element ("a") when null is present should still be null
        assertNull("lower(\"a\") with null present should still be null", set.lower("a"));
    }
}
