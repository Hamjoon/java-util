package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

/**
 * Tests for {@link OffsetDateTimeConversions#toZonedDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toZonedDateTime_10_SBTest {

    @Test
    public void testToZonedDateTime() {
        // ----- happy path ----------------------------------------------------
        ZoneId targetZone = ZoneId.of("Europe/Paris");
        // Use a deep‑stubbed mock so we can stub getOptions().getZoneId()
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(targetZone);

        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);

        ZonedDateTime actual = OffsetDateTimeConversions.toZonedDateTime(offsetDateTime, converter);
        ZonedDateTime expected = offsetDateTime.toInstant().atZone(targetZone);

        assertEquals("The converted ZonedDateTime should match the expected value",
                expected, actual);

        // ----- error handling ------------------------------------------------
        // The method casts the input to OffsetDateTime, so a non‑OffsetDateTime
        // should result in a ClassCastException.
        try {
            OffsetDateTimeConversions.toZonedDateTime("not an OffsetDateTime", converter);
            fail("Expected ClassCastException when input is not an OffsetDateTime");
        } catch (ClassCastException ignored) {
            // Expected exception – test passes.
        }
    }
}
