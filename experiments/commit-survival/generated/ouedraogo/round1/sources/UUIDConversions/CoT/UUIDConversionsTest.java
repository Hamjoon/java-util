package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    // ----------------------------------------------------------------------
    // Helper – a minimal Converter instance (the Converter is not used by the
    // methods under test but the API requires it)
    // ----------------------------------------------------------------------
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    // ----------------------------------------------------------------------
    // 1. List of static methods in UUIDConversions (package‑private)
    // ----------------------------------------------------------------------
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static Map<String, Object> toMap(Object from, Converter converter)

    // ----------------------------------------------------------------------
    // Basic functional tests
    // ----------------------------------------------------------------------

    @Test
    public void testToBigInteger_WithValidUuidString() {
        UUID uuid = UUID.randomUUID();
        // Use the string representation (contains hyphens)
        String uuidString = uuid.toString();

        BigInteger result = UUIDConversions.toBigInteger(uuidString, createConverter());

        // The expected value is the UUID interpreted as a hex number without hyphens
        String hex = uuidString.replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        assertEquals(expected, result);
    }

    @Test
    public void testToBigInteger_WithUuidObject() {
        UUID uuid = UUID.randomUUID();

        // Passing the UUID object itself – its toString() is used internally
        BigInteger result = UUIDConversions.toBigInteger(uuid, createConverter());

        String hex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal_WithValidUuid() {
        UUID uuid = UUID.randomUUID();

        BigDecimal result = UUIDConversions.toBigDecimal(uuid, createConverter());

        // Expected BigDecimal = new BigDecimal(BigInteger representation)
        String hex = uuid.toString().replace("-", "");
        BigInteger bigInt = new BigInteger(hex, 16);
        BigDecimal expected = new BigDecimal(bigInt);
        assertEquals(expected, result);
    }

    @Test
    public void testToMap_WithValidUuid() {
        UUID uuid = UUID.randomUUID();

        Map<String, Object> map = UUIDConversions.toMap(uuid, createConverter());

        // The map must be a CompactLinkedMap (or at least a Map) containing one entry
        assertNotNull(map);
        assertEquals(1, map.size());

        // The key is defined in MapConversions.UUID; we use the constant directly.
        String expectedKey = MapConversions.UUID;
        assertTrue(map.containsKey(expectedKey));
        assertEquals(uuid.toString(), map.get(expectedKey));
    }

    // ----------------------------------------------------------------------
    // Edge‑case & exception tests
    // ----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullFrom() {
        UUIDConversions.toBigInteger(null, createConverter());
    }

    @Test
    public void testToBigInteger_NullConverterIsAccepted() {
        UUID uuid = UUID.randomUUID();
        // Converter argument is not dereferenced, so null is allowed.
        BigInteger result = UUIDConversions.toBigInteger(uuid, null);
        String hex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);
        assertEquals(expected, result);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigInteger_InvalidString() {
        // A string that is not a valid hexadecimal UUID representation
        String bad = "invalid-uuid-string";
        UUIDConversions.toBigInteger(bad, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullFrom() {
        UUIDConversions.toBigDecimal(null, createConverter());
    }

    @Test
    public void testToBigDecimal_NullConverterIsAccepted() {
        UUID uuid = UUID.randomUUID();
        BigDecimal result = UUIDConversions.toBigDecimal(uuid, null);
        String hex = uuid.toString().replace("-", "");
        BigInteger bigInt = new BigInteger(hex, 16);
        BigDecimal expected = new BigDecimal(bigInt);
        assertEquals(expected, result);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigDecimal_InvalidString() {
        String bad = "not-a-hex-number";
        UUIDConversions.toBigDecimal(bad, createConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        UUIDConversions.toMap(null, createConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongObjectType() {
        // Pass a String instead of a UUID – cast inside toMap should fail
        UUIDConversions.toMap("just a plain string", createConverter());
    }

    @Test
    public void testToMap_NullConverterIsAccepted() {
        UUID uuid = UUID.randomUUID();
        // The method never dereferences the Converter, so null is fine.
        Map<String, Object> map = UUIDConversions.toMap(uuid, null);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals(uuid.toString(), map.get(MapConversions.UUID));
    }
}
