package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import static org.junit.Assert.assertEquals;

public class BigDecimalConversions_toOffsetDateTime_8_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a BigDecimal representing epoch seconds with nanosecond fraction
        // 1622548800 seconds = 2021-06-01T12:00:00Z
        // .123456789 seconds = 123,456,789 nanoseconds
        BigDecimal epochDecimal = new BigDecimal("1622548800.123456789");

        // Mock the Converter and its options so that a non‑null ZoneId is supplied
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Act
        OffsetDateTime result = BigDecimalConversions.toOffsetDateTime(epochDecimal, mockConverter);

        // Expected OffsetDateTime in UTC
        OffsetDateTime expected = OffsetDateTime.ofInstant(
                Instant.ofEpochSecond(1622548800L, 123456789L),
                ZoneOffset.UTC);

        // Assert
        assertEquals("The converted OffsetDateTime should match the expected value", expected, result);
    }
}
