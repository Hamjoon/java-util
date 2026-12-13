package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toByteBuffer(Object, Converter)}.
 */
public class MapConversions_toByteBuffer_43_SBTest {

    @Test
    public void testToByteBuffer() {
        // ---- Successful conversion -------------------------------------------------
        byte[] original = new byte[] { 10, 20, 30, 40, 50 };
        String base64 = Base64.getEncoder().encodeToString(original);

        Map<String, Object> goodMap = new HashMap<>();
        goodMap.put("value", base64);               // preferred key
        // also add the short form to ensure it is ignored when the preferred key exists
        goodMap.put("_v", "ignored");

        Converter mockConverter = Mockito.mock(Converter.class);
        ByteBuffer buffer = MapConversions.toByteBuffer(goodMap, mockConverter);

        // Verify that the returned ByteBuffer wraps the exact decoded bytes
        assertNotNull("ByteBuffer should not be null", buffer);
        assertEquals("ByteBuffer capacity should match original length", original.length, buffer.remaining());
        byte[] fromBuffer = new byte[buffer.remaining()];
        buffer.get(fromBuffer);
        assertArrayEquals("Decoded bytes must equal original", original, fromBuffer);

        // ---- Missing value key ----------------------------------------------------
        Map<String, Object> missingMap = new HashMap<>();
        missingMap.put("other", "data");

        try {
            MapConversions.toByteBuffer(missingMap, mockConverter);
            fail("Expected IllegalArgumentException for missing 'value'/'_v' key");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString("Missing or null 'value' or '_v' field"));
        }

        // ---- Null value for key ----------------------------------------------------
        Map<String, Object> nullMap = new HashMap<>();
        nullMap.put("_v", null);

        try {
            MapConversions.toByteBuffer(nullMap, mockConverter);
            fail("Expected IllegalArgumentException for null value");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString("Missing or null 'value' or '_v' field"));
        }

        // ---- Invalid Base64 string -------------------------------------------------
        Map<String, Object> badBase64Map = new HashMap<>();
        badBase64Map.put("value", "not-a-base64!!");

        try {
            MapConversions.toByteBuffer(badBase64Map, mockConverter);
            fail("Expected IllegalArgumentException for invalid Base64");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    containsString("Invalid Base64 encoding"));
            // ensure the cause is the original IllegalArgumentException from Base64 decoder
            assertTrue(e.getCause() instanceof IllegalArgumentException);
        }
    }
}
