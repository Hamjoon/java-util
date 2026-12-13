package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

public class BigDecimalConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a BigDecimal that represents epoch seconds with a fractional part (nanoseconds)
        BigDecimal bd = new BigDecimal("1622548800.123456789"); // 2021‑06‑01T12:00:00.123456789Z

        // Mock a Converter that returns a ConverterOptions with UTC as the default zone
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(converter.getOptions()).thenReturn(options);

        // Act
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(bd, converter);

        // Assert – the conversion should yield the same instant in UTC
        OffsetDateTime expected = OffsetDateTime.ofInstant(
                Instant.ofEpochSecond(1622548800L, 123456789L),
                ZoneOffset.UTC);
        assertEquals(expected, actual);

        // Additional sanity check: null input should produce null output
        assertNull(BigDecimalConversions.toOffsetDateTime(null, converter));
    }
}
