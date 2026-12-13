package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;

public class UUIDConversionsTest {

    // Helper method to create a simple Converter instance required by the methods under test.
    private static Converter newConverter() {
        // ConverterOptions has a public no‑arg constructor (as per the library API).
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToBigIntegerFromUuidString() {
        Converter converter = newConverter();

        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Expected hex string without dashes (lower‑case)
        String expectedHex = "123e4567e89b12d3a456426655440000";
        BigInteger expected = new BigInteger(expectedHex, 16);

        // Pass the UUID itself – its toString() yields the dashed representation.
        BigInteger resultFromUuid = UUIDConversions.toBigInteger(uuid, converter);
        assertEquals("BigInteger conversion from UUID instance failed", expected, resultFromUuid);

        // Pass the string representation directly.
        BigInteger resultFromString = UUIDConversions.toBigInteger(uuid.toString(), converter);
        assertEquals("BigInteger conversion from UUID string failed", expected, resultFromString);
    }

    @Test
    public void testToBigIntegerCaseInsensitivityAndMixedHyphens() {
        Converter converter = newConverter();

        // Upper‑case hex with hyphens in unusual places.
        String mixed = "ABCD-ef01-2345-6789-ABCDEF012345";
        String normalized = "ABCDef0123456789ABCDEF012345".replace("-", ""); // remove hyphens, keep case
        BigInteger expected = new BigInteger(normalized, 16);

        BigInteger result = UUIDConversions.toBigInteger(mixed, converter);
        assertEquals("BigInteger conversion should be case‑insensitive and ignore hyphens", expected, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullInput() {
        Converter converter = newConverter();
        UUIDConversions.toBigInteger(null, converter);
    }

    @Test
    public void testToBigDecimalFromUuid() {
        Converter converter = newConverter();

        UUID uuid = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
        // Hex without dashes = 32 f's = 2^128‑1
        BigInteger bigInt = new BigInteger("ffffffffffffffffffffffffffffffff", 16);
        BigDecimal expected = new BigDecimal(bigInt);

        BigDecimal result = UUIDConversions.toBigDecimal(uuid, converter);
        assertEquals("BigDecimal conversion did not match expected value", 0, expected.compareTo(result));
    }

    @Test
    public void testToBigDecimalFromString() {
        Converter converter = newConverter();

        String uuidStr = "00000000-0000-0000-0000-000000000001";
        BigInteger bigInt = new BigInteger("1", 16);
        BigDecimal expected = new BigDecimal(bigInt);

        BigDecimal result = UUIDConversions.toBigDecimal(uuidStr, converter);
        assertEquals("BigDecimal conversion from String failed", 0, expected.compareTo(result));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullInput() {
        Converter converter = newConverter();
        UUIDConversions.toBigDecimal(null, converter);
    }

    @Test
    public void testToMapCreatesCorrectEntry() {
        Converter converter = newConverter();

        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, converter);

        // The map should be a CompactMap (implementation detail)
        assertTrue("Resulting map should be an instance of CompactMap", map instanceof CompactMap);

        // It must contain exactly one entry.
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // Retrieve the key (the constant defined in MapConversions.UUID) and verify the value.
        String key = map.keySet().iterator().next();
        Object value = map.get(key);

        assertEquals("Map value should be the UUID's string representation", uuid.toString(), value);
        assertNotNull("Map key should not be null", key);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        Converter converter = newConverter();
        UUIDConversions.toMap(null, converter);
    }

    @Test
    public void testToMapWithDifferentUuidFormats() {
        Converter converter = newConverter();

        // Use a UUID with leading zeros to ensure the string representation is preserved exactly.
        UUID uuid = UUID.fromString("00000000-0000-0000-0000-00000000abcd");
        Map<String, Object> map = UUIDConversions.toMap(uuid, converter);

        assertEquals("Map should contain the exact UUID string", uuid.toString(),
                map.values().iterator().next());
    }
}
