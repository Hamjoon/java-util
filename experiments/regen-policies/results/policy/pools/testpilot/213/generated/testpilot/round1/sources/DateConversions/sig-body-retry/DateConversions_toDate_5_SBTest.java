package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class DateConversions_toDate_5_SBTest {

    /**
     * A very small {@link Converter} implementation that knows how to turn the
     * supported test inputs (Long, String and Date) into a {@link Date}.  The
     * real library code expects a non‑null converter to be supplied when the
     * input is not already a {@link Date}; otherwise it attempts a direct cast
     * which results in a {@code ClassCastException}.  Supplying this converter
     * makes the test exercise the intended conversion logic without changing
     * any production code.
     */
    private static final Converter TEST_CONVERTER = new Converter() {
        @Override
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> targetClass) {
            if (source == null) {
                return null;
            }
            // Only handling Date conversion for the test – other conversions are out of scope.
            if (targetClass != Date.class) {
                throw new IllegalArgumentException("Only Date conversion is supported in this test converter");
            }

            if (source instanceof Date) {
                // Return a new Date instance with the same epoch value.
                return (T) new Date(((Date) source).getTime());
            }
            if (source instanceof Number) {
                return (T) new Date(((Number) source).longValue());
            }
            if (source instanceof String) {
                String s = ((String) source).trim();
                // Try to interpret the string as a numeric epoch value first.
                try {
                    long epoch = Long.parseLong(s);
                    return (T) new Date(epoch);
                } catch (NumberFormatException ignored) {
                    // Fall back to parsing an ISO‑8601 date string.
                    // For the purposes of this test we only need the numeric path,
                    // so re‑throw to keep the implementation simple.
                    throw new IllegalArgumentException("String value is not a valid epoch milliseconds: " + s);
                }
            }
            throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
        }
    };

    @Test
    public void testToDate() {
        // epoch milliseconds for 2021‑06‑01T00:00:00Z
        long epoch = 1622548800000L;

        // 1. Convert from a Long
        Date fromLong = DateConversions.toDate(epoch, TEST_CONVERTER);
        assertNotNull("Resulting Date should not be null", fromLong);
        assertEquals("Date from Long should have the same epoch", epoch, fromLong.getTime());

        // 2. Convert from a String that represents a long value
        Date fromString = DateConversions.toDate(String.valueOf(epoch), TEST_CONVERTER);
        assertNotNull("Resulting Date should not be null", fromString);
        assertEquals("Date from String should have the same epoch", epoch, fromString.getTime());

        // 3. Convert from an existing Date instance
        Date original = new Date(epoch);
        Date fromDate = DateConversions.toDate(original, TEST_CONVERTER);
        assertNotNull("Resulting Date should not be null", fromDate);
        assertEquals("Date from Date should have the same epoch", epoch, fromDate.getTime());
        // The method should create a new Date instance, not return the original
        assertNotSame("A new Date instance should be created", original, fromDate);
    }
}
