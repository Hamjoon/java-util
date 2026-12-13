package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet(int)} method of {@link CompactSet}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactSet_getNewSet_9_STest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create an instance of CompactSet (the generic type is irrelevant for the test)
        CompactSet<Integer> compactSet = new CompactSet<>();

        // Obtain the protected method via reflection
        Method getNewSetMethod = CompactSet.class.getDeclaredMethod("getNewSet", int.class);
        getNewSetMethod.setAccessible(true);

        // Invoke the method with a typical size (e.g., 5)
        @SuppressWarnings("unchecked")
        Set<Integer> resultSet = (Set<Integer>) getNewSetMethod.invoke(compactSet, 5);

        // Basic sanity checks
        assertNotNull("The returned set should not be null", resultSet);
        assertTrue("The returned set should be initially empty", resultSet.isEmpty());

        // Verify that the set is mutable – we can add an element and see the size change
        resultSet.add(42);
        assertEquals("After adding one element the set size should be 1", 1, resultSet.size());
        assertTrue("The set should contain the element we added", resultSet.contains(42));

        // Invoke the method with size 0 to ensure it still returns a usable Set
        @SuppressWarnings("unchecked")
        Set<Integer> zeroSizeSet = (Set<Integer>) getNewSetMethod.invoke(compactSet, 0);
        assertNotNull("The set returned for size 0 should not be null", zeroSizeSet);
        assertTrue("The set returned for size 0 should be initially empty", zeroSizeSet.isEmpty());

        // The zero‑size set should also be mutable
        zeroSizeSet.add(7);
        assertEquals("After adding one element the zero‑size set size should be 1", 1, zeroSizeSet.size());
        assertTrue("The zero‑size set should contain the element we added", zeroSizeSet.contains(7));
    }
}
