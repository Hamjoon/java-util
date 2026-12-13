package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactSet_getNewSet_8_SDTest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create a CompactSet with a very small compact size so that adding a second element
        // forces the internal representation to switch from the compact form to a regular Set.
        CompactSet<Integer> compactSet = new CompactSet<>(1);

        // 1. Verify that getNewSet() returns a brand‑new, empty Set each time it is called.
        Set<Integer> firstNewSet = compactSet.getNewSet();
        assertNotNull("The first new set must not be null", firstNewSet);
        assertTrue("The first new set must be empty", firstNewSet.isEmpty());

        Set<Integer> secondNewSet = compactSet.getNewSet();
        assertNotNull("The second new set must not be null", secondNewSet);
        assertTrue("The second new set must be empty", secondNewSet.isEmpty());
        assertNotSame("Each call to getNewSet() must return a distinct Set instance",
                firstNewSet, secondNewSet);

        // 2. Add elements to trigger the internal switch.
        assertTrue("Adding first element should succeed", compactSet.add(10));
        assertTrue("Adding second element should succeed and cause a switch", compactSet.add(20));

        // 3. Use reflection to obtain the private 'set' field that holds the current backing Set.
        Field setField = CompactSet.class.getDeclaredField("set");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Integer> internalSet = (Set<Integer>) setField.get(compactSet);

        // 4. Verify that the internal Set is non‑null, contains the added elements,
        //    and is a different instance from the Set returned by getNewSet().
        assertNotNull("Internal backing set must not be null after transition", internalSet);
        assertTrue("Internal set must contain the first added element",
                internalSet.containsAll(Arrays.asList(10, 20)));
        assertNotSame("Internal backing set must be a different instance than the Set returned by getNewSet()",
                firstNewSet, internalSet);
    }
}
