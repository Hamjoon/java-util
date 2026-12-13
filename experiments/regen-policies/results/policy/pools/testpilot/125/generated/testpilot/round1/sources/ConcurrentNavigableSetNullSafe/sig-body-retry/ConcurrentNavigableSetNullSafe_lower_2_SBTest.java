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

        // lower(null) → the wrapper treats the stored null as the greatest element,
        // therefore the element immediately lower than it is the greatest real element ("b")
        assertEquals("lower(null) should return the greatest element when null is treated as the highest value",
                "b", set.lower(null));

        // lower("a") → there is no element less than "a" (null is considered greater), so null is returned
        assertNull("lower(\"a\") should return null because there is no element less than \"a\"",
                set.lower("a"));

        // lower("b") → should return "a"
        assertEquals("lower(\"b\") should return the element immediately before it",
                "a", set.lower("b"));

        // lower of a value not present but greater than the greatest element should return the greatest element
        assertEquals("lower(\"c\") should return the greatest element less than \"c\"",
                "b", set.lower("c"));
    }
}
