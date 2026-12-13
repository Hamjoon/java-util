package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.StringConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.ZonedDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link StringConversions#toZonedDateTime(Object, Converter)}.
 */
public class StringConversions_toZonedDateTime_33_SBTest {

    @Test
    public void testToZonedDateTime() {
        // Arrange: a well‑formed ISO‑8601 date‑time string and a mock Converter that supplies a UTC ZoneId.
        String isoString = "2023-01-02T03:04:05Z";
        ZonedDateTime expected = ZonedDateTime.parse(isoString);

        // Create a mock Converter with deep stubs so we can stub getOptions().getZoneId().
        Converter converter = Mockito.mock(Converter.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(converter.getOptions().getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Act: invoke the method under test.
        ZonedDateTime actual = StringConversions.toZonedDateTime(isoString, converter);

        // Assert: the returned ZonedDateTime matches the expected value.
        assertEquals("The parsed ZonedDateTime should match the expected value", expected, actual);
    }
}
