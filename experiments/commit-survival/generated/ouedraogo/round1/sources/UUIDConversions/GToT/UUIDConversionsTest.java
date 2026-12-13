package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    // ------------------------------------------------------------
    // Helper – a minimal Converter instance (no conversions needed)
    // ------------------------------------------------------------
    private static final Converter CONVERTER = new Converter(new ConverterOptions());

    // ------------------------------------------------------------
    // 1. toBigInteger – normal case
    // ------------------------------------------------------------
    @Test
    public void testToBigIntegerBasic() {
        UUID uuid = UUID.randomUUID();
        // Expected value: UUID string without dashes interpreted as base‑16
        String hex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, CONVERTER);
        assertEquals("BigInteger conversion should match manual parsing", expected, actual);
    }

    // ------------------------------------------------------------
    // 2. toBigInteger – null source
    // ------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        UUIDConversions.toBigInteger(null, CONVERTER);
    }

    // ------------------------------------------------------------
    // 3. toBigInteger – non‑hex characters
    // ------------------------------------------------------------
    @Test(expected = NumberFormatException.class)
    public void testToBigIntegerInvalidHex() {
        // An object whose toString returns a non‑hex string
        Object bad = new Object() {
            @Override public String toString() { return "ZZZ-1234"; }
        };
        UUIDConversions.toBigInteger(bad, CONVERTER);
    }

    // ------------------------------------------------------------
    // 4. toBigInteger – empty string after hyphen removal
    // ------------------------------------------------------------
    @Test(expected = NumberFormatException.class)
    public void testToBigIntegerEmptyString() {
        Object empty = new Object() {
            @Override public String toString() { return "-"; } // becomes empty after replace
        };
        UUIDConversions.toBigInteger(empty, CONVERTER);
    }

    // ------------------------------------------------------------
    // 5. toBigDecimal – normal case (delegates to toBigInteger)
    // ------------------------------------------------------------
    @Test
    public void testToBigDecimalBasic() {
        UUID uuid = UUID.randomUUID();
        BigInteger bi = UUIDConversions.toBigInteger(uuid, CONVERTER);
        BigDecimal expected = new BigDecimal(bi);
        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, CONVERTER);
        assertEquals("BigDecimal conversion should equal BigDecimal of the BigInteger result",
                     expected, actual);
    }

    // ------------------------------------------------------------
    // 6. toBigDecimal – null source (propagates NPE from toBigInteger)
    // ------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        UUIDConversions.toBigDecimal(null, CONVERTER);
    }

    // ------------------------------------------------------------
    // 7. toMap – normal case
    // ------------------------------------------------------------
    @Test
    public void testToMapBasic() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, CONVERTER);

        assertNotNull("Resulting map must not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());

        // The only value must be the UUID string representation
        Object value = map.values().iterator().next();
        assertEquals("Map value must be the UUID string", uuid.toString(), value);
    }

    // ------------------------------------------------------------
    // 8. toMap – null source
    // ------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToMapNull() {
        UUIDConversions.toMap(null, CONVERTER);
    }

    // ------------------------------------------------------------
    // 9. toMap – source not a UUID (ClassCastException)
    // ------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidType() {
        UUIDConversions.toMap("not-a-uuid", CONVERTER);
    }
}
