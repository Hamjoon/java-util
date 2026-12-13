package com.cedarsoftware.util.convert;

import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Duration;

import static org.junit.Assert.*;

public class TimestampConversions_toDuration_5_STest {

    @Test
    public void testToDuration_WithTimestampAndString() {
        // ------------------------------------------------------------
        // 1) When the source object is a java.sql.Timestamp,
        //    the method should convert the timestamp's epoch‑millis (and nanos)
        //    into a Duration without invoking the supplied Converter.
        // ------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        // any call to the mock should fail the test – we never expect it to be used
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(Duration.class)))
               .thenThrow(new AssertionError("Converter should not be invoked for Timestamp input"));

        // Timestamp at epoch (0 ms, 0 ns) → Duration.ZERO
        Timestamp tsZero = new Timestamp(0L);
        Duration fromZero = TimestampConversions.toDuration(tsZero, mockConverter);
        assertEquals("Duration from Timestamp(0) should be zero", Duration.ZERO, fromZero);

        // Timestamp 12 345 ms after epoch → Duration.ofMillis(12345)
        Timestamp tsLater = new Timestamp(12_345L);
        // ensure nanos are zero to keep the test simple
        tsLater.setNanos(0);
        Duration fromLater = TimestampConversions.toDuration(tsLater, mockConverter);
        assertEquals("Duration from Timestamp(12345) should equal 12.345 seconds",
                     Duration.ofMillis(12_345L), fromLater);

        // ------------------------------------------------------------
        // 2) When the source object is an ISO‑8601 duration string,
        //    the method should parse it to a Duration and still not call the Converter.
        // ------------------------------------------------------------
        String isoString = "PT2H30M15S"; // 2 hours, 30 minutes, 15 seconds
        Duration expected = Duration.ofHours(2).plusMinutes(30).plusSeconds(15);
        Duration fromString = TimestampConversions.toDuration(isoString, mockConverter);
        assertEquals("Parsed Duration from ISO‑8601 string does not match expected", expected, fromString);
    }
}
