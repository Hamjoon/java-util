package com.cedarsoftware.util.convert;

import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigInteger;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

/**
 * Fixed test for {@link BigIntegerConversions#toOffsetDateTime(BigInteger, Converter)}.
 * The original test passed {@code null} for the {@code Converter} argument, which caused a
 * {@code NullPointerException} because the conversion routine accesses {@code converter.getOptions()}.
 * Providing a real {@code Converter} instance resolves the issue.
 */
public class BigIntegerConversions_toOffsetDateTime_11_SBTest {

    @Test
    public void testToOffsetDateTime() {
        // a real Converter instance – it supplies the (empty) options map required by the conversion code
        Converter converter = new Converter();

        // Test a non‑zero epoch second value
        BigInteger epochSeconds = new BigInteger("1609459200"); // 2021‑01‑01T00:00:00Z
        OffsetDateTime result = BigIntegerConversions.toOffsetDateTime(epochSeconds, converter);
        OffsetDateTime expected = OffsetDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC);
        assertEquals("OffsetDateTime conversion for 1609459200 seconds", expected, result);

        // Test the epoch (zero) value
        OffsetDateTime zeroResult = BigIntegerConversions.toOffsetDateTime(BigInteger.ZERO, converter);
        OffsetDateTime zeroExpected = OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC);
        assertEquals("OffsetDateTime conversion for epoch (0 seconds)", zeroExpected, zeroResult);
    }
}
