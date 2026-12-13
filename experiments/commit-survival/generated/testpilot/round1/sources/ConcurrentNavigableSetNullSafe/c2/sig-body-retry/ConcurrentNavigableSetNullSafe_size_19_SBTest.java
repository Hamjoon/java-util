package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import org.mockito.Mockito;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#size()}.
 */
public class ConcurrentNavigableSetNullSafe_size_19_SBTest {

    @Test
    public void testSize() {
        // ----- 1. Verify size on a real, empty set -----
        ConcurrentNavigableSetNullSafe<String> emptySet = new ConcurrentNavigableSetNullSafe<>();
        assertEquals("Empty set should have size 0", 0, emptySet.size());

        // ----- 2. Verify size after adding elements -----
        emptySet.add("alpha");
        emptySet.add("beta");
        assertEquals("Set should contain two distinct elements", 2, emptySet.size());

        // Adding a duplicate must not change the size
        emptySet.add("alpha");
        assertEquals("Adding a duplicate element must not increase size", 2, emptySet.size());

        // ----- 3. Verify delegation to an underlying NavigableSet using a spy -----
        // Create a real set with 99 distinct elements
        NavigableSet<String> realSet = new ConcurrentSkipListSet<>();
        for (int i = 0; i < 99; i++) {
            realSet.add("elem-" + i);
        }

        // Spy on the real set so we can verify that size() is delegated
        @SuppressWarnings("unchecked")
        NavigableSet<String> spySet = (NavigableSet<String>) Mockito.spy(realSet);

        // Wrap the spy
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(spySet);

        // The wrapper should report the same size as the underlying set
        assertEquals("Wrapper should return the size reported by the underlying set", 99, wrapper.size());

        // Verify that the size() method was indeed delegated to the underlying set
        Mockito.verify(spySet).size();
    }
}
