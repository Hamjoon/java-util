package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.DateUtilities;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_SBTest {

    @Test
    public void testToZonedDateTime() {
        // ------------------------------------------------------------
        // Arrange – a mock Converter that supplies a known ZoneId (UTC)
        // ------------------------------------------------------------
        // Mock the Options object (the type returned by Converter#getOptions())
        Options options = Mockito.mock(Options.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Mock the Converter and make it return the mocked Options
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // ------------------------------------------------------------
        // Act & Assert – string that already contains a zone
        // ------------------------------------------------------------
        String withZone = "2023-01-02T15:30:00Z";
        ZonedDateTime expectedWithZone = ZonedDateTime.parse(withZone);
        ZonedDateTime actualWithZone = StringConversions.toZonedDateTime(withZone, converter);
        assertEquals("ZonedDateTime should be parsed correctly when zone is present",
                expectedWithZone, actualWithZone);

        // ------------------------------------------------------------
        // Act & Assert – string without an explicit zone, should be interpreted
        // using the Converter's ZoneId (UTC)
        // ------------------------------------------------------------
        String withoutZone = "2023-01-02T15:30:00";
        ZonedDateTime expectedWithoutZone = ZonedDateTime.of(2023, 1, 2,
                15, 30, 0, 0, ZoneId.of("UTC"));
        ZonedDateTime actualWithoutZone = StringConversions.toZonedDateTime(withoutZone, converter);
        assertEquals("ZonedDateTime should be parsed using the Converter's ZoneId when no zone is present",
                expectedWithoutZone, actualWithoutZone);
    }
}
