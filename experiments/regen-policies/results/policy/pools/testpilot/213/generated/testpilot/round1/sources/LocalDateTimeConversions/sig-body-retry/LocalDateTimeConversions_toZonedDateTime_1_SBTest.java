package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.*;

public class LocalDateTimeConversions_toZonedDateTime_1_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: create a known LocalDateTime and mock Converter to supply a ZoneId via its Options
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 15, 10, 30, 45);
        ZoneId zone = ZoneId.of("Europe/Paris");

        // Use a deep‑stubbed mock so we can stub getOptions().getZoneId() without needing the Options class
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(zone);

        // Act: invoke the conversion method
        ZonedDateTime result = LocalDateTimeConversions.toZonedDateTime(ldt, converter);

        // Assert: the result should contain the same local date‑time and the supplied zone
        assertNotNull("Resulting ZonedDateTime must not be null", result);
        assertEquals("LocalDateTime part must be unchanged", ldt, result.toLocalDateTime());
        assertEquals("ZoneId must be the one supplied by the Converter's Options", zone, result.getZone());
    }
}
