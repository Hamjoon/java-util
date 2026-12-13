package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.MonthDay;
import java.time.ZoneId;
import org.mockito.Mockito;

public class TimestampConversions_toMonthDay_13_SBTest {

    @Test
    public void testToMonthDay() {
        // Arrange: mock Converter and its options
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Timestamp representing 2023‑03‑31 23:00:00 UTC
        Timestamp ts = Timestamp.from(Instant.parse("2023-03-31T23:00:00Z"));

        // Act & Assert: UTC zone – should stay on March 31
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));
        MonthDay mdUtc = TimestampConversions.toMonthDay(ts, converter);
        assertEquals(MonthDay.of(3, 31), mdUtc);

        // Act & Assert: Europe/Paris (UTC+1) – rolls over to April 1
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("Europe/Paris"));
        MonthDay mdParis = TimestampConversions.toMonthDay(ts, converter);
        assertEquals(MonthDay.of(4, 1), mdParis);
    }
}
