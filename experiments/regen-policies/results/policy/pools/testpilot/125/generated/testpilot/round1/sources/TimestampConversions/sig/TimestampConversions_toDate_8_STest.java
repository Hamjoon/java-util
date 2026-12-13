package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.util.Date;

/**
 * Tests for {@link TimestampConversions#toDate(Object, Converter)}.
 */
public class TimestampConversions_toDate_8_STest {

    @Test
    public void testToDate() {
        // ------------------------------------------------------------
        // 1) When the source object is a String the method should delegate
        //    to the supplied Converter and return whatever the Converter
        //    supplies.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        String dateString = "2021-01-01T00:00:00Z";
        Date expectedFromString = new Date(1609459200000L); // 2021‑01‑01 00:00:00 UTC

        // Configure the mock to return the expected Date for the given String.
        Mockito.when(mockConverter.convert(dateString, Date.class)).thenReturn(expectedFromString);

        // Invoke the method under test.
        Date actualFromString = TimestampConversions.toDate(dateString, mockConverter);

        // Verify the result and that the converter was used exactly once.
        assertSame("The Date returned should be the one supplied by the Converter",
                expectedFromString, actualFromString);
        Mockito.verify(mockConverter).convert(dateString, Date.class);

        // ------------------------------------------------------------
        // 2) When the source object is a java.sql.Timestamp the method should
        //    convert it directly to a java.util.Date without invoking the
        //    Converter.
        // ------------------------------------------------------------
        Timestamp ts = new Timestamp(123_456_789L);
        Date expectedFromTimestamp = new Date(ts.getTime());

        Date actualFromTimestamp = TimestampConversions.toDate(ts, mockConverter);

        assertEquals("Timestamp should be converted to Date with identical epoch millis",
                expectedFromTimestamp, actualFromTimestamp);

        // No further interactions with the mock after the first verified call.
        Mockito.verifyNoMoreInteractions(mockConverter);
    }
}
