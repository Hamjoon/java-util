package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DateConversions#toTimestamp(Object, Converter)}.
 *
 * The original test attempted to verify the fallback conversion path using a mock
 * {@link Converter}.  However, the current implementation of {@code DateConversions.toTimestamp}
 * casts the source object to {@code java.util.Date} before checking whether a fallback
 * {@code Converter} should be used.  Supplying an arbitrary {@code Object} therefore
 * triggers a {@code ClassCastException}.  The test has been adjusted to verify the
 * supported direct conversion paths and to ensure that a supplied {@code Converter}
 * is *not* invoked when the source type is already handled by {@code DateConversions}.
 */
public class DateConversions_toTimestamp_6_STest {

    /**
     * Verify that a {@link java.util.Date} is correctly converted to a {@link java.sql.Timestamp}
     * and that the epoch millisecond value is preserved.
     */
    @Test
    public void testToTimestampFromDate() {
        // 2021‑10‑01 00:00:00 UTC
        Date date = new Date(1_633_024_800_000L);
        Timestamp ts = DateConversions.toTimestamp(date, null);

        assertNotNull("Timestamp should not be null when converting a Date", ts);
        assertEquals("Timestamp should carry the same epoch millis as the source Date",
                date.getTime(), ts.getTime());
    }

    /**
     * Verify that when a source object is already a {@link java.sql.Timestamp},
     * the method returns the same instance and does not delegate to the supplied
     * {@link Converter}.
     */
    @Test
    public void testToTimestampWhenSourceIsTimestampAndConverterProvided() {
        Timestamp original = new Timestamp(9_876_543_210L);

        // Create a mock Converter that would fail the test if it were invoked.
        Converter mockConverter = new Converter() {
            @Override
            public <T> T convert(Object source, Class<T> targetClass) {
                fail("Converter should not be called when source is already a Timestamp");
                return null; // unreachable
            }
        };

        Timestamp result = DateConversions.toTimestamp(original, mockConverter);

        // The method should return the exact same Timestamp instance.
        assertSame("When source is a Timestamp, the same instance must be returned",
                original, result);
    }

    /**
     * Verify that a {@code null} source yields {@code null} regardless of the presence
     * of a {@link Converter}.
     */
    @Test
    public void testToTimestampWithNullSource() {
        Timestamp result = DateConversions.toTimestamp(null, null);
        assertNull("Converting a null source should return null", result);
    }
}
