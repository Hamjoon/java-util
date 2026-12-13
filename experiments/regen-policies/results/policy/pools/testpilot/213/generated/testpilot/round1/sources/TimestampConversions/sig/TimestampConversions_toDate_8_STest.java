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

    @Test
    public void testToDate() {
        // 1. Direct Date instance should be returned unchanged (or equal)
        Date now = new Date();
        Date resultDate = TimestampConversions.toDate(now, null);
        // The implementation may return the same instance or an equal one.
        // Using assertEquals covers both possibilities.
        assertEquals("Date instance should be equal to the original", now, resultDate);

        // 2. Long (epoch milliseconds) should be converted to a Date with the same time
        Long epoch = now.getTime();
        Date resultFromLong = TimestampConversions.toDate(epoch, null);
        assertEquals("Long epoch should be converted to the same Date", now, resultFromLong);

        // 3. java.sql.Timestamp should be converted to a java.util.Date with the same instant
        Timestamp ts = new Timestamp(now.getTime());
        Date resultFromTimestamp = TimestampConversions.toDate(ts, null);
        assertEquals("Timestamp should be converted to an equal Date", now, resultFromTimestamp);

        // 4. When a String is supplied, the method should delegate to the provided Converter.
        //    We mock the Converter to return a known Date for a specific string.
        String dateString = "2023-01-01T00:00:00Z";
        Date expectedFromString = new Date(1672531200000L); // 2023-01-01 00:00:00 UTC
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        Date resultFromString = TimestampConversions.toDate(dateString, mockConverter);
        assertSame("String conversion should be delegated to the Converter and return its result",
                expectedFromString, resultFromString);

        // Verify that the mock was called exactly once with the expected arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(dateString, Date.class);
    }
}
