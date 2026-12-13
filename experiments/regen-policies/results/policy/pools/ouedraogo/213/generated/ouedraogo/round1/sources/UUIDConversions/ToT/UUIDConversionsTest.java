package com.cedarsoftware.util.convert;

import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class UUIDConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – a minimal Converter instance (the methods under test do not
     * actually use the Converter, but the signature requires it).
     * ---------------------------------------------------------------------- */
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /* ----------------------------------------------------------------------
     * toBigInteger() – typical usage with a real UUID string.
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigIntegerFromUuidString() {
        UUID uuid = UUID.randomUUID();
        String uuidString = uuid.toString();                     // e.g. "123e4567-e89b-12d3-a456-426655440000"
        BigInteger expected = new BigInteger(uuidString.replace("-", ""), 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuidString, DUMMY_CONVERTER);
        assertEquals("BigInteger conversion from UUID string failed", expected, actual);
    }

    /* ----------------------------------------------------------------------
     * toBigInteger() – works with any object whose toString() yields a
     * hyphen‑separated hex representation.
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigIntegerFromCustomObject() {
        Object custom = new Object() {
            @Override public String toString() {
                return "deadbeef-dead-beef-dead-beefdeadbeef";
            }
        };
        String cleaned = "deadbeefdeadbeefdeadbeefdeadbeef";
        BigInteger expected = new BigInteger(cleaned, 16);
        BigInteger actual = UUIDConversions.toBigInteger(custom, DUMMY_CONVERTER);
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * toBigInteger() – invalid hexadecimal characters should cause
     * NumberFormatException.
     * ---------------------------------------------------------------------- */
    @Test(expected = NumberFormatException.class)
    public void testToBigIntegerInvalidHex() {
        String bad = "gggg-gggg-gggg-gggg-gggggggggggg";
        UUIDConversions.toBigInteger(bad, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * toBigInteger() – null argument should throw NullPointerException.
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        UUIDConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * toBigDecimal() – normal conversion (delegates to toBigInteger()).
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigDecimalFromUuidString() {
        UUID uuid = UUID.randomUUID();
        String uuidString = uuid.toString();
        BigInteger bi = new BigInteger(uuidString.replace("-", ""), 16);
        BigDecimal expected = new BigDecimal(bi);

        BigDecimal actual = UUIDConversions.toBigDecimal(uuidString, DUMMY_CONVERTER);
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * toBigDecimal() – invalid hex should bubble up NumberFormatException.
     * ---------------------------------------------------------------------- */
    @Test(expected = NumberFormatException.class)
    public void testToBigDecimalInvalidHex() {
        String bad = "zzzz-zzzz-zzzz-zzzz-zzzzzzzzzzzz";
        UUIDConversions.toBigDecimal(bad, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * toBigDecimal() – null argument should throw NullPointerException.
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        UUIDConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * toMap() – proper conversion of a UUID to a map containing the UUID string.
     * ---------------------------------------------------------------------- */
    @Test
    public void testToMapValidUuid() {
        UUID uuid = UUID.randomUUID();
        Map<String, Object> map = UUIDConversions.toMap(uuid, DUMMY_CONVERTER);

        assertNotNull("Resulting map must not be null", map);
        assertThat("Map should contain exactly one entry", map.entrySet(), hasSize(1));
        assertTrue("Map must contain the UUID key", map.containsKey(MapConversions.UUID));
        assertEquals("Map value must be the UUID string", uuid.toString(), map.get(MapConversions.UUID));
    }

    /* ----------------------------------------------------------------------
     * toMap() – passing an object that is not a UUID should result in
     * ClassCastException.
     * ---------------------------------------------------------------------- */
    @Test(expected = ClassCastException.class)
    public void testToMapInvalidType() {
        String notAUuid = "not-a-uuid";
        UUIDConversions.toMap(notAUuid, DUMMY_CONVERTER);
    }

    /* ----------------------------------------------------------------------
     * toMap() – null argument should throw NullPointerException (when
     * attempting to call toString() on the casted UUID).
     * ---------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testToMapNull() {
        UUIDConversions.toMap(null, DUMMY_CONVERTER);
    }
}
