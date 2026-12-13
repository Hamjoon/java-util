package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Date;

/**
 * Tests for {@link InstantConversions#toOffsetDateTime(Object, Converter)}.
 */
public class InstantConversions_toOffsetDateTime_3_STest {

    @Test
    public void testToOffsetDateTime() {
        // --------------------------------------------------------------
        // Arrange – a mock Converter that also returns a non‑null
        // ConverterOptions (the method under test accesses
        // converter.getOptions().getTimeZone()).
        // --------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        // The time‑zone is not used by the current test logic, but we
        // provide a sensible default to avoid NPEs.
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(null); // or ZoneId.systemDefault()

        // --------------------------------------------------------------
        // 1. Convert an Instant – should become an OffsetDateTime at UTC
        // --------------------------------------------------------------
        Instant instant = Instant.parse("2023-03-15T10:15:30Z");
        OffsetDateTime expectedFromInstant = OffsetDateTime.ofInstant(instant, ZoneOffset.UTC);
        OffsetDateTime actualFromInstant = InstantConversions.toOffsetDateTime(instant, mockConverter);
        assertEquals("Instant should be converted to OffsetDateTime at UTC",
                     expectedFromInstant, actualFromInstant);

        // --------------------------------------------------------------
        // 2. Pass an OffsetDateTime – should be returned unchanged (identity)
        // --------------------------------------------------------------
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime actualFromOffsetDateTime = InstantConversions.toOffsetDateTime(now, mockConverter);
        assertSame("OffsetDateTime input should be returned unchanged", now, actualFromOffsetDateTime);

        // --------------------------------------------------------------
        // 3. Convert a java.util.Date – should map to the same instant in UTC
        // --------------------------------------------------------------
        Date date = Date.from(instant);
        OffsetDateTime actualFromDate = InstantConversions.toOffsetDateTime(date, mockConverter);
        assertEquals("Date should be converted to the same OffsetDateTime as the Instant",
                     expectedFromInstant, actualFromDate);

        // --------------------------------------------------------------
        // 4. Convert a String – the mock Converter is asked to turn the
        //    String into an Instant, then the method should produce the
        //    corresponding OffsetDateTime.
        // --------------------------------------------------------------
        String isoString = "2023-03-15T10:15:30Z";
        Mockito.when(mockConverter.convert(isoString, Instant.class)).thenReturn(instant);
        OffsetDateTime actualFromString = InstantConversions.toOffsetDateTime(isoString, mockConverter);
        assertEquals("String should be converted via the Converter to an Instant and then to OffsetDateTime",
                     expectedFromInstant, actualFromString);
    }
}
