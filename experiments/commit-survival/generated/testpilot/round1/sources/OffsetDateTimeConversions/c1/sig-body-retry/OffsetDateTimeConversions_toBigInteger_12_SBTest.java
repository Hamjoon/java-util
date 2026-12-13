package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.time.Instant;
import java.math.BigInteger;

/**
 * Tests for {@link OffsetDateTimeConversions#toBigInteger(Object, Converter)}.
 * The test verifies that a non‑null {@code OffsetDateTime} is correctly converted
 * to a {@code BigInteger} representing the number of nanoseconds since the epoch,
 * and that a {@code null} source value results in a {@code NullPointerException}
 * (the current implementation does not accept {@code null} as input).
 */
public class OffsetDateTimeConversions_toBigInteger_12_SBTest {

    @Test
    public void testToBigInteger_nullInput_throwsNPE() {
        // The current implementation does not guard against a null source,
        // so we expect a NullPointerException.
        assertThrows(NullPointerException.class,
                () -> OffsetDateTimeConversions.toBigInteger(null, null));
    }

    @Test
    public void testToBigInteger_validOffsetDateTime() {
        // Create a deterministic OffsetDateTime (2023‑03‑15T12:34:56.123456789+02:00)
        OffsetDateTime odt = OffsetDateTime.of(
                2023, 3, 15,
                12, 34, 56, 123_456_789,
                ZoneOffset.ofHours(2));

        // Expected Instant (UTC) = 2023‑03‑15T10:34:56.123456789Z
        Instant expectedInstant = odt.toInstant();

        // Expected BigInteger = epoch seconds * 1_000_000_000 + nanos
        BigInteger expected = BigInteger.valueOf(expectedInstant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(expectedInstant.getNano()));

        // Perform the conversion using the method under test
        BigInteger actual = OffsetDateTimeConversions.toBigInteger(odt, null);

        // Verify the result matches the expected value
        assertEquals("OffsetDateTime should be converted to the correct nanosecond count",
                expected, actual);
    }
}
