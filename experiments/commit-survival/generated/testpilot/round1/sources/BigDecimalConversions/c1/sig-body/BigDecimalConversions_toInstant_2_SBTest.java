package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.mockito.Mockito;

public class BigDecimalConversions_toInstant_2_SBTest {

    @Test
    public void testToInstant() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Whole‑second value
        BigDecimal wholeSeconds = new BigDecimal("1622547801");
        Instant expectedWhole = Instant.ofEpochSecond(1622547801L);
        Instant actualWhole = BigDecimalConversions.toInstant(wholeSeconds, mockConverter);
        assertEquals("Instant for whole seconds should match", expectedWhole, actualWhole);

        // 2) Fractional seconds with exactly 9 decimal places
        BigDecimal fractionalSeconds = new BigDecimal("1622547801.123456789");
        Instant expectedFraction = Instant.ofEpochSecond(1622547801L, 123456789L);
        Instant actualFraction = BigDecimalConversions.toInstant(fractionalSeconds, mockConverter);
        assertEquals("Instant for fractional seconds (9 digits) should match", expectedFraction, actualFraction);

        // 3) Fractional seconds with more than 9 decimal places (extra digits are truncated)
        BigDecimal extraPrecision = new BigDecimal("1.123456789123");
        Instant expectedTruncated = Instant.ofEpochSecond(1L, 123456789L); // .123456789123 → 123456789 ns (truncated)
        Instant actualTruncated = BigDecimalConversions.toInstant(extraPrecision, mockConverter);
        assertEquals("Instant should truncate nanoseconds beyond 9 digits", expectedTruncated, actualTruncated);
    }
}
