package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;

public class StringConversions_toAtomicInteger_9_STest {

    @Test
    public void testToAtomicInteger() {
        // Convert from a numeric String
        AtomicInteger fromString = StringConversions.toAtomicInteger("123", null);
        assertNotNull("Conversion from numeric string should not be null", fromString);
        assertEquals("AtomicInteger value should match parsed integer", 123, fromString.get());

        // Convert from an Integer instance by converting it to a String first
        AtomicInteger fromInteger = StringConversions.toAtomicInteger(Integer.toString(456), null);
        assertNotNull("Conversion from Integer string should not be null", fromInteger);
        assertEquals("AtomicInteger value should match integer input", 456, fromInteger.get());

        // Convert from null (should return null)
        assertNull("Conversion from null should return null", StringConversions.toAtomicInteger(null, null));
    }
}
