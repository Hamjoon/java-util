package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;
import java.math.BigDecimal;
import java.math.BigInteger;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toUUID(Object, Converter)}.
 */
public class BigDecimalConversions_toUUID_14_STest {

    @Test
    public void testToUUID() {
        // Arrange – a mock Converter (the method under test does not depend on it for these cases)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Convert from a BigDecimal that represents the UUID's 128‑bit value
        UUID expected = UUID.randomUUID();

        // Convert the UUID to a 128‑bit integer (big‑endian) and then to a BigDecimal
        BigInteger uuidAsBigInt = new BigInteger(
                expected.getMostSignificantBits() + "" + expected.getLeastSignificantBits(),
                10);
        // The above concatenation works because both parts are signed; to get the exact 128‑bit
        // unsigned value we use the standard two‑long approach:
        uuidAsBigInt = (new BigInteger(1, toBytes(expected)));

        BigDecimal uuidAsBigDecimal = new BigDecimal(uuidAsBigInt);

        UUID fromBigDecimal = BigDecimalConversions.toUUID(uuidAsBigDecimal, mockConverter);
        assertEquals("BigDecimal representation should be parsed to the same UUID", expected, fromBigDecimal);

        // 2. Convert from an actual UUID instance (should be returned unchanged)
        UUID fromUuid = BigDecimalConversions.toUUID(expected, mockConverter);
        assertSame("Passing a UUID should return the same instance", expected, fromUuid);

        // 3. Convert from null (should return null)
        assertNull("Null input should produce null output", BigDecimalConversions.toUUID(null, mockConverter));
    }

    /**
     * Helper that converts a UUID into a 16‑byte array (big‑endian) suitable for creating an unsigned
     * {@link BigInteger}.
     */
    private static byte[] toBytes(UUID uuid) {
        byte[] bytes = new byte[16];
        long msb = uuid.getMostSignificantBits();
        long lsb = uuid.getLeastSignificantBits();
        for (int i = 0; i < 8; i++) {
            bytes[i] = (byte) (msb >>> (8 * (7 - i)));
        }
        for (int i = 8; i < 16; i++) {
            bytes[i] = (byte) (lsb >>> (8 * (15 - i)));
        }
        return bytes;
    }
}
