package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link LocalDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class LocalDateTimeConversions_toZonedDateTime_1_STest {

    @Test
    public void testToZonedDateTime() {
        // Arrange – a mock Converter that should never be invoked for the cases we test
        Converter mockConverter = Mockito.mock(Converter.class);

        // --------------------------------------------------------------------
        // 1. Convert a LocalDateTime – should become a ZonedDateTime in the
        //    system default zone and must not use the Converter.
        // --------------------------------------------------------------------
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 10, 15, 30, 45);
        ZonedDateTime fromLdt = LocalDateTimeConversions.toZonedDateTime(ldt, mockConverter);

        assertNotNull("Result must not be null", fromLdt);
        assertEquals("LocalDateTime part must be preserved", ldt, fromLdt.toLocalDateTime());
        assertEquals("Zone must be the system default", ZoneId.systemDefault(), fromLdt.getZone());

        // Verify that the mock Converter was never called for this conversion path
        Mockito.verifyNoInteractions(mockConverter);

        // --------------------------------------------------------------------
        // 2. Pass a ZonedDateTime – the method should return the same instance
        //    (i.e., act as a pass‑through) and again not touch the Converter.
        // --------------------------------------------------------------------
        ZonedDateTime originalZdt = ZonedDateTime.of(ldt, ZoneId.of("UTC"));
        ZonedDateTime passThrough = LocalDateTimeConversions.toZonedDateTime(originalZdt, mockConverter);

        assertSame("When a ZonedDateTime is supplied it should be returned unchanged", originalZdt, passThrough);
    }
}
