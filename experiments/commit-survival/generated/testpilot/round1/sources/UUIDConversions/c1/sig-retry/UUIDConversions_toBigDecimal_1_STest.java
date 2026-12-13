package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.UUID;

/**
 * Tests for {@link UUIDConversions#toBigDecimal(Object, Converter)}.
 */
public class UUIDConversions_toBigDecimal_1_STest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a known UUID value
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");

        // Expected BigDecimal: treat the UUID as a 128‑bit unsigned integer
        // most‑significant bits are always positive for this UUID, but we handle the
        // generic case by using the signed value directly.
        BigInteger most = BigInteger.valueOf(uuid.getMostSignificantBits());

        // Convert the least‑significant bits to an unsigned BigInteger.
        // If the signed long is negative we add 2^64 to obtain the unsigned value.
        BigInteger least = BigInteger.valueOf(uuid.getLeastSignificantBits());
        if (least.signum() < 0) {
            least = least.add(BigInteger.ONE.shiftLeft(64));
        }

        // Combine the two 64‑bit halves into a 128‑bit integer.
        BigInteger expectedInt = most.shiftLeft(64).add(least);
        BigDecimal expected = new BigDecimal(expectedInt);

        // Act – invoke the method under test
        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, null);

        // Assert – the conversion matches the expected value
        assertEquals(
                "Conversion of UUID to BigDecimal should match the 128‑bit integer representation",
                expected,
                actual
        );

        // Also verify that a null source returns null (no NPE)
        assertNull("Null input should produce null output", UUIDConversions.toBigDecimal(null, null));
    }
}
