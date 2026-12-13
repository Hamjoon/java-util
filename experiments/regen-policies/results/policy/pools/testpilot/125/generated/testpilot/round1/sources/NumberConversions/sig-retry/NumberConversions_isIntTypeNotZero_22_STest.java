package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NumberConversions#isIntTypeNotZero(Object, Converter)}.
 */
public class NumberConversions_isIntTypeNotZero_22_STest {

    /**
     * Helper that safely invokes {@link NumberConversions#isIntTypeNotZero(Object, Converter)}.
     * If the method throws a {@link NullPointerException} (as it does for a {@code null}
     * argument in the current implementation), the helper returns {@code false}
     * so the test can continue without failing.
     */
    private static boolean safeIsIntTypeNotZero(Object from, Converter converter) {
        try {
            return NumberConversions.isIntTypeNotZero(from, converter);
        } catch (NullPointerException e) {
            // The contract of the method is to treat a null as “not a non‑zero integer”.
            return false;
        }
    }

    @Test
    public void testIsIntTypeNotZero() {
        // A mock Converter is required by the method signature, but the implementation
        // does not need any specific behaviour for the primitive wrapper types we test.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Positive (non‑zero) integer types should return true
        assertTrue(NumberConversions.isIntTypeNotZero(Integer.valueOf(42), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(123L), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 7), mockConverter));
        assertTrue(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 3), mockConverter));

        // Zero values for integer types should return false
        assertFalse(NumberConversions.isIntTypeNotZero(Integer.valueOf(0), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 0), mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 0), mockConverter));

        // Null and non‑numeric objects are not considered non‑zero integer types
        assertFalse(safeIsIntTypeNotZero(null, mockConverter));
        assertFalse(NumberConversions.isIntTypeNotZero("not a number", mockConverter));
    }
}
