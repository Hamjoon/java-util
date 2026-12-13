package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigIntegerConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigInteger;
import java.util.UUID;

public class BigIntegerConversions_toUUID_2_SBTest {

    @Test
    public void testToUUID() {
        // ----- Positive conversion test -----
        // Generate a random UUID and derive the corresponding positive BigInteger
        UUID originalUuid = UUID.randomUUID();
        String uuidHex = originalUuid.toString().replace("-", ""); // 32‑hex‑digit string
        BigInteger bigInt = new BigInteger(uuidHex, 16); // positive because UUID is non‑negative

        // Convert back using the method under test
        UUID convertedUuid = BigIntegerConversions.toUUID(bigInt, null);

        // The UUIDs must be equal
        assertEquals("UUID derived from BigInteger should match the original", originalUuid, convertedUuid);

        // ----- Negative value test (exception) -----
        BigInteger negative = BigInteger.valueOf(-1);
        try {
            BigIntegerConversions.toUUID(negative, null);
            fail("Expected IllegalArgumentException for negative BigInteger");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Cannot convert a negative number"));
        }
    }
}
