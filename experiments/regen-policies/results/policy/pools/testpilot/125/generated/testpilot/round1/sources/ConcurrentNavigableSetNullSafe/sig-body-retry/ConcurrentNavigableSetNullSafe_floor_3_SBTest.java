package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#floor(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_floor_3_SBTest {

    @Test
    public void testFloor() {
        // Create a backing TreeSet (natural ordering) and wrap it.
        NavigableSet<String> backing = new TreeSet<>();
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backing);

        // Populate the set with a null element and a few strings.
        set.add(null);
        set.add("a");
        set.add("b");

        // 1. floor(null) should return null because the set contains a null element.
        assertNull("floor(null) should be null when null is present", set.floor(null));

        // 2. floor of an existing element returns the element itself.
        assertEquals("floor(\"a\") should be \"a\"", "a", set.floor("a"));
        assertEquals("floor(\"b\") should be \"b\"", "b", set.floor("b"));

        // 3. floor of a value greater than the greatest element returns the greatest element.
        assertEquals("floor(\"c\") should be \"b\"", "b", set.floor("c"));

        // 4. floor of a value less than the smallest non‑null element returns null
        //    (null is considered less than any non‑null, but we already have a null element,
        //    so the greatest element ≤ \"0\" is null, which is unmasked to null).
        assertNull("floor(\"0\") should be null (no element ≤ \"0\")", set.floor("0"));

        // 5. Remove the null element and verify floor(null) now returns the greatest element
        //    because the implementation treats a null argument as greater than any non‑null
        //    element when null is not present in the set.
        set.remove(null);
        assertEquals("floor(null) should be the greatest element when null is absent", "b", set.floor(null));

        // 6. After removing null, floor of a value less than the smallest element should still be null.
        assertNull("floor(\"0\") should still be null after null removal", set.floor("0"));
    }
}
