package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactSet_getNewSet_8_STest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create a concrete instance of CompactSet (it is not abstract in the library)
        CompactSet<String> compactSet = new CompactSet<String>() {};

        // Obtain the protected method via reflection
        Method getNewSetMethod = CompactSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);

        // Invoke the method twice to obtain two distinct Set instances
        @SuppressWarnings("unchecked")
        Set<String> firstSet = (Set<String>) getNewSetMethod.invoke(compactSet);
        @SuppressWarnings("unchecked")
        Set<String> secondSet = (Set<String>) getNewSetMethod.invoke(compactSet);

        // Both sets must be non‑null and initially empty
        assertNotNull("First set should not be null", firstSet);
        assertNotNull("Second set should not be null", secondSet);
        assertTrue("First set should be empty", firstSet.isEmpty());
        assertTrue("Second set should be empty", secondSet.isEmpty());

        // The two sets must be different objects (a new set each call)
        assertNotSame("Each call to getNewSet should return a new Set instance", firstSet, secondSet);

        // The returned Set must be mutable – adding an element should succeed
        firstSet.add("element");
        assertEquals("First set should contain exactly one element after add", 1, firstSet.size());
        assertTrue("First set should contain the added element", firstSet.contains("element"));

        // Ensure the second set is still empty, proving independence
        assertTrue("Second set must remain empty after mutating the first set", secondSet.isEmpty());
    }
}
