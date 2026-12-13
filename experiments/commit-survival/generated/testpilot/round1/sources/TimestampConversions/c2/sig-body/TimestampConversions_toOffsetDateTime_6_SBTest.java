package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Options;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.sql.Timestamp;
import java.time.ZoneId;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class TimestampConversions_toOffsetDateTime_6_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – create a known Timestamp
        Timestamp ts = Timestamp.from(java.time.Instant.parse("2023-01-02T15:30:45Z"));

        // Mock the Converter and its Options to supply a specific ZoneId
        Converter converter = mock(Converter.class);
        Options options = mock(Options.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));

        // Expected OffsetDateTime using the same logic as the method under test
        ZonedDateTime expectedZdt = ZonedDateTime.ofInstant(ts.toInstant(), ZoneId.of("America/New_York"));
        OffsetDateTime expected = expectedZdt.toOffsetDateTime();

        // Act – invoke the method under test
        OffsetDateTime actual = TimestampConversions.toOffsetDateTime(ts, converter);

        // Assert – the result must match the expected value
        assertEquals("OffsetDateTime conversion did not match expected value", expected, actual);
    }
}
