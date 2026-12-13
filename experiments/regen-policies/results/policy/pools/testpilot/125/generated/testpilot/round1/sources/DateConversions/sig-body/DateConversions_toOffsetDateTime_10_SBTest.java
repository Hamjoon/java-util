package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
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
        Options options = mock(Options.class);
        ZoneId zoneId = ZoneId.of("UTC+02:00");

        when(converter.getOptions()).thenReturn(options);
        when(options.getZoneId()).thenReturn(zoneId);

        // Act – invoke the method under test
        OffsetDateTime result = DateConversions.toOffsetDateTime(date, converter);

        // Assert – the result should represent the same instant in the supplied zone
        OffsetDateTime expected = date.toInstant().atZone(zoneId).toOffsetDateTime();
        assertEquals("OffsetDateTime should match the expected value for the supplied zone",
                     expected, result);
    }
}
