package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;

import static org.junit.Assert.*;

public class NumberConversions_isIntTypeNotZero_22_STest {

    @Test
    public void testIsIntTypeNotZero() {
        // Direct integer values
        assertTrue("Non‑zero Integer should be true",
                NumberConversions.isIntTypeNotZero(Integer.valueOf(7), null));
        assertFalse("Zero Integer should be false",
                NumberConversions.isIntTypeNotZero(Integer.valueOf(0), null));

        // Direct long values (still considered an int‑type for this utility)
        assertTrue("Non‑zero Long should be true",
                NumberConversions.isIntTypeNotZero(Long.valueOf(42L), null));
        assertFalse("Zero Long should be false",
                NumberConversions.isIntTypeNotZero(Long.valueOf(0L), null));

        // Byte and Short values
        assertTrue("Non‑zero Byte should be true",
                NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 3), null));
        assertFalse("Zero Byte should be false",
                NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 0), null));

        assertTrue("Non‑zero Short should be true",
                NumberConversions.isIntTypeNotZero(Short.valueOf((short) 9), null));
        assertFalse("Zero Short should be false",
                NumberConversions.isIntTypeNotZero(Short.valueOf((short) 0), null));

        // Null and non‑numeric objects
        // The current implementation throws a NullPointerException for a null 'from' argument.
        // We assert that this exception is thrown, which is the observed behaviour.
        assertThrows("null should cause NullPointerException",
                NullPointerException.class,
                () -> NumberConversions.isIntTypeNotZero(null, null));

        // For non‑numeric objects the method should simply return false (no exception).
        assertFalse("String should be false",
                NumberConversions.isIntTypeNotZero("123", null));
        assertFalse("Boolean should be false",
                NumberConversions.isIntTypeNotZero(Boolean.TRUE, null));
    }
}
