package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;
import java.util.NavigableSet;

/**
 * Tests for {@link SealableNavigableSet#retainAll(Collection)}.
 */
public class SealableNavigableSet_retainAll_31_SBTest {

    @Test
    public void testRetainAll() {
        // ----- Unsealed case -------------------------------------------------
        // Mock the underlying NavigableSet to verify delegation.
        @SuppressWarnings("unchecked")
        NavigableSet<Integer> mockNav = (NavigableSet<Integer>) Mockito.mock(NavigableSet.class);
        Mockito.when(mockNav.retainAll(Mockito.anyCollection())).thenReturn(true);

        // Create the SealableNavigableSet wrapping the mock.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(mockNav);

        // Collection to retain.
        Collection<Integer> toRetain = Arrays.asList(1, 2);

        // Call retainAll and verify the result and delegation.
        boolean result = set.retainAll(toRetain);
        assertTrue("retainAll should return true as delegated by the mock", result);
        Mockito.verify(mockNav).retainAll(toRetain);

        // ----- Sealed case ---------------------------------------------------
        // Seal the set – the Sealable interface provides the public seal() method.
        ((Sealable) set).seal();

        // After sealing, retainAll must throw IllegalStateException.
        try {
            set.retainAll(toRetain);
            fail("Expected IllegalStateException when retainAll is invoked on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes.
        }
    }
}
