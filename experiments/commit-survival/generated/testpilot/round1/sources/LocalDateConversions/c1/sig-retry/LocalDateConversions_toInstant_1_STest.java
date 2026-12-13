package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class LocalDateConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // Arrange – create a mock Converter that returns a non‑null options object
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // 1) Convert a LocalDate – should become the start‑of‑day instant at UTC
        LocalDate localDate = LocalDate.of(2020, 1, 2);
        Instant expectedFromLocalDate = localDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        // Act
        Instant actualFromLocalDate = LocalDateConversions.toInstant(localDate, mockConverter);

        // Assert
        assertEquals("LocalDate should be converted to UTC start‑of‑day Instant",
                     expectedFromLocalDate, actualFromLocalDate);

        // 2) Pass an Instant directly – should be returned unchanged (same reference)
        Instant now = Instant.now();
        Instant actualFromInstant = LocalDateConversions.toInstant(now, mockConverter);
        assertSame("Instant should be returned unchanged", now, actualFromInstant);

        // Verify that the mock Converter was never used for these simple cases
        Mockito.verifyNoInteractions(mockConverter);
    }
}
