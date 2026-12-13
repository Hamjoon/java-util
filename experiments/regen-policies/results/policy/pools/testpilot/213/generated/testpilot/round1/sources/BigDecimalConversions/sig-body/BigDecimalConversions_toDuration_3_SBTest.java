package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Duration;
import org.mockito.Mockito;

public class BigDecimalConversions_toDuration_3_SBTest {

    @Test
    public void testToDuration() {
        // Arrange – a value with fractional seconds (more than 9 decimal places to verify truncation)
        BigDecimal bd = new BigDecimal("123.456789123456");
        // The implementation truncates after 9 decimal places:
        // seconds = 123, nanos = 0.456789123 * 1_000_000_000 = 456_789_123
        Duration expected = Duration.ofSeconds(123L, 456_789_123L);

        // A mock Converter is supplied even though the method does not use it.
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act
        Duration actual = BigDecimalConversions.toDuration(bd, mockConverter);

        // Assert – the result matches the expected Duration
        assertEquals("Duration should be calculated from the BigDecimal value", expected, actual);

        // Additional sanity check: an integer‑only BigDecimal yields zero nanos
        BigDecimal whole = new BigDecimal("10");
        Duration expectedWhole = Duration.ofSeconds(10L, 0L);
        Duration actualWhole = BigDecimalConversions.toDuration(whole, mockConverter);
        assertEquals("Whole seconds should produce zero nanos", expectedWhole, actualWhole);
    }
}
