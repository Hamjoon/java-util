package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

/**
 * Tests for {@link InstantConversions#toLocalDateTime(Object, Converter)}.
 */
public class InstantConversions_toLocalDateTime_13_SBTest {

    @Test
    public void testToLocalDateTime() {
        // Arrange: a known instant and the expected ZonedDateTime
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        ZonedDateTime expectedZdt = instant.atZone(ZoneId.of("UTC"));
        LocalDateTime expectedLdt = expectedZdt.toLocalDateTime();

        // Mock a Converter that will return the expected ZonedDateTime when asked
        Converter mockConverter = mock(Converter.class);
        // Mock the ConverterOptions so that getZoneId() does not return null
        ConverterOptions mockOptions = mock(ConverterOptions.class);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));
        when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Stub the conversion from Instant to ZonedDateTime
        when(mockConverter.convert(instant, ZonedDateTime.class)).thenReturn(expectedZdt);

        // Act: invoke the method under test
        LocalDateTime actual = InstantConversions.toLocalDateTime(instant, mockConverter);

        // Assert: the result matches the expected LocalDateTime
        assertEquals("The LocalDateTime should be derived from the mocked ZonedDateTime",
                     expectedLdt, actual);

        // Verify that the converter was used exactly once with the correct arguments
        verify(mockConverter, times(1)).convert(instant, ZonedDateTime.class);
        verify(mockConverter, times(1)).getOptions();
        verifyNoMoreInteractions(mockConverter, mockOptions);
    }
}
