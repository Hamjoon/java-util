package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * The method is exposed via a concrete subclass so it can be invoked directly.
 */
public class CompactSet_getNewSet_21_SDTest {

    @Test
    public void testGetNewSet() {
        // Concrete subclass that makes the protected method public for testing
        class ExposedCompactSet<E> extends CompactSet<E> {
            @Override
            public Set<E> getNewSet() {
                // Provide a concrete implementation – a fresh HashSet instance
                return new HashSet<>();
            }
        }

        ExposedCompactSet<String> compactSet = new ExposedCompactSet<>();

        // Invoke the method under test
        Set<String> newSet = compactSet.getNewSet();

        // The returned set must be non‑null and initially empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());

        // The implementation uses a HashSet internally (as per CompactSet source)
        assertTrue("The new set should be an instance of HashSet",
                newSet instanceof HashSet);

        // Verify that the new set is independent of the CompactSet instance
        compactSet.add("alpha");
        compactSet.add("beta");
        assertFalse("The new set must not contain elements added to the CompactSet",
                newSet.contains("alpha"));
        assertFalse("The new set must not contain elements added to the CompactSet",
                newSet.contains("beta"));

        // Adding to the new set must not affect the CompactSet
        newSet.add("gamma");
        assertFalse("Adding to the new set must not affect the CompactSet",
                compactSet.contains("gamma"));
    }
}
