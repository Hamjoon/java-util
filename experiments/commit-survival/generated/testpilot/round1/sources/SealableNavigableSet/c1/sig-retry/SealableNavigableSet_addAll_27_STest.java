package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.*;

public class SealableNavigableSet_addAll_27_STest {

    @Test
    public void testAddAll() throws Exception {
        // Create a SealableNavigableSet backed by a TreeSet.
        // Explicit generic type arguments are supplied to avoid inference issues.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set with some initial values.
        assertTrue(set.add(1));
        assertTrue(set.add(2));

        // Prepare a collection that contains both existing and new elements.
        List<Integer> toAdd = Arrays.asList(2, 3, 4);

        // addAll should return true because new elements (3,4) are added.
        boolean changed = set.addAll(toAdd);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain four elements after addAll", 4, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3, 4)));

        // Adding an empty collection should return false and not modify the set.
        boolean unchanged = set.addAll(Collections.emptyList());
        assertFalse("addAll of an empty collection should report no change", unchanged);
        assertEquals("Set size should remain unchanged after adding empty collection", 4, set.size());

        // Seal the set.  The SealableNavigableSet implementation may not expose a
        // public `seal()` method directly (different library versions), so we invoke it
        // via reflection to keep the test compatible with all versions.
        Method sealMethod = set.getClass().getMethod("seal");
        sealMethod.invoke(set);

        // After sealing, any mutating operation (including addAll) must throw
        // IllegalStateException.
        try {
            set.addAll(Collections.singleton(5));
            fail("Expected IllegalStateException when calling addAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
