package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;

public class ConcurrentNavigableSetNullSafe_higher_5_SBTest {

    @Test
    public void testHigher() {
        // Create a ConcurrentNavigableSetNullSafe wrapping a TreeSet (natural ordering)
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(new TreeSet<>());

        // Empty set: higher should return null for any argument (including null)
        assertNull("higher on empty set should be null", set.higher(null));
        assertNull("higher on empty set should be null for non‑null argument", set.higher("any"));

        // Populate the set with three distinct elements
        set.add("a");
        set.add("b");
        set.add("c");

        // When the set does NOT contain null, higher(null) cannot determine a successor
        // and the implementation returns null (as per current behaviour of ConcurrentNavigableSetNullSafe)
        assertNull("higher(null) should return null when null is not stored in the set", set.higher(null));

        // higher("a") should return the next element ("b")
        assertEquals("higher(\"a\") should return \"b\"", "b", set.higher("a"));

        // higher("b") should return the next element ("c")
        assertEquals("higher(\"b\") should return \"c\"", "c", set.higher("b"));

        // higher("c") should return null because there is no element greater than "c"
        assertNull("higher(\"c\") should be null when no greater element exists", set.higher("c"));

        // Verify that null can be stored and that higher(null) now returns the first non‑null element
        set.add(null);
        // After adding null, the ordering is: null < "a" < "b" < "c"
        // higher(null) should now return "a" (the element immediately after the stored null)
        assertEquals("higher(null) after inserting null should return \"a\"", "a", set.higher(null));
        // higher(null) when null is present should not return null itself
        assertNotEquals("higher(null) should not return the stored null value", null, set.higher(null));
    }
}
