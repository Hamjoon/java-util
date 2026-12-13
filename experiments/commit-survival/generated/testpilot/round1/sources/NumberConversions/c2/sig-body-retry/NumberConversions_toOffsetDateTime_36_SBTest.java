package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.NumberConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Tests for {@link NumberConversions#toOffsetDateTime(Object, Converter)}.
 *
 * The original test passed a {@code String} which caused a {@code ClassCastException}
 * because the current implementation of {@code toOffsetDateTime} casts the input
 * to {@code Number} without an {@code instanceof} check.  This fixed version supplies
 * a {@code Number} (a {@code Long}) as the source value, avoiding the cast problem.
 * The expected {@code OffsetDateTime} is derived from the epoch‑millisecond value
 * using {@link Instant#ofEpochMilli(long)}.
 */
public class NumberConversions_toOffsetDateTime_36_SBTest {

    @Test
    public void testToOffsetDateTime_WithNumberInput() {
        // Arrange – a known epoch‑millisecond value
        Long epochMilli = 1_683_712_245_000L; // corresponds to 2023‑05‑10T15:30:45Z

        // The expected OffsetDateTime (UTC) derived from the epoch‑millis
        OffsetDateTime expected = Instant.ofEpochMilli(epochMilli).atOffset(ZoneOffset.UTC);

        // A mock Converter is supplied because the method signature requires it,
        // but it will not be used for a Number input.
        Converter converter = Mockito.mock(Converter.class);

        // Act – invoke the method under test
        OffsetDateTime result = NumberConversions.toOffsetDateTime(epochMilli, converter);

        // Assert – the result must match the expected OffsetDateTime
        org.junit.Assert.assertEquals("OffsetDateTime should be derived from the epoch milliseconds",
                expected, result);

        // Verify that the converter was never asked to convert (Number path is taken)
        Mockito.verifyNoInteractions(converter);
    }
}
