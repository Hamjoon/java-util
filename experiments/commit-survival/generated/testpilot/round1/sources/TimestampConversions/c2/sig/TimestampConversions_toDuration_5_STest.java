package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Duration;
import java.util.Date;

import static org.junit.Assert.*;

public class TimestampConversions_toDuration_5_STest {

    @Test
    public void testToDuration() {
        // ------------------------------------------------------------
        // 1) When the source object is already a java.time.Duration,
        //    the method should return the same instance (or an equal one)
        //    without delegating to the supplied Converter.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // any call to the mock should fail the test – we never expect it to be used
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Duration.class)))
               .thenThrow(new AssertionError("Converter should not be invoked for Duration input"));

        Duration original = Duration.ofSeconds(42);
        Duration result = TimestampConversions.toDuration(original, mockConverter);
        assertSame("Result should be the same Duration instance when input is a Duration", original, result);

        // ------------------------------------------------------------
        // 2) When the source object is an ISO‑8601 duration string,
        //    the method should parse it to a Duration and still not call the Converter.
        // ------------------------------------------------------------
        String isoString = "PT2H30M15S"; // 2 hours, 30 minutes, 15 seconds
        Duration expected = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);
        Duration fromString = TimestampConversions.toDuration(isoString, mockConverter);
        assertEquals("Parsed Duration from ISO‑8601 string does not match expected", expected, fromString);

        // ------------------------------------------------------------
        // 3) When the source object is a java.util.Date, the method should
        //    convert the epoch‑millis of the Date into a Duration.
        // ------------------------------------------------------------
        Date epoch = new Date(0L); // Jan 1 1970 00:00:00 GMT
        Duration fromDate = TimestampConversions.toDuration(epoch, mockConverter);
        assertEquals("Duration from Date(0) should be zero", Duration.ZERO, fromDate);

        Date later = new Date(12345L); // 12.345 seconds after epoch
        Duration fromLaterDate = TimestampConversions.toDuration(later, mockConverter);
        assertEquals("Duration from Date(12345) should equal 12.345 seconds",
                     Duration.ofMillis(12345L), fromLaterDate);
    }
}
