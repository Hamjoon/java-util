package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verifyZeroInteractions;

public class BigDecimalConversions_toInstant_2_STest {

    @Test
    public void testToInstant() {
        // Arrange: a BigDecimal representing epoch seconds with fractional nanoseconds
        BigDecimal source = new BigDecimal("1609459200.123456789"); // 2021‑01‑01T00:00:00Z + 123,456,789 ns
        Instant expected = Instant.ofEpochSecond(1609459200L, 123456789L);

        // A mock Converter – it should not be used because the source is already a BigDecimal
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the conversion
        Instant actual = BigDecimalConversions.toInstant(source, mockConverter);

        // Assert: the Instant matches the expected value
        assertEquals(expected, actual);

        // Verify that the mock Converter was never called
        verifyZeroInteractions(mockConverter);
    }
}
