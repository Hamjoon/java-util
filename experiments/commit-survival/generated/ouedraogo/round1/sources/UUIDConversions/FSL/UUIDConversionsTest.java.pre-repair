package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    // Helper method to create a UUID from a known string
    private static UUID uuid(String uuidString) {
        return UUID.fromString(uuidString);
    }

    @Test
    public void testToBigIntegerFromUuidString() {
        String uuidStr = "123e4567-e89b-12d3-a456-426655440000";
        UUID uuid = uuid(uuidStr);

        // Expected BigInteger – compute from the canonical hex representation
        String expectedHex = uuidStr.replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);

        // Method under test (using the UUID instance)
        BigInteger resultFromUuid = UUIDConversions.toBigInteger(uuid, null);
        assertEquals("BigInteger conversion from UUID instance failed", expected, resultFromUuid);

        // Method under test (using the String representation)
        BigInteger resultFromString = UUIDConversions.toBigInteger(uuidStr, null);
        assertEquals("BigInteger conversion from UUID string failed", expected, resultFromString);
    }

    @Test
    public void testToBigDecimalMatchesBigInteger() {
        String uuidStr = "f81d4fae-7dec-11d0-a765-00a0c91e6bf6";
        UUID uuid = uuid(uuidStr);

        BigInteger bigInt = UUIDConversions.toBigInteger(uuid, null);
        BigDecimal expected = new BigDecimal(bigInt);

        BigDecimal result = UUIDConversions.toBigDecimal(uuid, null);
        assertEquals("BigDecimal conversion should wrap the same BigInteger", expected, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullInputThrowsNPE() {
        UUIDConversions.toBigInteger(null, null);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullInputThrowsNPE() {
        UUIDConversions.toBigDecimal(null, null);
    }

    @Test
    public void testToMapCreatesCorrectEntry() {
        UUID uuid = uuid("550e8400-e29b-41d4-a716-446655440000");
        Map<String, Object> map = UUIDConversions.toMap(uuid, null);

        // The map should contain exactly one entry
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // Retrieve the sole key and verify the associated value
        String key = map.keySet().iterator().next();
        Object value = map.get(key);
        assertEquals("Map value should be the UUID string", uuid.toString(), value);
        assertTrue("Map key should be a non‑null String", key instanceof String);
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithNonUuidThrowsClassCastException() {
        // Passing a plain String should cause a ClassCastException because the method casts to UUID
        UUIDConversions.toMap("not-a-uuid", null);
    }

    @Test
    public void testToMapWithCompactLinkedMapImplementation() {
        UUID uuid = uuid("6fa459ea-ee8a-3ca4-894e-db77e160355e");
        Map<String, Object> result = UUIDConversions.toMap(uuid, null);
        assertTrue("Result should be an instance of CompactLinkedMap", result instanceof CompactLinkedMap);
    }

    @Test
    public void testRoundTripConversionConsistency() {
        UUID original = uuid("9c858901-8a57-4791-81fe-4c455b099bc9");

        // Convert to BigInteger, then to BigDecimal, and finally back to a hex string
        BigInteger bigInt = UUIDConversions.toBigInteger(original, null);
        BigDecimal bigDec = UUIDConversions.toBigDecimal(original, null);

        // Verify that the decimal representation is consistent with the integer representation
        assertEquals("BigDecimal should represent the same numeric value as BigInteger",
                new BigDecimal(bigInt), bigDec);

        // Re‑create a UUID from the hex string derived from the BigInteger and compare
        String hex = bigInt.toString(16);
        // Pad with leading zeros to ensure 32 hex characters (UUID without dashes)
        String paddedHex = String.format("%032x", new BigInteger(hex, 16));
        String reconstructedUuidStr = paddedHex.replaceFirst(
                "(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)",
                "$1-$2-$3-$4-$5");
        UUID reconstructed = UUID.fromString(reconstructedUuidStr);
        assertEquals("Reconstructed UUID should match the original", original, reconstructed);
    }
}
