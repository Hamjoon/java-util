package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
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
        BigInteger most = BigInteger.valueOf(uuid.getMostSignificantBits());
        // shift the most‑significant bits left by 64 and add the least‑significant bits
        BigInteger expectedInt = most.shiftLeft(64).add(BigInteger.valueOf(uuid.getLeastSignificantBits()));
        BigDecimal expected = new BigDecimal(expectedInt);

        // Act – invoke the method under test
        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, null);

        // Assert – the conversion matches the expected value
        assertEquals("Conversion of UUID to BigDecimal should match the 128‑bit integer representation",
                     expected, actual);

        // Also verify that a null source returns null (no NPE)
        assertNull("Null input should produce null output", UUIDConversions.toBigDecimal(null, null));
    }
}
