package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;
import java.util.Iterator;
import java.util.NavigableSet;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConcurrentNavigableSetNullSafe_higher_5_SBTest {

    @Test
    public void testHigher() {
        // Mock the underlying NavigableSet that ConcurrentNavigableSetNullSafe delegates to.
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockSet = mock(NavigableSet.class);

        // The wrapper should return the same object it receives from the delegate
        // (after un‑masking). We therefore make the mock echo its argument.
        when(mockSet.higher(any())).thenAnswer(invocation -> invocation.getArgument(0));

        // Some internal code in ConcurrentNavigableSetNullSafe may call iterator()
        // (e.g., during construction or for defensive checks).  Provide a harmless
        // iterator to avoid a NullPointerException.
        when(mockSet.iterator()).thenReturn(Collections.emptyIterator());
        when(mockSet.descendingIterator()).thenReturn(Collections.emptyIterator());

        // Create the null‑safe wrapper around the mock.
        ConcurrentNavigableSetNullSafe<Object> wrapper = new ConcurrentNavigableSetNullSafe<>(mockSet);

        // 1. Non‑null element: the wrapper should forward the value unchanged.
        Object nonNullResult = wrapper.higher("alpha");
        assertEquals("alpha", nonNullResult);

        // 2. Null element: the wrapper should mask the null, forward the sentinel,
        // receive the same sentinel back, unmask it and finally return null.
        Object nullResult = wrapper.higher(null);
        assertNull(nullResult);

        // Verify that the delegate's higher() method was called twice and capture the arguments.
        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(mockSet, times(2)).higher(captor.capture());

        List<Object> capturedArgs = captor.getAllValues();

        // First call – the original non‑null argument should be passed through unchanged.
        assertEquals("alpha", capturedArgs.get(0));

        // Second call – the argument must be a non‑null sentinel (the wrapper's mask for null).
        assertNotNull("The masked argument for a null key should not be null", capturedArgs.get(1));
        // The sentinel must be distinct from any real element we used.
        assertNotEquals("The sentinel for null must differ from the real element",
                "alpha", capturedArgs.get(1));
    }
}
