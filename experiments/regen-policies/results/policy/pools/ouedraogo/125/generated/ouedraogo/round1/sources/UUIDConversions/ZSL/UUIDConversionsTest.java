package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    // Helper method to create a dummy Converter – the UUIDConversions methods do not use it.
    private static Converter dummyConverter() {
        // Converter requires a ConverterOptions instance; we can pass null because the
        // conversion methods never invoke any method on the Converter.
        return null;
    }

    @Test
    public void testToBigIntegerFromUuid() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Expected hex string without hyphens
        String expectedHex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, dummyConverter());

        assertEquals("BigInteger conversion did not match expected value", expected, actual);
    }

    @Test
    public void testToBigIntegerZeroUuid() {
        UUID zeroUuid = new UUID(0L, 0L);
        BigInteger actual = UUIDConversions.toBigInteger(zeroUuid, dummyConverter());
        assertEquals("Zero UUID should convert to BigInteger zero", BigInteger.ZERO, actual);
    }

    @Test
    public void testToBigIntegerAllFsUuid() {
        // UUID with all bits set (max value)
        UUID maxUuid = new UUID(-1L, -1L); // all bits 1
        String expectedHex = maxUuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);

        BigInteger actual = UUIDConversions.toBigInteger(maxUuid, dummyConverter());

        assertEquals("All‑F UUID should convert to the maximum BigInteger", expected, actual);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigIntegerInvalidHexThrows() {
        // Object whose toString yields a non‑hex string after hyphen removal
        Object bad = new Object() {
            @Override
            public String toString() {
                return "ZZZ-zzz";
            }
        };
        UUIDConversions.toBigInteger(bad, dummyConverter());
    }

    @Test
    public void testToBigDecimalFromUuid() {
        UUID uuid = UUID.fromString("f81d4fae-7dec-11d0-a765-00a0c91e6bf6");
        BigInteger bigInt = UUIDConversions.toBigInteger(uuid, dummyConverter());
        BigDecimal expected = new BigDecimal(bigInt);

        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, dummyConverter());

        assertEquals("BigDecimal conversion should match BigDecimal constructed from BigInteger", expected, actual);
    }

    @Test
    public void testToMapCreatesCorrectMap() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, dummyConverter());

        // Verify the map is a CompactMap (builder returns that concrete type)
        assertTrue("Result should be an instance of CompactMap", map instanceof CompactMap);

        // The map must contain exactly one entry
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // Verify that the key is a String and the value equals uuid.toString()
        Map.Entry<String, Object> entry = map.entrySet().iterator().next();
        assertNotNull("Entry should not be null", entry);
        assertTrue("Key should be a String", entry.getKey() instanceof String);
        assertEquals("Value should be the UUID string representation", uuid.toString(), entry.getValue());

        // Optional: ensure the key matches the constant used in MapConversions (if accessible)
        // Since we cannot reference MapConversions.UUID directly without its source, we rely on the
        // above generic checks that the map contains the correct UUID string.
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWithNonUuidThrows() {
        // Pass a non‑UUID object; the method casts to UUID and should throw ClassCastException
        String notUuid = "not-a-uuid";
        UUIDConversions.toMap(notUuid, dummyConverter());
    }
}
