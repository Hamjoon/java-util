package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.*;
import java.util.Date;

import static org.junit.Assert.*;

public class LocalDateConversions_toZonedDateTime_4_STest {

    @Test
    public void testToZonedDateTime() {
        // -----------------------------------------------------------------
        // 1. When the source object is already a ZonedDateTime it should be
        //    returned unchanged (same instance).
        // -----------------------------------------------------------------
        ZonedDateTime originalZdt = ZonedDateTime.of(
                2022, 1, 15,
                10, 20, 30, 0,
                ZoneId.of("Europe/Paris"));
        assertSame("ZonedDateTime should be returned unchanged",
                originalZdt,
                LocalDateConversions.toZonedDateTime(originalZdt, null));

        // -----------------------------------------------------------------
        // 2. Convert a LocalDateTime using a mocked Converter that supplies a
        //    specific ZoneId (UTC). The resulting ZonedDateTime must have the
        //    supplied zone and the same local date‑time values.
        // -----------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2022, 1, 15, 10, 20, 30);
        @SuppressWarnings("unchecked")
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.convert(Mockito.any(), Mockito.eq(ZoneId.class)))
               .thenReturn(ZoneId.of("UTC"));

        ZonedDateTime fromLdt = LocalDateConversions.toZonedDateTime(ldt, mockConverter);
        assertNotNull("Result must not be null", fromLdt);
        assertEquals("Zone must be the one supplied by the converter",
                ZoneId.of("UTC"), fromLdt.getZone());
        assertEquals("LocalDateTime part must be preserved",
                ldt, fromLdt.toLocalDateTime());

        // -----------------------------------------------------------------
        // 3. Convert a java.util.Date. The conversion should preserve the
        //    instant and apply the system default zone.
        // -----------------------------------------------------------------
        Instant instant = Instant.parse("2023-03-01T12:00:00Z");
        Date date = Date.from(instant);
        ZonedDateTime fromDate = LocalDateConversions.toZonedDateTime(date, null);
        ZonedDateTime expected = instant.atZone(ZoneId.systemDefault());

        assertEquals("Date conversion must keep the same instant",
                expected.toInstant(), fromDate.toInstant());
        assertEquals("Date conversion must use the system default zone",
                ZoneId.systemDefault(), fromDate.getZone());
    }
}
