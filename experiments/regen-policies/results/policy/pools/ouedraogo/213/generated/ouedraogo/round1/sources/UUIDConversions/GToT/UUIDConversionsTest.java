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

    /** Helper to create a default Converter instance – the conversion methods do not use it. */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------- */

    @Test
    public void testToBigInteger_Basic() {
        UUID uuid = UUID.randomUUID();
        // Expected value is the UUID without dashes interpreted as a base‑16 integer
        String hex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(hex, 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, defaultConverter());

        assertEquals("BigInteger conversion did not match expected value", expected, actual);
    }

    @Test
    public void testToBigDecimal_Basic() {
        UUID uuid = UUID.randomUUID();
        String hex = uuid.toString().replace("-", "");
        BigInteger bigInt = new BigInteger(hex, 16);
        BigDecimal expected = new BigDecimal(bigInt);

        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, defaultConverter());

        assertEquals("BigDecimal conversion did not match expected value", expected, actual);
    }

    @Test
    public void testToMap_Basic() {
        UUID uuid = UUID.randomUUID();

        Map<String, Object> map = UUIDConversions.toMap(uuid, defaultConverter());

        assertNotNull("Resulting map should not be null", map);
        assertEquals("Map should contain exactly one entry", 1, map.size());
        assertTrue("Map should contain the expected key", map.containsKey(MapConversions.UUID));
        assertEquals("Map value should be the string representation of the UUID",
                uuid.toString(), map.get(MapConversions.UUID));
    }

    /* -------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        UUIDConversions.toBigInteger(null, defaultConverter());
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigInteger_InvalidString() {
        // A simple non‑hex string – toString() will return the same value,
        // and the constructor new BigInteger(str,16) will throw NumberFormatException.
        UUIDConversions.toBigInteger("invalid-uuid-string", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        UUIDConversions.toBigDecimal(null, defaultConverter());
    }

    @Test(expected = NumberFormatException.class)
    public void testToBigDecimal_InvalidString() {
        // Same invalid input as above; conversion path goes through toBigInteger().
        UUIDConversions.toBigDecimal("not-a-uuid", defaultConverter());
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        UUIDConversions.toMap(null, defaultConverter());
    }

    @Test(expected = ClassCastException.class)
    public void testToMap_WrongType() {
        // Passing a String instead of a UUID should cause a ClassCastException
        UUIDConversions.toMap("just-a-string", defaultConverter());
    }

    @Test
    public void testMethods_WithNullConverter() {
        // The converter argument is not used inside the methods; passing null should be safe.
        UUID uuid = UUID.randomUUID();

        BigInteger bi = UUIDConversions.toBigInteger(uuid, null);
        assertNotNull(bi);

        BigDecimal bd = UUIDConversions.toBigDecimal(uuid, null);
        assertNotNull(bd);
        assertEquals(new BigDecimal(bi), bd);

        Map<String, Object> map = UUIDConversions.toMap(uuid, null);
        assertNotNull(map);
        assertEquals(uuid.toString(), map.get(MapConversions.UUID));
    }
}
