package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.Duration;

import static org.junit.Assert.*;

public class BigDecimalConversions_toDuration_3_STest {

    @Test
    public void testToDuration() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);
        BigDecimal decimalSeconds = new BigDecimal("123.456789"); // 123 seconds + 0.456789 fraction

        // Act
        Duration result = BigDecimalConversions.toDuration(decimalSeconds, mockConverter);

        // Assert – normal conversion
        Duration expected = Duration.ofSeconds(123, 456_789_000); // 0.456789 * 1_000_000_000 = 456,789,000 ns
        assertNotNull("Resulting Duration should not be null", result);
        assertEquals("Duration conversion from BigDecimal is incorrect", expected, result);
    }

    @Test
    public void testToDurationWithNullInput() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act & Assert – null input should throw NullPointerException (method is not null‑safe)
        try {
            BigDecimalConversions.toDuration(null, mockConverter);
            fail("Expected NullPointerException when passing null to toDuration");
        } catch (NullPointerException expected) {
            // Expected exception
        }
    }
}
