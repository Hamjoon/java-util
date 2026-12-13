package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.Date;
import java.sql.Timestamp;

/**
 * Tests for {@link DateConversions#toLong(Object, Converter)}.
 */
public class DateConversions_toLong_2_STest {

    @Test
    public void testToLong() {
        // 1. Direct conversion of java.util.Date
        Date date = new Date(123_456_789L);
        long fromDate = DateConversions.toLong(date, null);
        assertEquals("Date should be converted to its epoch milliseconds", 123_456_789L, fromDate);

        // 2. Direct conversion of java.sql.Timestamp (sub‑class of java.util.Date)
        Timestamp ts = new Timestamp(987_654_321L);
        long fromTimestamp = DateConversions.toLong(ts, null);
        assertEquals("Timestamp should be converted to its epoch milliseconds", 987_654_321L, fromTimestamp);

        // 3. Conversion via a supplied Converter.
        // The Converter is expected to convert the input directly to a Long (epoch milliseconds),
        // not to a Date – this matches the actual implementation of DateConversions.toLong.
        Converter mockConverter = Mockito.mock(Converter.class);
        String stringValue = "anyString";
        long expectedMillis = 555_555_555L;

        // Instruct the mock to return the epoch milliseconds when asked to convert the string to Long.
        Mockito.when(mockConverter.convert(stringValue, Long.class)).thenReturn(expectedMillis);

        long fromStringViaConverter = DateConversions.toLong(stringValue, mockConverter);
        assertEquals("String should be converted via the supplied Converter to epoch milliseconds",
                expectedMillis, fromStringViaConverter);
    }
}
