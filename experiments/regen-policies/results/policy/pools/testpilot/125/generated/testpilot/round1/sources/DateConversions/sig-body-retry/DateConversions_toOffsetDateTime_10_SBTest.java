package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Date;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class DateConversions_toOffsetDateTime_10_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a known instant and a mock Converter that supplies a specific ZoneId
        Date date = Date.from(java.time.Instant.parse("2023-01-01T12:34:56Z"));
        Converter converter = mock(Converter.class);
        Options options = new Options(ZoneId.of("UTC+02:00"));

        when(converter.getOptions()).thenReturn(options);

        // Act – invoke the method under test
        OffsetDateTime result = DateConversions.toOffsetDateTime(date, converter);

        // Assert – the result should represent the same instant in the supplied zone
        OffsetDateTime expected = date.toInstant().atZone(options.getZoneId()).toOffsetDateTime();
        assertEquals("OffsetDateTime should match the expected value for the supplied zone",
                     expected, result);
    }
}

/**
 * Minimal stub of the missing Options class used only for this test.
 * It provides the getZoneId() method expected by DateConversions.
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
