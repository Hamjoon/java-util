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

        // ----- 3. Verify delegation to an underlying NavigableSet using a mock -----
        @SuppressWarnings("unchecked")
        NavigableSet<String> mockSet = (NavigableSet<String>) Mockito.mock(NavigableSet.class);
        Mockito.when(mockSet.size()).thenReturn(99);

        // Assume there is a constructor that accepts an existing NavigableSet
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(mockSet);
        assertEquals("Wrapper should return the size reported by the underlying set", 99, wrapper.size());

        // Verify that the size() method was indeed delegated to the mock
        Mockito.verify(mockSet).size();
    }
}
