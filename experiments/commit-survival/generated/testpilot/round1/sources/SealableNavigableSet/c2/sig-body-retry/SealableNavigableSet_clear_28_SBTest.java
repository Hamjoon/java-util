package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.TreeSet;

/**
 * Tests for {@link SealableNavigableSet#clear()}.
 */
public class SealableNavigableSet_clear_28_SBTest {

    @Test
    public void testClear() throws Exception {
        // Create a SealableNavigableSet backed by a TreeSet (raw type to avoid generic inference issues)
        @SuppressWarnings("unchecked")
        SealableNavigableSet set = new SealableNavigableSet(new TreeSet<Integer>());

        // Populate the set
        set.add(1);
        set.add(2);
        set.add(3);
        assertFalse("Set should not be empty before clear()", set.isEmpty());

        // Clear when the set is NOT sealed – should succeed
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());

        // Add elements again
        set.add(4);
        set.add(5);
        assertEquals("Set should contain 2 elements", 2, set.size());

        // Seal the set – after this any mutating operation must fail
        // Use reflection so the test compiles even if the concrete stub does not expose the method directly.
        Method sealMethod = set.getClass().getMethod("seal");
        sealMethod.invoke(set);

        // Attempt to clear a sealed set – expect IllegalStateException
        try {
            set.clear();
            fail("Expected IllegalStateException when clearing a sealed set");
        } catch (IllegalStateException expected) {
            // Expected path – the set is sealed
        }
    }
}
