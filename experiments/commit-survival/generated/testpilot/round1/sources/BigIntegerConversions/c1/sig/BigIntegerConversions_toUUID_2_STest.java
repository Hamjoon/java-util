package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.UUID;

/**
 * Tests for {@link BigIntegerConversions#toUUID(Object, Converter)}.
 */
public class BigIntegerConversions_toUUID_2_STest {

    @Test
    public void testToUUID() {
        // Prepare known most‑significant and least‑significant bits for the UUID
        long mostSigBits = 0x0123456789ABCDEFL;
        long leastSigBits = 0xFEDCBA9876543210L;

        // Build a 16‑byte big‑endian representation of the 128‑bit value
        byte[] uuidBytes = new byte[16];
        for (int i = 0; i < 8; i++) {
            uuidBytes[i] = (byte) (mostSigBits >>> (56 - 8 * i));
            uuidBytes[8 + i] = (byte) (leastSigBits >>> (56 - 8 * i));
        }

        // Create a positive BigInteger from the byte array (unsigned 128‑bit integer)
        BigInteger bigInt = new BigInteger(1, uuidBytes);

        // Convert using the method under test (converter argument is not used for this conversion)
        UUID result = BigIntegerConversions.toUUID(bigInt, null);

        // Verify that the UUID matches the expected most/least bits
        UUID expected = new UUID(mostSigBits, leastSigBits);
        assertEquals("Converted UUID does not match expected value", expected, result);
    }
}
