package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

public class NumberConversions_isIntTypeNotZero_22_SBTest {

    @Test
    public void testIsIntTypeNotZero() {
        // Zero values – should return false
        assertFalse(NumberConversions.isIntTypeNotZero(Integer.valueOf(0), null));
        assertFalse(NumberConversions.isIntTypeNotZero(Long.valueOf(0L), null));
        assertFalse(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 0), null));
        assertFalse(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) 0), null));
        assertFalse(NumberConversions.isIntTypeNotZero(null, null));

        // Non‑zero values – should return true
        assertTrue(NumberConversions.isIntTypeNotZero(Integer.valueOf(7), null));
        assertTrue(NumberConversions.isIntTypeNotZero(Long.valueOf(10L), null));
        assertTrue(NumberConversions.isIntTypeNotZero(Short.valueOf((short) 2), null));
        assertTrue(NumberConversions.isIntTypeNotZero(Byte.valueOf((byte) -5), null));
    }
}
