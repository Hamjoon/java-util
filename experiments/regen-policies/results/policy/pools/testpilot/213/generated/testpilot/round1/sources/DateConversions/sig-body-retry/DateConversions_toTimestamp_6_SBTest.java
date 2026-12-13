package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Fixed unit test for {@link DateConversions#toTimestamp(Object, Converter)}.
 *
 * The original test attempted to pass a {@code String} directly to {@code toTimestamp},
 * which caused a {@code ClassCastException} because the current implementation expects
 * the {@code Converter} to handle the conversion from {@code String} to a {@code Date}
 * (or a {@code Long}) before a {@code Timestamp} is created.
 *
 * This version mocks the {@code Converter} to return a {@code Date} when converting the
 * {@code String} argument, matching the actual contract of {@code DateConversions}.
 */
public class DateConversions_toTimestamp_6_SBTest {

    @Test
    public void testToTimestamp() {
        // ------------------------------------------------------------
        // 1) Verify that a String is converted to a Timestamp via the
        //    supplied Converter (mocked to return a known Date instance).
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // The implementation expects the converter to produce a Date (or a Long)
        // from the String. We mock it to return a Date representing 12 345 ms
        // after the epoch.
        Date mockedDate = new Date(12_345L);
        Mockito.when(mockConverter.convert("12345", Date.class)).thenReturn(mockedDate);

        Timestamp tsFromString = DateConversions.toTimestamp("12345", mockConverter);
        assertNotNull("Timestamp from String should not be null", tsFromString);
        assertEquals("Timestamp value should match the epoch milliseconds supplied by the mock",
                     mockedDate.getTime(), tsFromString.getTime());

        // ------------------------------------------------------------
        // 2) Verify that a java.util.Date is converted correctly.
        //    The method should produce a Timestamp with the same epoch
        //    millisecond value as the original Date.
        // ------------------------------------------------------------
        Date date = new Date(1_609_459_200_000L); // 2021‑01‑01 00:00:00 UTC
        Timestamp tsFromDate = DateConversions.toTimestamp(date, mockConverter);
        assertNotNull("Timestamp from java.util.Date should not be null", tsFromDate);
        assertEquals("Timestamp should preserve the Date's epoch milliseconds",
                     date.getTime(), tsFromDate.getTime());

        // ------------------------------------------------------------
        // 3) Verify that a java.sql.Timestamp is handled correctly.
        //    The returned Timestamp should have the same instant as the
        //    input Timestamp (including nanoseconds).
        // ------------------------------------------------------------
        Timestamp original = new Timestamp(1_622_505_600_123L); // 2021‑06‑01 00:00:00.123
        original.setNanos(123_456_789); // add explicit nanoseconds
        Timestamp tsFromTimestamp = DateConversions.toTimestamp(original, mockConverter);
        assertNotNull("Timestamp from java.sql.Timestamp should not be null", tsFromTimestamp);
        assertEquals("Timestamp should preserve the original instant (milliseconds)",
                     original.getTime(), tsFromTimestamp.getTime());
        assertEquals("Timestamp should preserve the original nanoseconds",
                     original.getNanos(), tsFromTimestamp.getNanos());
    }
}
