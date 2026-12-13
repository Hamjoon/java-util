package com.cedarsoftware.util.convert;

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

        // Create a mock Converter and a mock Options (the Options object is the one that
        // actually provides the ZoneId).  This avoids trying to mock the sealed ZoneId
        // class itself.
        Converter converter = Mockito.mock(Converter.class);
        Converter.Options options = Mockito.mock(Converter.Options.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getZoneId()).thenReturn(targetZone);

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
