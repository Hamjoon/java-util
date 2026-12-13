package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class BigDecimalConversions_toOffsetDateTime_7_STest {

    @Test
    public void testToOffsetDateTime() {
        // Arrange: a BigDecimal that represents epoch seconds with a fractional part (nanoseconds)
        BigDecimal source = new BigDecimal("1622548800.123456789"); // 2021‑06‑01T12:00:00.123456789Z

        // Mock a Converter that returns a ConverterOptions with a UTC ZoneId
        Converter mockConverter = Mockito.mock(Converter.class);
        ConverterOptions mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockOptions.getZoneId()).thenReturn(ZoneOffset.UTC);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);

        // Expected OffsetDateTime (UTC) built from the same epoch second / nanosecond values
        long expectedSeconds = 1622548800L;
        int expectedNanos = 123_456_789;
        OffsetDateTime expected = OffsetDateTime.ofInstant(
                Instant.ofEpochSecond(expectedSeconds, expectedNanos),
                ZoneOffset.UTC);

        // Act: invoke the conversion method
        OffsetDateTime actual = BigDecimalConversions.toOffsetDateTime(source, mockConverter);

        // Assert: the conversion yields the exact same instant and offset
        assertNotNull("Result should not be null", actual);
        assertEquals("OffsetDateTime should match the expected value", expected, actual);
        assertEquals("Epoch second should be preserved", expectedSeconds, actual.toInstant().getEpochSecond());
        assertEquals("Nanosecond fraction should be preserved", expectedNanos, actual.getNano());
    }
}
