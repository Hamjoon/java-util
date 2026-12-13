package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link NumberConversions#toDate(Object, Converter)}.
 */
public class NumberConversions_toDate_27_STest {

    /**
     * Verify that a {@link Long} representing epoch milliseconds is correctly
     * converted to a {@link Date} with the same instant.
     */
    @Test
    public void testToDateFromLong() {
        // 2021‑06‑01T00:00:00Z in epoch milliseconds
        Long epochMillis = 1622505600000L;
        Date expected = new Date(epochMillis);

        Date actual = NumberConversions.toDate(epochMillis, null);

        assertEquals("Long epoch should be converted to the correct Date", expected, actual);
    }

    /**
     * Verify that passing a non‑numeric source (e.g., a {@link String}) results
     * in a {@link ClassCastException}.  The current implementation of
     * {@code NumberConversions.toDate} only supports {@link Number} inputs;
     * it does not delegate to a {@link Converter} for other types.
     */
    @Test
    public void testToDateFromStringThrowsClassCastException() {
        String dateString = "2021-06-01T00:00:00Z";

        try {
            NumberConversions.toDate(dateString, null);
            fail("Expected ClassCastException when converting a non‑Number without a Converter");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
