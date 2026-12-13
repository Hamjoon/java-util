package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;

/**
 * Tests the {@code DateConversions.toZonedDateTime(Object, Converter)} method.
 */
public class DateConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known epoch date and a mock Converter that supplies a known ZoneId.
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        ZoneId zoneId = ZoneId.of("UTC");

        // Create a simple Options instance that returns the desired ZoneId.
        Options testOptions = new Options(zoneId);

        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(testOptions);

        // Act: invoke the method under test.
        ZonedDateTime result = DateConversions.toZonedDateTime(epochDate, mockConverter);

        // Assert: the result should be the epoch instant at the supplied zone.
        ZonedDateTime expected = Instant.ofEpochMilli(0L).atZone(zoneId);
        assertEquals("ZonedDateTime should match the expected instant and zone", expected, result);
    }
}

/**
 * Minimal stub of the {@code Options} class required for the test.
 * It only implements the {@code getZoneId()} method used by {@code DateConversions}.
 */
class Options {
    private final ZoneId zoneId;

    Options(ZoneId zoneId) {
        this.zoneId = zoneId;
    }

    public ZoneId getZoneId() {
        return zoneId;
    }
}
