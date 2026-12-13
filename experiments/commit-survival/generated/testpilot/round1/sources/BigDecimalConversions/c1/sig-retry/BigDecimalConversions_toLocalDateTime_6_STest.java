package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class BigDecimalConversions_toLocalDateTime_6_STest {

    @Test
    public void testToLocalDateTime() {
        // 2021‑01‑01T00:00:00Z expressed as epoch seconds
        BigDecimal epochSeconds = new BigDecimal("1609459200");

        // Mock the Converter and its options so that a non‑null ZoneId is supplied
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        LocalDateTime actual = BigDecimalConversions.toLocalDateTime(epochSeconds, mockConverter);
        LocalDateTime expected = LocalDateTime.ofEpochSecond(1609459200L, 0, ZoneOffset.UTC);

        assertEquals(
                "The conversion from BigDecimal epoch seconds to LocalDateTime should match the expected UTC value",
                expected,
                actual);
    }
}
