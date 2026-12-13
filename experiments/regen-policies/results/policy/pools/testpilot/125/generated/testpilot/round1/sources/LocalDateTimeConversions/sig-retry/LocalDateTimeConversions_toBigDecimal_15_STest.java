package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalDateTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalDateTimeConversions_toBigDecimal_15_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter that will be used only for non‑LocalDateTime values
        Converter mockConverter = Mockito.mock(Converter.class);
        // Stub the options to avoid NPE inside the conversion logic
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneId.systemDefault());
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Stub the conversion of a String to BigDecimal
        Mockito.when(mockConverter.convert("123.45", BigDecimal.class))
               .thenReturn(new BigDecimal("123.45"));

        // Act – convert a LocalDateTime (epoch start) – should not delegate to the Converter
        LocalDateTime epoch = LocalDateTime.of(1970, 1, 1, 0, 0, 0);
        BigDecimal fromLdt = LocalDateTimeConversions.toBigDecimal(epoch, mockConverter);

        // Assert – the result must be zero and the mock must not have been invoked for the LocalDateTime
        assertEquals(BigDecimal.ZERO, fromLdt);
        Mockito.verify(mockConverter, Mockito.never())
               .convert(Mockito.eq(epoch), Mockito.any());

        // Act – convert a non‑LocalDateTime value (String) – should delegate to the Converter
        BigDecimal fromString = LocalDateTimeConversions.toBigDecimal("123.45", mockConverter);

        // Assert – the delegated conversion result is returned and the mock is called exactly once
        assertEquals(new BigDecimal("123.45"), fromString);
        Mockito.verify(mockConverter, Mockito.times(1))
               .convert("123.45", BigDecimal.class);
    }
}
