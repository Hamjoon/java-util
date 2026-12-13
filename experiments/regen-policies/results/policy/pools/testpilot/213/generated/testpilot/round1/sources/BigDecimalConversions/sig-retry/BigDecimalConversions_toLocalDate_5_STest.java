package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class BigDecimalConversions_toLocalDate_5_STest {

    @Test
    public void testToLocalDate() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // The Converter implementation expects a non‑null ConverterOptions instance.
        // Provide a simple, fully‑initialised options object so that calls to
        // mockConverter.getOptions().getZoneId() do not throw NPE.
        ConverterOptions options = new ConverterOptions();
        options.setZoneId(ZoneId.systemDefault());   // any sensible default zone
        Mockito.when(mockConverter.getOptions()).thenReturn(options);

        // 1) Direct conversion from BigDecimal (epoch day) – should NOT use the Converter
        BigDecimal epochZero = BigDecimal.ZERO; // 1970‑01‑01
        LocalDate expectedZero = LocalDate.ofEpochDay(0);
        LocalDate actualZero = BigDecimalConversions.toLocalDate(epochZero, mockConverter);
        assertEquals("BigDecimal zero should map to 1970-01-01", expectedZero, actualZero);
        // verify that the converter was never invoked for a BigDecimal input
        Mockito.verify(mockConverter, Mockito.never()).convert(any(), any());

        // 2) Fallback conversion when the source is NOT a BigDecimal – should delegate to Converter
        String dateString = "2000-01-01";
        LocalDate expectedDate = LocalDate.of(2000, 1, 1);
        // stub the mock to return the expected date when asked to convert the string
        Mockito.when(mockConverter.convert(eq(dateString), eq(LocalDate.class))).thenReturn(expectedDate);

        LocalDate actualDate = BigDecimalConversions.toLocalDate(dateString, mockConverter);
        assertEquals("Non‑BigDecimal input should be delegated to the Converter", expectedDate, actualDate);
        // verify that the converter was called exactly once with the correct arguments
        Mockito.verify(mockConverter, Mockito.times(1)).convert(eq(dateString), eq(LocalDate.class));
    }
}
