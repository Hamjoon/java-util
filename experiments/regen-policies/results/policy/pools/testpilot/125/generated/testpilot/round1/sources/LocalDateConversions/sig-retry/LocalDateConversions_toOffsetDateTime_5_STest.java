package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link LocalDateConversions#toOffsetDateTime(Object, Converter)}.
 */
public class LocalDateConversions_toOffsetDateTime_5_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a LocalDate that we will convert
        LocalDate source = LocalDate.of(2023, 5, 17);

        // Mock Converter and its options so that a non‑null time‑zone is supplied
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getTimeZone()).thenReturn(ZoneOffset.UTC);

        // Act – perform the conversion
        OffsetDateTime actual = LocalDateConversions.toOffsetDateTime(source, mockConverter);

        // Assert – the conversion should produce an OffsetDateTime at midnight UTC
        OffsetDateTime expected = OffsetDateTime.of(source, LocalTime.MIDNIGHT, ZoneOffset.UTC);
        assertEquals("The OffsetDateTime produced from a LocalDate should be midnight UTC",
                     expected, actual);
    }
}
