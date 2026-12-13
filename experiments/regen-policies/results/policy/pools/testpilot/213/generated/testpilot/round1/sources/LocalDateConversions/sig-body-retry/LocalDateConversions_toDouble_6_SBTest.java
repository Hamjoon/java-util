package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZoneId;

/**
 * Tests for {@link LocalDateConversions#toDouble(Object, Converter)}.
 */
public class LocalDateConversions_toDouble_6_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – a known LocalDate and a mock Converter that returns the expected Instant.
        LocalDate epochDate = LocalDate.of(1970, 1, 1);
        LocalDate arbitraryDate = LocalDate.of(2020, 1, 1);

        // Expected Instants (start of day at UTC)
        Instant epochInstant = epochDate.atStartOfDay(ZoneOffset.UTC).toInstant(); // 0 ms
        Instant arbitraryInstant = arbitraryDate.atStartOfDay(ZoneOffset.UTC).toInstant();

        // Mock the Converter – it should return the Instant we calculated for the given LocalDate.
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the conversion to Instant
        Mockito.when(mockConverter.convert(epochDate, Instant.class)).thenReturn(epochInstant);
        Mockito.when(mockConverter.convert(arbitraryDate, Instant.class)).thenReturn(arbitraryInstant);
        // Stub the options to avoid NPE inside LocalDateConversions
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act – invoke the method under test for both dates.
        double epochResult = LocalDateConversions.toDouble(epochDate, mockConverter);
        double arbitraryResult = LocalDateConversions.toDouble(arbitraryDate, mockConverter);

        // Assert – the double value should be epoch seconds (millis / 1000.0).
        assertEquals(0.0, epochResult, 0.000001);
        double expectedArbitrary = arbitraryInstant.toEpochMilli() / 1000d;
        assertEquals(expectedArbitrary, arbitraryResult, 0.000001);
    }
}
