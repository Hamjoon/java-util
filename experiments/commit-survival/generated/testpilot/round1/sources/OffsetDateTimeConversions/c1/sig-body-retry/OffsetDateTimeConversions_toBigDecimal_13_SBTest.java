package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.math.BigDecimal;

/**
 * Tests the {@code OffsetDateTimeConversions.toBigDecimal(Object, Converter)} method.
 *
 * The current implementation of {@code OffsetDateTimeConversions.toBigDecimal}
 * converts the supplied {@link OffsetDateTime} to an {@link java.time.Instant}
 * and then returns the epoch‑second value as a {@link BigDecimal} with a scale
 * of nine (nanosecond precision).  The test therefore verifies that exact
 * value rather than trying to mock the {@link Converter} (the converter is
 * not consulted by the implementation).
 */
public class OffsetDateTimeConversions_toBigDecimal_13_SBTest {

    @Test
    public void testToBigDecimal() {
        // ----- Arrange -------------------------------------------------------
        // Create a deterministic OffsetDateTime instance.
        OffsetDateTime offsetDateTime = OffsetDateTime.of(
                2023, 5, 10,               // year, month, day
                12, 34, 56, 0,            // hour, minute, second, nano
                ZoneOffset.UTC);          // UTC offset

        // Expected value: epoch seconds with a scale of 9 (nanosecond precision).
        // 2023‑05‑10T12:34:56Z corresponds to epoch second 1683722096.
        BigDecimal expected = new BigDecimal("1683722096.000000000");

        // ----- Act -----------------------------------------------------------
        // The second argument (Converter) is not used by the current implementation,
        // but the method signature requires it, so we pass {@code null}.
        BigDecimal actual = OffsetDateTimeConversions.toBigDecimal(offsetDateTime, null);

        // ----- Assert --------------------------------------------------------
        assertEquals("The conversion should return the epoch‑second value with nanosecond scale",
                     expected, actual);
    }
}
