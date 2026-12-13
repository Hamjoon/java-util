package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the {@code first()} method of {@link ConcurrentNavigableSetNullSafe}.
 * The test verifies two scenarios:
 * <ul>
 *   <li>When a {@code null} value is added, {@code first()} returns {@code null}.</li>
 *   <li>When a regular element is added, {@code first()} returns that element unchanged.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_first_17_SBTest {

    @Test
    public void testFirst() {
        // -----------------------------------------------------------------
        // Scenario 1: a null element is added → wrapper returns null.
        // -----------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<String> wrapperWithNull = new ConcurrentNavigableSetNullSafe<>();
        wrapperWithNull.add(null);
        assertNull("first() should return null when a null value was added",
                wrapperWithNull.first());

        // -----------------------------------------------------------------
        // Scenario 2: a regular element is added → wrapper returns it unchanged.
        // -----------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<String> wrapperWithElement = new ConcurrentNavigableSetNullSafe<>();
        String expected = "hello";
        wrapperWithElement.add(expected);
        assertEquals("first() should return the element supplied by the underlying set",
                expected, wrapperWithElement.first());
    }
}
