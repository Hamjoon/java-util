package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.util.Base64;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.VALUE;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toMap_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    @Test
    void toMap_ArrayBackedBuffer_EncodesSliceCorrectly() {
        // Arrange – create an array‑backed ByteBuffer with a non‑zero position/limit
        byte[] source = new byte[] { 1, 2, 3, 4, 5 };
        ByteBuffer buffer = ByteBuffer.wrap(source);
        // start at element 2
        buffer.position(1);
        // end before element 5 (remaining = 3 bytes: 2,3,4)
        buffer.limit(4);
        int originalPosition = buffer.position();
        // Expected Base64 of the slice {2,3,4}
        byte[] slice = new byte[] { 2, 3, 4 };
        String expectedEncoded = Base64.getEncoder().encodeToString(slice);
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) ByteBufferConversions.toMap(buffer, converter);
        // Assert
        assertNotNull(result, "Result map should not be null");
        assertEquals(1, result.size(), "Result map should contain exactly one entry");
        assertTrue(result.containsKey(VALUE), "Result map should contain the VALUE key");
        assertEquals(expectedEncoded, result.get(VALUE), "Encoded value does not match expected Base64 slice");
        assertEquals(originalPosition, buffer.position(), "ByteBuffer position must be restored after conversion");
    }

    @Test
    void toMap_DirectBuffer_EncodesAllBytesAndRestoresPosition() {
        // Arrange – create a direct (non‑array‑backed) ByteBuffer
        ByteBuffer direct = ByteBuffer.allocateDirect(5);
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        direct.put(data);
        // prepare for reading (position = 0, limit = 5)
        direct.flip();
        int originalPosition = direct.position();
        // Expected Base64 of the whole array
        String expectedEncoded = Base64.getEncoder().encodeToString(data);
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) ByteBufferConversions.toMap(direct, converter);
        // Assert
        assertNotNull(result, "Result map should not be null");
        assertEquals(1, result.size(), "Result map should contain exactly one entry");
        assertTrue(result.containsKey(VALUE), "Result map should contain the VALUE key");
        assertEquals(expectedEncoded, result.get(VALUE), "Encoded value does not match expected Base64");
        assertEquals(originalPosition, direct.position(), "ByteBuffer position must be restored after conversion");
    }

    /* --------------------------------------------------------------
     *  Test group: testArrayBackedFullBuffer
     * -------------------------------------------------------------- */
    @Test
    void testArrayBackedFullBuffer() {
        // Arrange – full array‑backed buffer, no position/limit manipulation
        ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
        // should be 0
        int originalPosition = buffer.position();
        // Expected Base64 of the whole array {1,2,3,4}
        String expected = Base64.getEncoder().encodeToString(new byte[] { 1, 2, 3, 4 });
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) ByteBufferConversions.toMap(buffer, converter);
        // Assert
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(VALUE), "Result map must contain the VALUE key");
        assertEquals(expected, result.get(VALUE), "Encoded Base64 value does not match expected");
        assertEquals(originalPosition, buffer.position(), "ByteBuffer position must be unchanged after conversion");
    }

    /* --------------------------------------------------------------
     *  Test group: testArrayBackedPartialSlice
     * -------------------------------------------------------------- */
    @Test
    void testArrayBackedPartialSlice() {
        // Arrange – array‑backed buffer with a slice (position=1, limit=4)
        ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 10, 20, 30, 40, 50 });
        buffer.position(1);
        // remaining bytes are 20,30,40
        buffer.limit(4);
        int originalPosition = buffer.position();
        // Expected Base64 of the slice {20,30,40}
        String expected = Base64.getEncoder().encodeToString(new byte[] { 20, 30, 40 });
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) ByteBufferConversions.toMap(buffer, converter);
        // Assert
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(VALUE), "Result map must contain the VALUE key");
        assertEquals(expected, result.get(VALUE), "Encoded Base64 slice does not match expected");
        assertEquals(originalPosition, buffer.position(), "ByteBuffer position must be restored after conversion");
    }

    /* --------------------------------------------------------------
     *  Test group: testDirectBufferCopy
     * -------------------------------------------------------------- */
    @Test
    void testDirectBufferCopy() {
        // Arrange – direct (non‑array‑backed) buffer
        ByteBuffer direct = ByteBuffer.allocateDirect(3);
        direct.put(new byte[] { 5, 6, 7 });
        // position=0, limit=3
        direct.flip();
        int originalPosition = direct.position();
        // Expected Base64 of the whole buffer {5,6,7}
        String expected = Base64.getEncoder().encodeToString(new byte[] { 5, 6, 7 });
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) ByteBufferConversions.toMap(direct, converter);
        // Assert
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(VALUE), "Result map must contain the VALUE key");
        assertEquals(expected, result.get(VALUE), "Encoded Base64 value does not match expected");
        assertEquals(originalPosition, direct.position(), "ByteBuffer position must be restored after conversion");
    }

    /* --------------------------------------------------------------
     *  Test group: testEmptyBuffer
     * -------------------------------------------------------------- */
    @Test
    void testEmptyBuffer() {
        // Arrange – buffer with capacity 0
        ByteBuffer empty = ByteBuffer.allocate(0);
        int originalPosition = empty.position();
        // Expected empty Base64 string
        String expected = "";
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) ByteBufferConversions.toMap(empty, converter);
        // Assert
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(VALUE), "Result map must contain the VALUE key");
        assertEquals(expected, result.get(VALUE), "Empty buffer should produce empty Base64 string");
        assertEquals(originalPosition, empty.position(), "ByteBuffer position must remain unchanged for empty buffer");
    }

    /* --------------------------------------------------------------
     *  Test group: testZeroRemainingBuffer
     * -------------------------------------------------------------- */
    @Test
    void testZeroRemainingBuffer() {
        // Arrange – position equals limit, so no remaining bytes
        ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 9, 8, 7 });
        buffer.position(3);
        buffer.limit(3);
        int originalPosition = buffer.position();
        // Expected empty Base64 string
        String expected = "";
        // Act
        @SuppressWarnings("unchecked")
        Map<String, Object> result = (Map<String, Object>) ByteBufferConversions.toMap(buffer, converter);
        // Assert
        assertNotNull(result, "Result map must not be null");
        assertEquals(1, result.size(), "Result map must contain exactly one entry");
        assertTrue(result.containsKey(VALUE), "Result map must contain the VALUE key");
        assertEquals(expected, result.get(VALUE), "Zero‑remaining buffer should produce empty Base64 string");
        assertEquals(originalPosition, buffer.position(), "ByteBuffer position must be unchanged when there are no remaining bytes");
    }

    /* --------------------------------------------------------------
     *  Test group: testNullFromArgument
     * -------------------------------------------------------------- */
    @Test
    void testNullFromArgument() {
        // Arrange – null 'from' argument, converter can be null as well
        Object from = null;
        Converter nullConverter = null;
        // Act & Assert – expect NullPointerException due to the cast inside toMap
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toMap(from, nullConverter), "Calling toMap with a null 'from' should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Test group: testInvalidFromType
     * -------------------------------------------------------------- */
    @Test
    void testInvalidFromType() {
        // Arrange – an object that is not a ByteBuffer
        Object from = "not a ByteBuffer";
        // Converter can be null; it is not used by the method
        Converter nullConverter = null;
        // Act & Assert – expect ClassCastException when the method attempts the cast
        assertThrows(ClassCastException.class, () -> ByteBufferConversions.toMap(from, nullConverter), "Calling toMap with a non‑ByteBuffer argument should throw ClassCastException");
    }
}