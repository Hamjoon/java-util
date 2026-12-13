package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigInteger;
import java.util.UUID;

/**
 * Tests for {@link BigIntegerConversions#toUUID(Object, Converter)}.
 */
public class BigIntegerConversions_toUUID_2_STest {

    @Test
    public void testToUUID() {
        // Create a known UUID
        UUID original = UUID.fromString("01234567-89ab-cdef-0123-456789abcdef");
        long most = original.getMostSignificantBits();
        long least = original.getLeastSignificantBits();

        // Convert the two signed longs to unsigned BigIntegers
        BigInteger msb = unsignedLongToBigInteger(most);
        BigInteger lsb = unsignedLongToBigInteger(least);

        // Combine into a single 128‑bit BigInteger (most << 64) + least
        BigInteger combined = msb.shiftLeft(64).add(lsb);

        // Mock a Converter – the method under test does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Perform the conversion
        UUID result = BigIntegerConversions.toUUID(combined, mockConverter);

        // Verify that the UUID produced matches the original
        assertEquals("The UUID produced from the BigInteger should equal the original UUID",
                     original, result);
    }

    /**
     * Helper that treats a signed {@code long} as an unsigned 64‑bit value and returns a {@link BigInteger}
     * representing that unsigned value.
     */
    private static BigInteger unsignedLongToBigInteger(long value) {
        if (value >= 0) {
            return BigInteger.valueOf(value);
        } else {
            // value is negative → add 2^64 to get the unsigned representation
            return BigInteger.valueOf(value & Long.MAX_VALUE).setBit(63);
        }
    }
}
