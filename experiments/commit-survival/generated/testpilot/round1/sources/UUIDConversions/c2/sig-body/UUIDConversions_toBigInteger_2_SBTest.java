package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.UUID;
import java.math.BigInteger;

/**
 * Tests for {@link UUIDConversions#toBigInteger(Object, Converter)}.
 */
public class UUIDConversions_toBigInteger_2_SBTest {

    @Test
    public void testToBigInteger() {
        // Known UUID value
        String uuidString = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = UUID.fromString(uuidString);

        // Expected BigInteger (hex string without hyphens)
        BigInteger expected = new BigInteger("123e4567e89b12d3a456426655440000", 16);

        // Convert using a UUID instance
        BigInteger fromUuid = UUIDConversions.toBigInteger(uuid, null);
        assertEquals("Conversion from UUID instance failed", expected, fromUuid);

        // Convert using a String representation
        BigInteger fromString = UUIDConversions.toBigInteger(uuidString, null);
        assertEquals("Conversion from UUID string failed", expected, fromString);
    }
}
