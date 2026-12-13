package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UUIDConversionsTest {

    /* -------------------------------------------------
     *  List of package‑private static methods in UUIDConversions
     * -------------------------------------------------
     * static BigDecimal toBigDecimal(Object from, Converter converter)
     * static BigInteger toBigInteger(Object from, Converter converter)
     * static Map<String,Object> toMap(Object from, Converter converter)
     * -------------------------------------------------
     */

    // -----------------------------------------------------------------
    //  Basic functionality tests
    // -----------------------------------------------------------------

    @Test
    public void testToBigInteger_WithValidUuidString() {
        UUID uuid = UUID.randomUUID();
        // UUID.toString() returns the canonical hyphenated form
        BigInteger bi = UUIDConversions.toBigInteger(uuid, null);
        // The same value expressed as a hexadecimal string without hyphens
        String expectedHex = uuid.toString().replace("-", "");
        assertEquals(new BigInteger(expectedHex, 16), bi);
    }

    @Test
    public void testToBigDecimal_WithValidUuidString() {
        UUID uuid = UUID.randomUUID();
        BigDecimal bd = UUIDConversions.toBigDecimal(uuid, null);
        BigInteger expected = new BigInteger(uuid.toString().replace("-", ""), 16);
        assertEquals(new BigDecimal(expected), bd);
    }

    @Test
    public void testToMap_WithValidUuid() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, null);
        assertNotNull(map);
        assertEquals(1, map.size());
        // The only value stored must be the UUID string representation
        assertThat(map.values(), contains(uuid.toString()));
    }

    // -----------------------------------------------------------------
    //  Edge‑case / exception tests for toBigInteger
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullFrom() {
        UUIDConversions.toBigInteger(null, null);
    }

    @Test
    public void testToBigInteger_NullConverterIsIgnored() {
        UUID uuid = UUID.randomUUID();
        // Converter is not used inside the method, so passing null is fine.
        BigInteger bi = UUIDConversions.toBigInteger(uuid, null);
        assertNotNull(bi);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigInteger_MalformedString() {
        // Any object whose toString() is not a valid hex string after hyphens are stripped
        Object malformed = new Object() {
            @Override public String toString() { return "not-a-uuid"; }
        };
        UUIDConversions.toBigInteger(malformed, null);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigInteger_EmptyString() {
        Object empty = new Object() {
            @Override public String toString() { return ""; }
        };
        UUIDConversions.toBigInteger(empty, null);
    }

    // -----------------------------------------------------------------
    //  Edge‑case / exception tests for toBigDecimal
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullFrom() {
        UUIDConversions.toBigDecimal(null, null);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigDecimal_MalformedString() {
        Object malformed = new Object() {
            @Override public String toString() { return "gibberish-123"; }
        };
        UUIDConversions.toBigDecimal(malformed, null);
    }

    // -----------------------------------------------------------------
    //  Edge‑case / exception tests for toMap
    // -----------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFrom() {
        UUIDConversions.toMap(null, null);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_NonUuidObject() {
        // Passing a plain String should cause a ClassCastException when casting to UUID
        UUIDConversions.toMap("just-a-string", null);
    }

    @Test
    public void testToMap_NullConverterIsIgnored() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, null);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertThat(map.values(), contains(uuid.toString()));
    }
}
