package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class LocalDateConversions_toBigDecimal_13_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known LocalDate and a mock Converter that returns a non‑null ConverterOptions
        LocalDate date = LocalDate.of(2020, 1, 2);
        Converter mockConverter = mock(Converter.class);
        ConverterOptions mockOptions = mock(ConverterOptions.class);

        // Stub the converter to return the mocked options, and the options to return a ZoneId
        when(mockConverter.getOptions()).thenReturn(mockOptions);
        when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());

        // Act – convert the LocalDate to BigDecimal
        BigDecimal result = LocalDateConversions.toBigDecimal(date, mockConverter);

        // Assert – the conversion should yield the epoch‑day value as a BigDecimal
        BigDecimal expected = BigDecimal.valueOf(date.toEpochDay());
        assertEquals("LocalDate should be converted to its epoch‑day as BigDecimal", expected, result);

        // Additional edge‑case checks (still within the same @Test method)

        // Null input should return null
        assertNull("Null source should produce null",
                LocalDateConversions.toBigDecimal(null, mockConverter));

        // Non‑LocalDate input should also return null (method is specific to LocalDate)
        assertNull("Non‑LocalDate source should produce null",
                LocalDateConversions.toBigDecimal("2020-01-02", mockConverter));
    }
}
