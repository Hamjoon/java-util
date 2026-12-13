package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.UUIDConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    private final Converter converter = new Converter(new ConverterOptions());

    /**
     * Helper that creates a UUID from a known string and also returns the expected
     * hexadecimal representation without dashes.
     */
    private static class Expected {
        final UUID uuid;
        final String hex;          // 32‑character hex string (no dashes)
        final BigInteger bigInt;
        final BigDecimal bigDec;

        Expected(String uuidString) {
            this.uuid = UUID.fromString(uuidString);
            this.hex = uuidString.replace("-", "");
            this.bigInt = new BigInteger(hex, 16);
            this.bigDec = new BigDecimal(bigInt);
        }
    }

    @Test
    public void testToBigInteger_WithUuidObject() {
        Expected exp = new Expected("123e4567-e89b-12d3-a456-426655440000");
        BigInteger result = UUIDConversions.toBigInteger(exp.uuid, converter);
        assertEquals("BigInteger conversion from UUID object failed", exp.bigInt, result);
    }

    @Test
    public void testToBigInteger_WithUuidString() {
        Expected exp = new Expected("ffffffff-ffff-ffff-ffff-ffffffffffff");
        // Pass the string directly; the method will call toString() on it.
        BigInteger result = UUIDConversions.toBigInteger(exp.uuid.toString(), converter);
        assertEquals("BigInteger conversion from UUID string failed", exp.bigInt, result);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        UUIDConversions.toBigInteger(null, converter);
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigInteger_InvalidFormat() {
        // Not a valid UUID / hex string – should cause NumberFormatException inside BigInteger ctor
        UUIDConversions.toBigInteger("invalid-uuid-format", converter);
    }

    @Test
    public void testToBigDecimal_DelegatesToBigInteger() {
        Expected exp = new Expected("00000000-0000-0000-0000-000000000001");
        BigDecimal result = UUIDConversions.toBigDecimal(exp.uuid, converter);
        assertEquals("BigDecimal conversion did not match expected value", exp.bigDec, result);
    }

    @Test
    public void testToBigDecimal_WithLargeUuid() {
        Expected exp = new Expected("ffffffff-ffff-ffff-ffff-ffffffffffff");
        BigDecimal result = UUIDConversions.toBigDecimal(exp.uuid, converter);
        assertEquals("BigDecimal conversion for maximal UUID failed", exp.bigDec, result);
    }

    @Test
    public void testToMap_ValidUuid() {
        UUID uuid = UUID.fromString("de305d54-75b4-431b-adb2-eb6b9e546014");
        Map<String, Object> map = UUIDConversions.toMap(uuid, converter);

        assertNotNull("Resulting map should not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // The constant key defined in MapConversions
        String expectedKey = MapConversions.UUID;
        assertTrue("Map should contain the UUID key", map.containsKey(expectedKey));
        assertEquals("Map value should be the string representation of the UUID",
                uuid.toString(), map.get(expectedKey));
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_NonUuidInput() {
        // Passing a plain String should cause a ClassCastException when casting to UUID
        UUIDConversions.toMap("not-a-uuid", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        UUIDConversions.toMap(null, converter);
    }
}
