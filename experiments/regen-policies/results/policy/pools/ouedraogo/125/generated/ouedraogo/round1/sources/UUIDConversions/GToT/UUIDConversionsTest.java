package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.UUID;

import static org.junit.Assert.*;

public class UUIDConversionsTest {

    // -------------------------------------------------------------------------
    // Helper – a dummy Converter (the implementation does not use it)
    // -------------------------------------------------------------------------
    private static final Converter DUMMY_CONVERTER = Mockito.mock(Converter.class);

    // -------------------------------------------------------------------------
    // 1. toBigInteger – typical usage
    // -------------------------------------------------------------------------
    @Test
    public void testToBigInteger_WithUuidString() {
        UUID uuid = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
        // Expected: hex string without hyphens
        String expectedHex = uuid.toString().replace("-", "");
        BigInteger expected = new BigInteger(expectedHex, 16);

        BigInteger actual = UUIDConversions.toBigInteger(uuid, DUMMY_CONVERTER);
        assertEquals("BigInteger conversion from UUID string failed", expected, actual);
    }

    // -------------------------------------------------------------------------
    // 2. toBigInteger – null input should throw NullPointerException
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInput() {
        UUIDConversions.toBigInteger(null, DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 3. toBigInteger – non‑hex characters should cause NumberFormatException
    // -------------------------------------------------------------------------
    @Test(expected = NumberFormatException.class)
    public void testToBigInteger_InvalidHex() {
        // String contains a non‑hex character 'Z'
        UUIDConversions.toBigInteger("ZZZZZZZZ-ZZZZ-ZZZZ-ZZZZ-ZZZZZZZZZZZZ", DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 4. toBigDecimal – typical usage (delegates to toBigInteger)
    // -------------------------------------------------------------------------
    @Test
    public void testToBigDecimal_WithUuidString() {
        UUID uuid = UUID.fromString("ffffffff-ffff-ffff-ffff-ffffffffffff");
        String hex = uuid.toString().replace("-", "");
        BigInteger bi = new BigInteger(hex, 16);
        BigDecimal expected = new BigDecimal(bi);

        BigDecimal actual = UUIDConversions.toBigDecimal(uuid, DUMMY_CONVERTER);
        assertEquals("BigDecimal conversion from UUID string failed", expected, actual);
    }

    // -------------------------------------------------------------------------
    // 5. toBigDecimal – null input should throw NullPointerException
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInput() {
        UUIDConversions.toBigDecimal(null, DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 6. toBigDecimal – invalid hex should propagate NumberFormatException
    // -------------------------------------------------------------------------
    @Test(expected = NumberFormatException.class)
    public void testToBigDecimal_InvalidHex() {
        UUIDConversions.toBigDecimal("g1234567-89ab-cdef-0123-456789abcdef", DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 7. toMap – typical usage with a valid UUID
    // -------------------------------------------------------------------------
    @Test
    public void testToMap_WithUuid() {
        UUID uuid = UUID.randomUUID();

        Map<String, Object> result = UUIDConversions.toMap(uuid, DUMMY_CONVERTER);

        assertNotNull("Resulting map should not be null", result);
        assertTrue("Resulting map should contain the UUID key", result.containsKey(MapConversions.UUID));
        assertEquals("Map value should be the string representation of the UUID",
                uuid.toString(), result.get(MapConversions.UUID));
        // Verify that the map implementation is a CompactMap (insertion order)
        assertTrue("Map should be an instance of CompactMap", result instanceof CompactMap);
    }

    // -------------------------------------------------------------------------
    // 8. toMap – null input should throw NullPointerException
    // -------------------------------------------------------------------------
    @Test(expected = NullPointerException.class)
    public void testToMap_NullInput() {
        UUIDConversions.toMap(null, DUMMY_CONVERTER);
    }

    // -------------------------------------------------------------------------
    // 9. toMap – non‑UUID input should cause ClassCastException
    // -------------------------------------------------------------------------
    @Test(expected = ClassCastException.class)
    public void testToMap_InvalidType() {
        UUIDConversions.toMap("not-a-uuid", DUMMY_CONVERTER);
    }
}
