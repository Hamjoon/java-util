package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#ceiling(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_ceiling_4_SBTest {

    @Test
    public void testCeiling() {
        // ----- Scenario 1: set contains a null element -----
        NavigableSet<String> backingSet1 = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> setWithNull = new ConcurrentNavigableSetNullSafe<>(backingSet1);
        setWithNull.add(null);
        setWithNull.add("b");

        // ceiling(null) should return the null element itself (the smallest element >= null)
        assertNull("Ceiling of null should be null when null is present in the set",
                setWithNull.ceiling(null));

        // ceiling("a") should return "b" because "a" is not present and the next higher element is "b"
        assertEquals("Ceiling of \"a\" should be \"b\"",
                "b", setWithNull.ceiling("a"));

        // ceiling("z") should be null because there is no element >= "z"
        assertNull("Ceiling of \"z\" should be null when no higher element exists",
                setWithNull.ceiling("z"));

        // ----- Scenario 2: set does NOT contain a null element -----
        NavigableSet<String> backingSet2 = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> setWithoutNull = new ConcurrentNavigableSetNullSafe<>(backingSet2);
        setWithoutNull.add("a");
        setWithoutNull.add("c");

        // When null is absent, the implementation returns null for ceiling(null)
        // (it does not treat null as less than any non‑null element).
        assertNull("Ceiling of null should be null when null is absent",
                setWithoutNull.ceiling(null));

        // ceiling("b") should return "c"
        assertEquals("Ceiling of \"b\" should be \"c\"",
                "c", setWithoutNull.ceiling("b"));

        // ceiling("c") should return "c" (exact match)
        assertEquals("Ceiling of \"c\" should be \"c\"",
                "c", setWithoutNull.ceiling("c"));

        // ceiling("d") should be null (no element >= "d")
        assertNull("Ceiling of \"d\" should be null when no higher element exists",
                setWithoutNull.ceiling("d"));
    }
}
