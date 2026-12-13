package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#last()}.
 */
public class ConcurrentNavigableSetNullSafe_last_18_SBTest {

    @Test
    public void testLast() throws Exception {
        // Create a wrapper instance – the underlying set does not matter because we will replace it with a mock.
        ConcurrentNavigableSetNullSafe<String> wrapper = new ConcurrentNavigableSetNullSafe<>(new TreeSet<>());

        // Mock the internal NavigableSet that the wrapper delegates to.
        @SuppressWarnings("unchecked")
        NavigableSet<String> mockSet = Mockito.mock(NavigableSet.class);

        // Use reflection to inject the mock into the private field 'internalSet'.
        Field internalSetField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalSetField.setAccessible(true);
        internalSetField.set(wrapper, mockSet);

        // -----------------------------------------------------------------
        // Scenario 1: the underlying set returns a normal (non‑null) element.
        // -----------------------------------------------------------------
        Mockito.when(mockSet.last()).thenReturn("z");
        String result = wrapper.last();
        assertEquals("z", result);

        // -----------------------------------------------------------------
        // Scenario 2: the underlying set returns the masked representation of null.
        // The wrapper should unmask it and return a genuine null.
        // -----------------------------------------------------------------
        Mockito.when(mockSet.last()).thenReturn(null);
        result = wrapper.last();
        assertNull(result);
    }
}
