package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetDateTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.Date;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link OffsetDateTimeConversions#toLocalDateTime(Object, Converter)}.
 */
public class OffsetDateTimeConversions_toLocalDateTime_7_STest {

    @Test
    public void testToLocalDateTime() {
        // -----------------------------------------------------------------
        // Prepare a mock Converter that safely handles the getOptions() call
        // (the method under test invokes getOptions() even when the converter
        // is not needed for the actual conversion).  For the cases where the
        // converter is required we also stub the convert(...) method.
        // -----------------------------------------------------------------
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(Collections.emptyMap());

        // -----------------------------------------------------------------
        // 1. Direct OffsetDateTime input – the converter should be ignored,
        //    but it must still be non‑null to avoid NPE.
        // -----------------------------------------------------------------
        OffsetDateTime odt = OffsetDateTime.of(2023, 5, 10, 15, 30, 45, 0, ZoneOffset.ofHours(2));
        LocalDateTime expectedFromOdt = odt.toLocalDateTime();
        LocalDateTime actualFromOdt = OffsetDateTimeConversions.toLocalDateTime(odt, mockConverter);
        assertEquals("Conversion from OffsetDateTime should drop the offset", expectedFromOdt, actualFromOdt);

        // -----------------------------------------------------------------
        // 2. String input that can be parsed as an OffsetDateTime.
        // -----------------------------------------------------------------
        String isoString = "2023-05-10T15:30:45+02:00";
        LocalDateTime expectedFromString = OffsetDateTime.parse(isoString).toLocalDateTime();
        LocalDateTime actualFromString = OffsetDateTimeConversions.toLocalDateTime(isoString, mockConverter);
        assertEquals("Conversion from ISO‑8601 string should produce the same LocalDateTime",
                     expectedFromString, actualFromString);

        // -----------------------------------------------------------------
        // 3. Non‑OffsetDateTime input that requires the Converter.
        //    Simulate conversion of a java.util.Date to OffsetDateTime via the mock.
        // -----------------------------------------------------------------
        Date epochDate = new Date(0L); // 1970‑01‑01T00:00:00Z
        OffsetDateTime convertedOdt = OffsetDateTime.ofInstant(Instant.ofEpochMilli(0L), ZoneOffset.UTC);
        Mockito.when(mockConverter.convert(epochDate, OffsetDateTime.class)).thenReturn(convertedOdt);

        LocalDateTime expectedFromDate = convertedOdt.toLocalDateTime();
        LocalDateTime actualFromDate = OffsetDateTimeConversions.toLocalDateTime(epochDate, mockConverter);
        assertEquals("Conversion via Converter should yield the LocalDateTime from the mocked OffsetDateTime",
                     expectedFromDate, actualFromDate);

        // Verify that the mock was used exactly as expected.
        Mockito.verify(mockConverter).convert(epochDate, OffsetDateTime.class);
    }
}
