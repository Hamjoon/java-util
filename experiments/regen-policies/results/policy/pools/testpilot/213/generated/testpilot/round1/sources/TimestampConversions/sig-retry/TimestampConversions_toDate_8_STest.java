package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link TimestampConversions#toDate(Object, Converter)}.
 */
public class TimestampConversions_toDate_8_STest {

    /**
     * The current implementation of {@code TimestampConversions.toDate} does not support
     * {@link java.util.Date} as an input value – it attempts to cast the argument to
     * {@link java.sql.Timestamp} which results in a {@code ClassCastException}.  This test
     * verifies that behaviour.
     */
    @Test(expected = ClassCastException.class)
    public void testToDateWithDateThrowsClassCastException() {
        Date now = new Date();
        TimestampConversions.toDate(now, null);
    }

    /**
     * Verify that a {@link java.sql.Timestamp} is converted to a {@link java.util.Date}
     * representing the same instant.
     */
    @Test
    public void testToDateFromTimestamp() {
        Date now = new Date();
        Timestamp ts = new Timestamp(now.getTime());

        Date result = TimestampConversions.toDate(ts, null);
        assertEquals("Timestamp should be converted to an equal Date", now, result);
    }

    /**
     * Verify that a {@link Long} representing epoch milliseconds is converted to a
     * {@link java.util.Date} with the same time.
     */
    @Test
    public void testToDateFromLong() {
        Date now = new Date();
        Long epoch = now.getTime();

        Date result = TimestampConversions.toDate(epoch, null);
        assertEquals("Long epoch should be converted to the same Date", now, result);
    }

    /**
     * When a {@link String} is supplied, the method should delegate to the provided
     * {@link Converter}.  The mock converter returns a known {@link Date} for a specific
     * string, and the test verifies that the returned value is exactly that instance.
     */
    @Test
    public void testToDateFromStringDelegatesToConverter() {
        String dateString = "2023-01-01T00:00:00Z";
        Date expected = new Date(1672531200000L); // 2023-01-01 00:00:00 UTC

        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expected);

        Date result = TimestampConversions.toDate(dateString, mockConverter);
        assertSame("String conversion should be delegated to the Converter and return its result",
                expected, result);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, Date.class);
    }
}
