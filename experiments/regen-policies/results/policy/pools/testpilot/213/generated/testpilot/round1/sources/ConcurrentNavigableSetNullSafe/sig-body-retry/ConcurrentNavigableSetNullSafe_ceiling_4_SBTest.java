package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

public class ConcurrentNavigableSetNullSafe_ceiling_4_SBTest {

    @Test
    public void testCeiling() {
        // ----- Scenario 1: set contains a null element -----
        NavigableSet<String> backingSet1 = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> setWithNull = new ConcurrentNavigableSetNullSafe<>(backingSet1);

        // add elements (including null) via the null‑safe wrapper
        setWithNull.add(null);
        setWithNull.add("apple");
        setWithNull.add("banana");
        setWithNull.add("cherry");

        // ceiling(null) should return the null element itself
        assertNull("Ceiling of null should be null when null is present", setWithNull.ceiling(null));

        // ceiling of a value between "apple" and "banana" should be "banana"
        assertEquals("banana", setWithNull.ceiling("apricot"));

        // ceiling of a value greater than any element should be null
        assertNull("Ceiling of a value beyond the greatest element should be null", setWithNull.ceiling("zoo"));

        // ----- Scenario 2: set does NOT contain a null element -----
        NavigableSet<String> backingSet2 = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> setWithoutNull = new ConcurrentNavigableSetNullSafe<>(backingSet2);

        setWithoutNull.add("alpha");
        setWithoutNull.add("beta");

        // When null is not present, ceiling(null) should return null (as per current implementation)
        assertNull("Ceiling of null should be null when null is not present", setWithoutNull.ceiling(null));

        // Verify normal behavior still works
        assertEquals("beta", setWithoutNull.ceiling("aardvark"));
        assertNull(setWithoutNull.ceiling("zebra"));
    }
}
