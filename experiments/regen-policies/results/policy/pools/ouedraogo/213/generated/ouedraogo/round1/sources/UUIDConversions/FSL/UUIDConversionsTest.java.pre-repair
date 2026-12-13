package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    /** Helper to create a simple Converter instance – the conversion methods do not use it. */
    private static Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToBigInteger_WithStandardUuid() {
        Converter converter = createConverter();
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");

        // Expected hex string without hyphens
        String expectedHex = "123e4567e89b12d3a456426655440000";
        BigInteger expected = new BigInteger(expectedHex, 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, converter);
        assertEquals("BigInteger conversion should match expected value", expected, actual);
    }

    @Test
    public void testToBigInteger_WithUpperCaseUuid() {
        Converter converter = createConverter();
        // Upper‑case letters in the UUID string
        UUID uuid = UUID.fromString("ABCD1234-5678-9ABC-DEF0-1234567890AB");

        String expectedHex = "ABCD123456789ABCDEF01234567890AB".replace("-", "").toLowerCase();
        // new BigInteger is case‑insensitive for radix 16, so we can use the original hex directly
        BigInteger expected = new BigInteger("ABCD123456789ABCDEF01234567890AB", 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, converter);
        assertEquals("BigInteger conversion should be case‑insensitive", expected, actual);
    }

    @Test
    public void testToBigDecimal_ConsistentWithBigInteger() {
        Converter converter = createConverter();
        UUID uuid = UUID.randomUUID();

        BigInteger bi = UUIDConversions.toBigInteger(uuid, converter);
        BigDecimal bdFromMethod = UUIDConversions.toBigDecimal(uuid, converter);
        BigDecimal bdDirect = new BigDecimal(bi);

        assertEquals("BigDecimal conversion should equal BigDecimal(BigInteger)",
                bdDirect, bdFromMethod);
    }

    @Test
    public void testToMap_ContainsUuidString() {
        Converter converter = createConverter();
        UUID uuid = UUID.fromString("00000000-1111-2222-3333-444444444444");

        Map<String, Object> map = UUIDConversions.toMap(uuid, converter);

        assertNotNull("Resulting map must not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // The value must be the UUID's canonical string representation
        Object value = map.values().iterator().next();
        assertTrue("Map value should be a String", value instanceof String);
        assertEquals("Map value must equal uuid.toString()", uuid.toString(), value);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInputThrows() {
        Converter converter = createConverter();
        UUIDConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInputThrows() {
        Converter converter = createConverter();
        UUIDConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInputThrows() {
        Converter converter = createConverter();
        UUIDConversions.toMap(null, converter);
    }
}
