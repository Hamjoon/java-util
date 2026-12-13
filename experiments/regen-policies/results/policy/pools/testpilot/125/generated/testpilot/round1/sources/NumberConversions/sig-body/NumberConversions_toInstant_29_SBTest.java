package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link NumberConversions#toInstant(Object, Converter)}.
 * The method simply delegates to {@code Instant.ofEpochMilli(toLong(...))},
 * so we verify that a variety of input types are correctly converted to an
 * {@code Instant} representing the same epoch‑millisecond value.
 */
public class NumberConversions_toInstant_29_SBTest {

    @Test
    public void testToInstant() {
        // Long input – should be used directly as epoch‑millis
        Long longValue = 1_622_548_800_123L;
        Instant expectedLong = Instant.ofEpochMilli(longValue);
        assertEquals("Long conversion failed", expectedLong,
                NumberConversions.toInstant(longValue, null));

        // Integer input – should be widened to long
        Integer intValue = 12_345;
        Instant expectedInt = Instant.ofEpochMilli(intValue.longValue());
        assertEquals("Integer conversion failed", expectedInt,
                NumberConversions.toInstant(intValue, null));

        // String input – numeric string should be parsed as long
        String stringValue = "1_000";
        // The underscore is not allowed in a numeric string, so use a plain value
        stringValue = "1000";
        Instant expectedString = Instant.ofEpochMilli(Long.parseLong(stringValue));
        assertEquals("String conversion failed", expectedString,
                NumberConversions.toInstant(stringValue, null));

        // Double input – fractional part is truncated when cast to long
        Double doubleValue = 1_234.56;
        Instant expectedDouble = Instant.ofEpochMilli(doubleValue.longValue());
        assertEquals("Double conversion failed", expectedDouble,
                NumberConversions.toInstant(doubleValue, null));

        // Null input – should return the epoch (0) Instant according to the
        // implementation of toLong (which treats null as 0)
        Instant expectedNull = Instant.ofEpochMilli(0L);
        assertEquals("Null conversion failed", expectedNull,
                NumberConversions.toInstant(null, null));
    }
}
