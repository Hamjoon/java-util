package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toByteBuffer_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    @Test
    void toByteBuffer_successfulConversion_usingValueKey() {
        // given
        String original = "hello";
        String base64 = Base64.getEncoder().encodeToString(original.getBytes(StandardCharsets.UTF_8));
        Map<String, Object> map = Map.of("value", base64);
        // when
        ByteBuffer result = MapConversions.toByteBuffer(map, mockConverter);
        // then
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(original.getBytes(StandardCharsets.UTF_8), actual);
    }

    @Test
    void toByteBuffer_successfulConversion_usingVKey() {
        // given
        String original = "Another test";
        String base64 = Base64.getEncoder().encodeToString(original.getBytes(StandardCharsets.UTF_8));
        // alternative key
        Map<String, Object> map = Map.of("_v", base64);
        // when
        ByteBuffer result = MapConversions.toByteBuffer(map, mockConverter);
        // then
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(original.getBytes(StandardCharsets.UTF_8), actual);
    }

    @Test
    void toByteBuffer_missingValue_throwsException() {
        // given
        Map<String, Object> map = Map.of("otherKey", "ignored");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Missing or null 'value' or '_v'"));
    }

    @Test
    void toByteBuffer_nullValue_throwsException() {
        // given – a map that contains a null value for the preferred key.
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Missing or null 'value' or '_v'"));
    }

    @Test
    void toByteBuffer_nonStringValue_throwsException() {
        // given – not a String
        Map<String, Object> map = Map.of("value", 12345);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Value must be a Base64-encoded String"));
    }

    @Test
    void toByteBuffer_invalidBase64_throwsException() {
        // given
        Map<String, Object> map = Map.of("value", "!!! not base64 !!!");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Invalid Base64 encoding"));
    }

    /* --------------------------------------------------------------
     *  Missing both required keys
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_missingBothKeys_throwsException() {
        // given
        Map<String, Object> map = Map.of("otherKey", "ignored");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Missing or null 'value' or '_v'"));
    }

    /* --------------------------------------------------------------
     *  Null value for the preferred "value" key
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_nullValueForValueKey_throwsException() {
        // given – a map with a null value for the "value" key.
        Map<String, Object> map = new HashMap<>();
        map.put("value", null);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Missing or null 'value' or '_v'"));
    }

    /* --------------------------------------------------------------
     *  Null value for the alternative "_v" key
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_nullValueForVKey_throwsException() {
        // given – a map with a null value for the "_v" key.
        Map<String, Object> map = new HashMap<>();
        map.put("_v", null);
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Missing or null 'value' or '_v'"));
    }

    /* --------------------------------------------------------------
     *  Empty Base64 string (zero‑length payload)
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_emptyBase64_returnsEmptyByteBuffer() {
        // given
        Map<String, Object> map = Map.of("value", "");
        // when
        ByteBuffer result = MapConversions.toByteBuffer(map, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(0, result.remaining());
        assertEquals(0, result.capacity());
    }

    /* --------------------------------------------------------------
     *  Whitespace‑only Base64 string
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_whitespaceOnlyBase64_throwsException() {
        // given
        Map<String, Object> map = Map.of("value", "   ");
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> MapConversions.toByteBuffer(map, mockConverter));
        assertTrue(ex.getMessage().contains("Invalid Base64 encoding"));
    }

    /* --------------------------------------------------------------
     *  Large payload conversion (1 KB of 0x7F)
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_largePayload_successfulConversion() {
        // given: 1024 bytes each equal to 0x7F
        byte[] payload = new byte[1024];
        Arrays.fill(payload, (byte) 0x7F);
        String base64 = Base64.getEncoder().encodeToString(payload);
        Map<String, Object> map = Map.of("value", base64);
        // when
        ByteBuffer result = MapConversions.toByteBuffer(map, mockConverter);
        // then
        assertNotNull(result);
        assertEquals(1024, result.remaining());
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(payload, actual);
    }

    /* --------------------------------------------------------------
     *  Non‑null Converter argument (ignored by implementation)
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_nonNullConverter_isIgnored() {
        // given a non‑null Converter instance – the method does not use it.
        // The mockConverter created by Mockito is sufficient for this purpose.
        Converter nonNullConverter = mockConverter;
        String original = "hello";
        String base64 = Base64.getEncoder().encodeToString(original.getBytes(StandardCharsets.UTF_8));
        Map<String, Object> map = Map.of("value", base64);
        // when
        ByteBuffer result = MapConversions.toByteBuffer(map, nonNullConverter);
        // then
        assertNotNull(result);
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(original.getBytes(StandardCharsets.UTF_8), actual);
    }

    /* --------------------------------------------------------------
     *  Null 'from' argument – should raise NullPointerException
     * -------------------------------------------------------------- */
    @Test
    void toByteBuffer_nullFrom_throwsNullPointerException() {
        // when / then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> MapConversions.toByteBuffer(null, mockConverter));
        // The exact message is not part of the contract; we only assert the type.
    }
}
