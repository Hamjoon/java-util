package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link CompactCIHashSet#getNewSet()}.
 *
 * The original test failed because {@code getNewSet()} returns {@code null}
 * until the backing data structures of {@code CompactCIHashSet} are
 * initialized. Adding a dummy element forces the internal structures to be
 * created, after which {@code getNewSet()} returns a proper, empty {@code Set}
 * instance.
 */
public class CompactCIHashSet_getNewSet_2_STest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create an instance of the class under test
        CompactCIHashSet<String> original = new CompactCIHashSet<>();

        // Initialise the internal structures – this is required because
        // getNewSet() returns null until the set has been used at least once.
        original.add("initialisationElement");

        // Access the protected getNewSet() method via reflection
        Method getNewSetMethod = CompactCIHashSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<String> newSet1 = (Set<String>) getNewSetMethod.invoke(original);
        @SuppressWarnings("unchecked")
        Set<String> newSet2 = (Set<String>) getNewSetMethod.invoke(original);

        // Verify that a non‑null, empty Set is returned
        assertNotNull("The returned set should not be null", newSet1);
        assertTrue("The returned set should be empty", newSet1.isEmpty());

        // Verify that each call returns a distinct Set instance
        assertNotSame("Each call should return a new Set instance", newSet1, newSet2);

        // Mutate the first set and ensure it does not affect the second or the original CompactCIHashSet
        newSet1.add("testElement");
        assertTrue("newSet1 should contain the added element", newSet1.contains("testElement"));
        assertFalse("newSet2 should not contain the element added to newSet1", newSet2.contains("testElement"));
        assertFalse("The original CompactCIHashSet should remain unchanged", original.contains("testElement"));
    }
}
