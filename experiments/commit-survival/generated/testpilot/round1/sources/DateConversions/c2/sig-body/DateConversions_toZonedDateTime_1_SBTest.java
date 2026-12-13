package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.Instant;
import java.util.Date;
import org.mockito.Mockito;

/**
 * Tests for {@link DateConversions#toZonedDateTime(Object, Converter)}.
 */
public class DateConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a known instant and a mock Converter that supplies a specific ZoneId
        long epochMilli = 1609459200000L; // 2021-01-01T00:00:00Z
        Date date = new Date(epochMilli);
        ZoneId zone = ZoneId.of("America/New_York");

        // Use a deep‑stubbed mock so we can stub the chained call getOptions().getZoneId()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zone);

        // Expected result using the same conversion logic as the method under test
        ZonedDateTime expected = Instant.ofEpochMilli(date.getTime()).atZone(zone);

        // Act: invoke the method under test
        ZonedDateTime actual = DateConversions.toZonedDateTime(date, converter);

        // Assert: the ZonedDateTime produced matches the expected value
        assertEquals("The ZonedDateTime should be converted using the Converter's ZoneId", expected, actual);
    }
}
