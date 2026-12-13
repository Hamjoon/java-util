package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.LocalDateConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalDateConversions_toAtomicLong_7_STest {

    @Test
    public void testToAtomicLong() {
        // Arrange – a known LocalDate and a mock Converter that returns a non‑null ConverterOptions
        LocalDate date = LocalDate.of(2020, 5, 15);
        long expectedEpochDay = date.toEpochDay();   // LocalDate#toEpochDay returns the number of days since 1970‑01‑01

        // Mock the Converter and its options to avoid NPE inside the conversion method
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Act – convert the LocalDate to an AtomicLong
        AtomicLong result = LocalDateConversions.toAtomicLong(date, mockConverter);

        // Assert – the conversion yields a non‑null AtomicLong with the correct value
        assertNotNull("Result should not be null for a non‑null LocalDate", result);
        assertEquals("AtomicLong value should match the LocalDate epoch day", expectedEpochDay, result.get());

        // Also verify that a null source returns null (the method should handle null gracefully)
        assertNull("Result should be null when the source object is null",
                LocalDateConversions.toAtomicLong(null, mockConverter));
    }
}
