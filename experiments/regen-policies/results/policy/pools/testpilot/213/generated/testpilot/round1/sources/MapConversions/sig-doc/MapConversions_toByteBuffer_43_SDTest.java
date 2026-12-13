package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.MapConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import org.mockito.Mockito;

/**
 * Tests for {@link MapConversions#toByteBuffer(Object, Converter)}.
 */
public class MapConversions_toByteBuffer_43_SDTest {

    @Test
    public void testToByteBuffer() {
        // ----- Successful conversion using the "value" key -----
        byte[] original = new byte[] {10, 20, 30, 40, 50};
        String base64 = Base64.getEncoder().encodeToString(original);
        Map<String, Object> mapWithValue = new HashMap<>();
        mapWithValue.put("value", base64);

        Converter mockConverter = Mockito.mock(Converter.class);
        ByteBuffer buffer = MapConversions.toByteBuffer(mapWithValue, mockConverter);
        assertNotNull("ByteBuffer should not be null", buffer);
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        assertArrayEquals("Decoded bytes must match original", original, result);

        // ----- Successful conversion using the "_v" key (alternative) -----
        Map<String, Object> mapWithAlt = new HashMap<>();
        mapWithAlt.put("_v", base64);
        ByteBuffer bufferAlt = MapConversions.toByteBuffer(mapWithAlt, mockConverter);
        assertNotNull("ByteBuffer (alt key) should not be null", bufferAlt);
        byte[] resultAlt = new byte[bufferAlt.remaining()];
        bufferAlt.get(resultAlt);
        assertArrayEquals("Decoded bytes (alt key) must match original", original, resultAlt);

        // ----- Missing required key should throw IllegalArgumentException -----
        Map<String, Object> badMap = new HashMap<>();
        badMap.put("notValue", base64);
        try {
            MapConversions.toByteBuffer(badMap, mockConverter);
            fail("Expected IllegalArgumentException when required key is missing");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // ----- Null map should throw NullPointerException -----
        try {
            MapConversions.toByteBuffer(null, mockConverter);
            fail("Expected NullPointerException when map is null");
        } catch (NullPointerException e) {
            // expected
        }

        // ----- Null Base64 string should throw NullPointerException -----
        Map<String, Object> nullValueMap = new HashMap<>();
        nullValueMap.put("value", null);
        try {
            MapConversions.toByteBuffer(nullValueMap, mockConverter);
            fail("Expected NullPointerException when map value is null");
        } catch (NullPointerException e) {
            // expected
        }

        // ----- Invalid Base64 data should throw IllegalArgumentException -----
        Map<String, Object> invalidMap = new HashMap<>();
        invalidMap.put("value", "!!! not base64 !!!");
        try {
            MapConversions.toByteBuffer(invalidMap, mockConverter);
            fail("Expected IllegalArgumentException for invalid Base64 data");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
