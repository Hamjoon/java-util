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

    // -----------------------------------------------------------------------
    // Helper – a minimal Converter instance (no special configuration needed)
    // -----------------------------------------------------------------------
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    // -----------------------------------------------------------------------
    // 1. List of public (package‑private static) methods in UUIDConversions
    // -----------------------------------------------------------------------
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static Map<String,Object> toMap(Object from, Converter converter)

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testToBigInteger_ValidUuidString() {
        UUID uuid = UUID.randomUUID();
        // remove dashes to simulate the internal toString handling
        String withoutDashes = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(withoutDashes, 16);
        BigInteger actual = UUIDConversions.toBigInteger(uuid, CONVERTER);
        assertEquals("BigInteger conversion should match the hex representation of the UUID", expected, actual);
    }

    @Test
    public void testToBigDecimal_ValidUuidString() {
        UUID uuid = UUID.randomUUID();
        BigInteger bigInt = UUIDConversions.toBigInteger(uuid, CONVERTER);
        BigDecimal expected = new BigDecimal(bigInt);
        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, CONVERTER);
        assertEquals("BigDecimal conversion should be based on the same BigInteger value", expected, actual);
    }

    @Test
    public void testToMap_ValidUuid() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, CONVERTER);
        assertNotNull("Resulting map must not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());
        // The constant used inside UUIDConversions is MapConversions.UUID – it is defined as the literal "UUID"
        assertEquals("Map key should be \"UUID\"", "UUID", map.keySet().iterator().next());
        assertEquals("Map value should be the UUID string", uuid.toString(), map.get("UUID"));
    }

    // -----------------------------------------------------------------------
    // Edge‑case and exception handling tests
    // -----------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullFromThrowsNPE() {
        UUIDConversions.toBigInteger(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullFromThrowsNPE() {
        UUIDConversions.toBigDecimal(null, CONVERTER);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullFromThrowsNPE() {
        UUIDConversions.toMap(null, CONVERTER);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigInteger_InvalidStringThrowsNumberFormatException() {
        // An object whose toString() does not represent a valid hexadecimal number
        Object bogus = new Object() {
            @Override
            public String toString() {
                return "not-a-hexadecimal-string";
            }
        };
        UUIDConversions.toBigInteger(bogus, CONVERTER);
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidObjectTypeThrowsClassCastException() {
        // Pass a String instead of a UUID – the method casts directly to UUID
        UUIDConversions.toMap("just-a-string", CONVERTER);
    }

    @Test
    public void testToBigInteger_EmptyStringThrowsNumberFormatException() {
        Object empty = new Object() {
            @Override
            public String toString() {
                return "";
            }
        };
        try {
            UUIDConversions.toBigInteger(empty, CONVERTER);
            fail("Expected NumberFormatException for empty string");
        } catch (NumberFormatException e) {
            // expected
        }
    }

    @Test
    public void testToMap_DifferentUuidFormats() {
        // UUID with uppercase letters – toString() returns lowercase, but the conversion should still work
        UUID uuid = UUID.fromString("FFFFFFFF-FFFF-FFFF-FFFF-FFFFFFFFFFFF");
        Map<String, Object> map = UUIDConversions.toMap(uuid, CONVERTER);
        assertEquals("Map value must be the canonical UUID string (lower‑case)", uuid.toString(), map.get("UUID"));
    }
}
