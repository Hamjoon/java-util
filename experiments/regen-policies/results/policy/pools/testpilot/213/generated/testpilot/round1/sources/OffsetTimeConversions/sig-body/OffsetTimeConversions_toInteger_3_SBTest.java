package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class OffsetTimeConversions_toInteger_3_SBTest {

    @Test
    public void testToInteger() {
        // Simple numeric types – the method should simply cast the long value to int
        Long longVal = 1234567890123L;
        int expectedFromLong = (int) (long) longVal;
        assertEquals(expectedFromLong, OffsetTimeConversions.toInteger(longVal, null));

        Integer intVal = 42;
        assertEquals(42, OffsetTimeConversions.toInteger(intVal, null));

        // String that can be parsed as a number – should be converted via toLong then cast
        String numericString = "99";
        assertEquals(99, OffsetTimeConversions.toInteger(numericString, null));

        // An unsupported type should result in an IllegalArgumentException
        try {
            OffsetTimeConversions.toInteger(new Object(), null);
            fail("Expected IllegalArgumentException for unsupported type");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
