package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.Assert.assertEquals;

public class TimestampConversions_toLocalDateTime_4_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange – a known instant wrapped in a java.sql.Timestamp
        Timestamp ts = Timestamp.from(Instant.parse("2023-01-01T12:34:56Z"));

        // Mock the Converter and its options to control the ZoneId used in conversion
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // ---- First scenario: UTC ----
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        LocalDateTime resultUtc = TimestampConversions.toLocalDateTime(ts, converter);
        LocalDateTime expectedUtc = ts.toInstant().atZone(ZoneId.of("UTC")).toLocalDateTime();
        assertEquals("Conversion should respect UTC zone", expectedUtc, resultUtc);

        // ---- Second scenario: America/New_York ----
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("America/New_York"));
        LocalDateTime resultNy = TimestampConversions.toLocalDateTime(ts, converter);
        LocalDateTime expectedNy = ts.toInstant().atZone(ZoneId.of("America/New_York")).toLocalDateTime();
        assertEquals("Conversion should respect America/New_York zone", expectedNy, resultNy);
    }
}
