package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.Year;
import java.time.ZoneId;

/**
 * Tests for {@link TimestampConversions#toYear(Object, Converter)}.
 */
public class TimestampConversions_toYear_11_SBTest {

    @Test
    public void testToYear() {
        // Arrange: a known timestamp (2023‑05‑15T12:34:56Z) and a Converter that uses UTC.
        Timestamp ts = Timestamp.from(Instant.parse("2023-05-15T12:34:56Z"));

        // Mock the Converter and its Options to return UTC as the ZoneId.
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: invoke the method under test.
        Year result = TimestampConversions.toYear(ts, converter);

        // Assert: the Year extracted from the timestamp should be 2023.
        assertEquals(Year.of(2023), result);
    }
}
