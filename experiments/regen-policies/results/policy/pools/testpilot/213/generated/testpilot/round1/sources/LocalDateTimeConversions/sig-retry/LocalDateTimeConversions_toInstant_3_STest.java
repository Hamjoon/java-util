package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

/**
 * Tests for {@link LocalDateTimeConversions#toInstant(Object, Converter)}.
 */
public class LocalDateTimeConversions_toInstant_3_STest {

    @Test
    public void testToInstant() {
        // Arrange: a LocalDateTime that we want to convert to an Instant
        LocalDateTime source = LocalDateTime.of(2023, 5, 10, 12, 30, 45);
        // The Instant we expect the conversion to produce
        Instant expected = Instant.parse("2023-05-10T12:30:45Z");

        // Mock a Converter that will be asked to perform the conversion
        Converter mockConverter = Mockito.mock(Converter.class);
        // Mock the ConverterOptions so that getZoneId() does not return null
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.of("UTC"));

        // Define the mock behaviour: when asked to convert the LocalDateTime to Instant,
        // it returns the pre‑defined expected Instant.
        Mockito.when(mockConverter.convert(source, Instant.class)).thenReturn(expected);

        // Act: invoke the method under test
        Instant actual = LocalDateTimeConversions.toInstant(source, mockConverter);

        // Assert: the result matches the expected Instant
        assertEquals("The Instant returned by toInstant should match the mock's result",
                     expected, actual);
        // Verify that the converter was used exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(source, Instant.class);
    }
}
