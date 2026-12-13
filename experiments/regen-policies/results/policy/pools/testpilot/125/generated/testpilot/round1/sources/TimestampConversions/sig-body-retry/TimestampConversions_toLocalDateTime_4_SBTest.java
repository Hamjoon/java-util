package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link TimestampConversions#toLocalDateTime(Object, Converter)}.
 */
public class TimestampConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known instant (2021‑01‑01T00:00:00Z)
        long epochMillis = 1609459200000L; // 2021-01-01 00:00:00 UTC
        Timestamp timestamp = new Timestamp(epochMillis);

        // Mock a Converter and its options (no deep stubs – we only need the ZoneId)
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // ---- Test with UTC zone ----
        ZoneId utc = ZoneId.of("UTC");
        Mockito.when(options.getZoneId()).thenReturn(utc);

        LocalDateTime resultUtc = TimestampConversions.toLocalDateTime(timestamp, converter);
        LocalDateTime expectedUtc = LocalDateTime.of(2021, 1, 1, 0, 0);
        assertEquals("UTC conversion should yield 2021-01-01T00:00", expectedUtc, resultUtc);

        // ---- Test with America/New_York zone (no DST on 2021‑01‑01) ----
        ZoneId newYork = ZoneId.of("America/New_York");
        Mockito.when(options.getZoneId()).thenReturn(newYork);

        LocalDateTime resultNy = TimestampConversions.toLocalDateTime(timestamp, converter);
        LocalDateTime expectedNy = timestamp.toInstant().atZone(newYork).toLocalDateTime();
        assertEquals("New York conversion should match manual calculation", expectedNy, resultNy);
    }
}
