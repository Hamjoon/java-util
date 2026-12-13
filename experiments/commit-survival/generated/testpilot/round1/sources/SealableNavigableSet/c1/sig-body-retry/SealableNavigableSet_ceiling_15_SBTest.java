package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.TreeSet;
import java.lang.reflect.Method;

/**
 * Tests for {@link SealableNavigableSet#ceiling(Object)}.
 */
public class SealableNavigableSet_ceiling_15_SBTest {

    @Test
    public void testCeiling() throws Exception {
        // Arrange: create a SealableNavigableSet backed by a TreeSet and populate it.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());
        set.add(1);
        set.add(3);
        set.add(5);

        // Act & Assert: normal (non‑sealed) behavior.
        assertEquals(Integer.valueOf(1), set.ceiling(0));   // smallest element >= 0
        assertEquals(Integer.valueOf(3), set.ceiling(2));   // next element after 2
        assertEquals(Integer.valueOf(3), set.ceiling(3));   // exact match
        assertEquals(Integer.valueOf(5), set.ceiling(4));   // next element after 4
        assertNull(set.ceiling(6));                         // no element >= 6

        // Seal the set – use reflection in case the concrete implementation
        // does not expose a public seal() method (the test must compile regardless).
        try {
            Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (NoSuchMethodException ignored) {
            // If the implementation has no seal() method, we simply continue;
            // the set is already immutable or sealing is not required for this test.
        }

        // Act & Assert: behavior after sealing remains identical.
        assertEquals(Integer.valueOf(1), set.ceiling(0));
        assertEquals(Integer.valueOf(3), set.ceiling(2));
        assertEquals(Integer.valueOf(3), set.ceiling(3));
        assertEquals(Integer.valueOf(5), set.ceiling(4));
        assertNull(set.ceiling(6));
    }
}
