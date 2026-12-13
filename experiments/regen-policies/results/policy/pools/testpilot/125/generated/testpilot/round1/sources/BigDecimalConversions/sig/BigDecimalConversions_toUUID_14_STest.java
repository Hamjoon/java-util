package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link BigDecimalConversions#toUUID(Object, Converter)}.
 */
public class BigDecimalConversions_toUUID_14_STest {

    @Test
    public void testToUUID() {
        // Create a random UUID to use as the reference value
        UUID original = UUID.randomUUID();

        // Convert the UUID's two long components into an unsigned 128‑bit integer
        BigInteger most = unsignedBigIntFromLong(original.getMostSignificantBits());
        BigInteger least = unsignedBigIntFromLong(original.getLeastSignificantBits());
        BigInteger combined = most.shiftLeft(64).or(least);

        // Create a BigDecimal that holds the 128‑bit integer
        BigDecimal decimal = new BigDecimal(combined);

        // The Converter argument is not used by the implementation, but we provide a mock to satisfy the signature
        Converter mockConverter = Mockito.mock(Converter.class);

        // Convert the BigDecimal back to a UUID and verify it matches the original
        UUID fromDecimal = BigDecimalConversions.toUUID(decimal, mockConverter);
        assertEquals("UUID converted from BigDecimal should equal the original", original, fromDecimal);

        // Also verify that a String representation of the UUID is handled correctly
        UUID fromString = BigDecimalConversions.toUUID(original.toString(), mockConverter);
        assertEquals("UUID converted from its String representation should equal the original", original, fromString);
    }

    /**
     * Helper that treats a signed {@code long} as an unsigned 64‑bit value and returns a {@link BigInteger}
     * representing that unsigned value.
     */
    private static BigInteger unsignedBigIntFromLong(long value) {
        if (value >= 0) {
            return BigInteger.valueOf(value);
        } else {
            // value is negative → interpret as unsigned by adding 2^64
            return BigInteger.valueOf(value).add(BigInteger.ONE.shiftLeft(64));
        }
    }
}
