package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.NavigableSet;

/**
 * Tests the {@code first()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies two scenarios:
 * <ul>
 *   <li>When the underlying set returns the internal {@code NULL} sentinel, {@code first()} returns {@code null}.</li>
 *   <li>When the underlying set returns a regular element, {@code first()} returns that element unchanged.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_first_17_SBTest {

    @Test
    public void testFirst() throws Exception {
        // Mock the internal NavigableSet that the wrapper delegates to.
        @SuppressWarnings("unchecked")
        NavigableSet<Object> mockInternal = (NavigableSet<Object>) Mockito.mock(NavigableSet.class);

        // Create an instance of the class under test using the no‑arg constructor.
        ConcurrentNavigableSetNullSafe<Object> wrapper = new ConcurrentNavigableSetNullSafe<>();

        // Inject the mock into the private field "internalSet".
        Field internalField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("internalSet");
        internalField.setAccessible(true);
        internalField.set(wrapper, mockInternal);

        // Retrieve the private static sentinel used to represent a null value.
        Field nullSentinelField = ConcurrentNavigableSetNullSafe.class.getDeclaredField("NULL");
        nullSentinelField.setAccessible(true);
        Object nullSentinel = nullSentinelField.get(null);

        // -----------------------------------------------------------------
        // Scenario 1: underlying set reports the NULL sentinel → wrapper returns null.
        // -----------------------------------------------------------------
        Mockito.when(mockInternal.first()).thenReturn(nullSentinel);
        assertNull("first() should return null when the underlying set contains the null sentinel",
                wrapper.first());

        // -----------------------------------------------------------------
        // Scenario 2: underlying set reports a regular element → wrapper returns it unchanged.
        // -----------------------------------------------------------------
        String expected = "hello";
        Mockito.when(mockInternal.first()).thenReturn(expected);
        assertEquals("first() should return the element supplied by the underlying set",
                expected, wrapper.first());
    }
}
