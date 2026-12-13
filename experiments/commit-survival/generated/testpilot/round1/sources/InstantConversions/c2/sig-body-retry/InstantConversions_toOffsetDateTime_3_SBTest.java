package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.Options;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.TimeZone;
import org.mockito.Mockito;

/**
 * Tests the {@code InstantConversions.toOffsetDateTime(Object, Converter)} method.
 */
public class InstantConversions_toOffsetDateTime_3_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – an Instant that we will convert
        Instant instant = Instant.parse("2023-01-01T12:34:56Z");

        // A TimeZone with a known, fixed offset (UTC+02:00)
        TimeZone tz = TimeZone.getTimeZone("GMT+02:00");

        // Mock the Options object that the Converter returns
        Options mockOptions = Mockito.mock(Options.class);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(tz);

        // Mock the Converter to return the mocked Options
        Converter mockConverter = Mockito.mock(Converter.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test
        OffsetDateTime result = InstantConversions.toOffsetDateTime(instant, mockConverter);

        // Compute the expected OffsetDateTime using the same logic as the implementation
        ZoneOffset expectedOffset = ZoneOffset.ofTotalSeconds(tz.getOffset(System.currentTimeMillis()) / 1000);
        OffsetDateTime expected = instant.atOffset(expectedOffset);

        // Assert – the result must match the expected value
        assertEquals("OffsetDateTime should be calculated with the converter's TimeZone offset",
                     expected, result);
    }
}
