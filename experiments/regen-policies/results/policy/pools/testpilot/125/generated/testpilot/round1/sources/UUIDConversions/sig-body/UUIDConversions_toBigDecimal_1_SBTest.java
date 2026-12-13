package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

import static org.junit.Assert.assertEquals;

public class UUIDConversions_toBigDecimal_1_SBTest {

    @Test
    public void testToBigDecimal() {
        // A deterministic UUID for testing
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");

        // Convert the UUID to a unsigned 128‑bit integer (BigInteger)
        BigInteger most = BigInteger.valueOf(uuid.getMostSignificantBits());
        BigInteger least = BigInteger.valueOf(uuid.getLeastSignificantBits());

        // The least‑significant bits must be treated as unsigned.
        if (least.signum() < 0) {
            least = least.add(BigInteger.ONE.shiftLeft(64));
        }

        BigInteger expectedBigInt = most.shiftLeft(64).add(least);
        BigDecimal expected = new BigDecimal(expectedBigInt);

        // Call the method under test
        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, null);

        // Verify that the conversion matches the manually‑computed value
        assertEquals("UUID should be converted to the correct BigDecimal representation",
                expected, actual);
    }
}
