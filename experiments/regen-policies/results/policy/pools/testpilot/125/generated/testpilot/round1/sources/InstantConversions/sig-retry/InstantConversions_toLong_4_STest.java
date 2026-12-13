package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;

/**
 * Tests for {@link InstantConversions#toLong(Object, Converter)}.
 */
public class InstantConversions_toLong_4_STest {

    @Test
    public void testToLong() {
        // ----- Instant conversion (epoch‑millis) -----
        Instant instant = Instant.ofEpochMilli(123_456_789L);
        long fromInstant = InstantConversions.toLong(instant, null);
        assertEquals("Instant should be converted to its epoch milli value",
                     123_456_789L, fromInstant);

        // ----- Number conversion (longValue) -----
        Integer intNumber = 42;
        long fromInteger = InstantConversions.toLong(intNumber, null);
        assertEquals("Integer should be converted via longValue()", 42L, fromInteger);

        // ----- String conversion (numeric string) -----
        String numericString = "555";
        long fromString = InstantConversions.toLong(numericString, null);
        assertEquals("Numeric String should be parsed to long", 555L, fromString);

        // ----- Unsupported type should result in an exception -----
        Object unsupported = new Object();
        try {
            InstantConversions.toLong(unsupported, null);
            fail("Conversion of an unsupported type should throw an exception");
        } catch (Exception e) {
            // Expected path – any RuntimeException is acceptable for unsupported conversion
            assertTrue("Exception should be a RuntimeException", e instanceof RuntimeException);
        }
    }
}
