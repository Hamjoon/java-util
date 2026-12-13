package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapConversions#toByteBuffer(Object, Converter)}.
 */
public class MapConversions_toByteBuffer_43_SBDTest {

    @Test
    public void testToByteBuffer() {
        // ----- Successful conversion -------------------------------------------------
        byte[] original = new byte[] { 10, 20, 30, 40 };
        String base64 = Base64.getEncoder().encodeToString(original);

        Map<String, Object> goodMap = new HashMap<>();
        goodMap.put("value", base64);               // preferred key
        // also test the fallback key in a second map
        Map<String, Object> fallbackMap = new HashMap<>();
        fallbackMap.put("_v", base64);              // alternate key

        Converter mockConverter = Mockito.mock(Converter.class);

        // invoke with the preferred key
        ByteBuffer buffer = MapConversions.toByteBuffer(goodMap, mockConverter);
        assertNotNull("ByteBuffer should not be null", buffer);
        assertEquals("ByteBuffer should contain the original number of bytes",
                original.length, buffer.remaining());
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        assertArrayEquals("Decoded bytes must match original", original, result);

        // invoke with the fallback key
        ByteBuffer buffer2 = MapConversions.toByteBuffer(fallbackMap, mockConverter);
        assertNotNull("ByteBuffer (fallback) should not be null", buffer2);
        assertEquals("ByteBuffer (fallback) length mismatch",
                original.length, buffer2.remaining());
        byte[] result2 = new byte[buffer2.remaining()];
        buffer2.get(result2);
        assertArrayEquals("Decoded bytes (fallback) must match original", original, result2);

        // ----- Failure cases ---------------------------------------------------------
        // 1. Missing both keys
        Map<String, Object> missingMap = new HashMap<>();
        try {
            MapConversions.toByteBuffer(missingMap, mockConverter);
            fail("Expected IllegalArgumentException for missing 'value'/'_v' keys");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Missing or null"));
        }

        // 2. Null value for a present key
        Map<String, Object> nullValueMap = new HashMap<>();
        nullValueMap.put("value", null);
        try {
            MapConversions.toByteBuffer(nullValueMap, mockConverter);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Missing or null"));
        }

        // 3. Non‑String value
        Map<String, Object> nonStringMap = new HashMap<>();
        nonStringMap.put("value", 12345);
        try {
            MapConversions.toByteBuffer(nonStringMap, mockConverter);
            fail("Expected IllegalArgumentException for non‑String value");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Value must be a Base64-encoded String"));
        }

        // 4. Invalid Base64 content
        Map<String, Object> badBase64Map = new HashMap<>();
        badBase64Map.put("value", "!!! not base64 !!!");
        try {
            MapConversions.toByteBuffer(badBase64Map, mockConverter);
            fail("Expected IllegalArgumentException for invalid Base64 data");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("Invalid Base64 encoding"));
        }
    }
}
