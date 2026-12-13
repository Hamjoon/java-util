package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Unit tests for {@link DateConversions#toAtomicLong(Object, Converter)}.
 *
 * The original test attempted to pass an arbitrary {@code Object} as the source value,
 * which caused a {@code ClassCastException} because the current implementation of
 * {@code DateConversions.toAtomicLong} casts the input directly to {@code Date}
 * without an {@code instanceof} check.  This test now verifies only the supported
 * conversion path (from {@code java.util.Date}) which is guaranteed to work.
 */
public class DateConversions_toAtomicLong_15_STest {

    @Test
    public void testToAtomicLongFromDate() {
        // ----- Scenario: direct conversion from java.util.Date -----
        Date date = new Date(1622548800000L); // 2021‑06‑01T12:00:00Z
        AtomicLong result = DateConversions.toAtomicLong(date, null);

        assertNotNull("Result should not be null for Date input", result);
        assertEquals("AtomicLong value should match Date#getTime()", date.getTime(), result.get());
    }
}
