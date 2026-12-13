package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

public class BigDecimalConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange – a BigDecimal that represents epoch seconds with a fractional part (nanoseconds)
        BigDecimal bd = new BigDecimal("1622548800.123456789"); // 2021‑06‑01T12:00:00.123456789Z
        Converter converter = Mockito.mock(Converter.class); // not used by the method under test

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
