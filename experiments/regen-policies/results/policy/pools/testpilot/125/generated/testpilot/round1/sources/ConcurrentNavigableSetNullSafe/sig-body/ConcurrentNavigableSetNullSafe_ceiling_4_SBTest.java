package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#ceiling(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_ceiling_4_SBTest {

    @Test
    public void testCeiling() {
        // ---------- Scenario 1: underlying set contains a masked null ----------
        ConcurrentNavigableSetNullSafe<String> setWithNull =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // add a null element (the wrapper masks it internally)
        setWithNull.add(null);
        setWithNull.add("a");
        setWithNull.add("b");

        // ceiling(null) should return the null element itself because it is present
        assertNull("Ceiling of null should be null when null is present", setWithNull.ceiling(null));

        // ceiling of an existing element returns that element
        assertEquals("Ceiling of \"a\" should be \"a\"", "a", setWithNull.ceiling("a"));

        // ceiling of a value greater than any element returns null
        assertNull("Ceiling of \"c\" should be null (no element >= \"c\")", setWithNull.ceiling("c"));

        // ---------- Scenario 2: underlying set does NOT contain a null ----------
        ConcurrentNavigableSetNullSafe<String> setWithoutNull =
                new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        setWithoutNull.add("a");
        setWithoutNull.add("b");

        // ceiling(null) should return the smallest element because null is not present
        assertEquals("Ceiling of null should be the smallest element when null is absent",
                "a", setWithoutNull.ceiling(null));

        // ceiling of an existing element returns that element
        assertEquals("Ceiling of \"b\" should be \"b\"", "b", setWithoutNull.ceiling("b"));

        // ceiling of a value greater than any element returns null
        assertNull("Ceiling of \"c\" should be null (no element >= \"c\")", setWithoutNull.ceiling("c"));
    }
}
