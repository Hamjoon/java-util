package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import java.math.BigInteger;
import java.util.UUID;
import static org.junit.Assert.*;

public class BigIntegerConversions_toUUID_2_SBTest {

    @Test
    public void testToUUID() {
        // 1. Normal conversion – a known UUID
        UUID original = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Convert the UUID to a positive 128‑bit BigInteger (hex without dashes)
        BigInteger asBigInt = new BigInteger(original.toString().replace("-", ""), 16);
        UUID converted = BigIntegerConversions.toUUID(asBigInt, null);
        assertEquals("UUID should be reconstructed from its BigInteger representation", original, converted);

        // 2. Edge case – zero value should map to the nil UUID
        UUID zeroUuid = BigIntegerConversions.toUUID(BigInteger.ZERO, null);
        assertEquals("Zero BigInteger must map to the nil UUID",
                new UUID(0L, 0L), zeroUuid);

        // 3. Negative value must cause IllegalArgumentException
        try {
            BigIntegerConversions.toUUID(BigInteger.valueOf(-1), null);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertTrue("Exception message should mention negativity",
                    e.getMessage().contains("negative"));
        }
    }
}
