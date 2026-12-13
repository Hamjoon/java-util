package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toLocalDateTime(Object, Converter)}.
 */
public class InstantConversions_toLocalDateTime_13_SBTest {

    @Test
    public void testToLocalDateTime() {
        // ------------------------------------------------------------
        // 1. Direct conversion from java.time.Instant (no Converter needed)
        // ------------------------------------------------------------
        ZonedDateTime knownZdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        Instant instant = knownZdt.toInstant();

        LocalDateTime fromInstant = InstantConversions.toLocalDateTime(instant, null);
        assertEquals("Instant should be converted to the same LocalDateTime",
                knownZdt.toLocalDateTime(), fromInstant);

        // ------------------------------------------------------------
        // 2. Direct conversion from java.util.Date (no Converter needed)
        // ------------------------------------------------------------
        Date date = Date.from(instant);
        LocalDateTime fromDate = InstantConversions.toLocalDateTime(date, null);
        assertEquals("Date should be converted to the same LocalDateTime",
                knownZdt.toLocalDateTime(), fromDate);

        // ------------------------------------------------------------
        // 3. Conversion of an unknown type using a mocked Converter
        // ------------------------------------------------------------
        Object unknown = new Object();
        Converter mockConverter = Mockito.mock(Converter.class);
        // The converter is expected to be asked to convert the unknown object to ZonedDateTime
        Mockito.when(mockConverter.convert(Mockito.eq(unknown), Mockito.eq(ZonedDateTime.class)))
               .thenReturn(knownZdt);

        LocalDateTime fromUnknown = InstantConversions.toLocalDateTime(unknown, mockConverter);
        assertEquals("Converter‑provided ZonedDateTime should be turned into its LocalDateTime",
                knownZdt.toLocalDateTime(), fromUnknown);

        // Verify that the mock was actually invoked with the expected arguments
        Mockito.verify(mockConverter).convert(unknown, ZonedDateTime.class);
    }
}
