package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.sql.Timestamp;
import java.time.OffsetDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link TimestampConversions#toOffsetDateTime(Object, Converter)}.
 */
public class TimestampConversions_toOffsetDateTime_6_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a known Timestamp and a Converter that supplies a specific ZoneId
        Timestamp ts = Timestamp.valueOf("2023-01-02 15:30:45.123456789");

        // Mock the Converter and its Options to return the desired ZoneId
        Converter converter = Mockito.mock(Converter.class);
        Options options = Mockito.mock(Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        ZoneId zoneId = ZoneId.of("America/New_York"); // EST (UTC‑05:00) on 2023‑01‑02
        Mockito.when(options.getZoneId()).thenReturn(zoneId);

        // Act: invoke the method under test
        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, converter);

        // Assert: the result should match the expected OffsetDateTime derived from the same instant and zone
        OffsetDateTime expected = ts.toInstant().atZone(zoneId).toOffsetDateTime();
        assertEquals("OffsetDateTime should reflect the Timestamp instant in the supplied zone",
                     expected, actual);
    }
}
