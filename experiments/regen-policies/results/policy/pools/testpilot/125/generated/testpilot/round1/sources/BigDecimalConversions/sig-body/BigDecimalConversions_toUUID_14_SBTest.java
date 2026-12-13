package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.UUID;

public class BigDecimalConversions_toUUID_14_SBTest {

    @Test
    public void testToUUID() {
        // Known UUID value
        UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        long most = expected.getMostSignificantBits();
        long least = expected.getLeastSignificantBits();

        // Build a 128‑bit BigInteger that represents the UUID bits
        BigInteger mostBI = BigInteger.valueOf(most);
        // mask least to treat it as unsigned
        BigInteger leastMask = new BigInteger("FFFFFFFFFFFFFFFF", 16);
        BigInteger leastBI = BigInteger.valueOf(least).and(leastMask);

        BigInteger uuidAsBigInt = mostBI.shiftLeft(64).add(leastBI);

        // Convert to BigDecimal (the method under test expects a BigDecimal)
        BigDecimal from = new BigDecimal(uuidAsBigInt);

        // Call the method under test
        UUID actual = BigDecimalConversions.toUUID(from, null);

        // Verify that the conversion reproduces the original UUID
        assertEquals("The UUID produced from the BigDecimal should match the original UUID", expected, actual);
    }
}
