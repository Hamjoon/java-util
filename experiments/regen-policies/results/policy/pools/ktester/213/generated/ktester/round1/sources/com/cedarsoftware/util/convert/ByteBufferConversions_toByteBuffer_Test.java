package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toByteBuffer_Test {

    private static Converter converter;

    private ByteBuffer originalBuffer;

    @BeforeAll
    static void setupBeforeAll() {
        // The real Converter does not need any special configuration for these tests.
        // It requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @BeforeEach
    void setupBeforeEach() {
        // Default writable buffer used by a few tests – individual tests may replace it.
        originalBuffer = ByteBuffer.allocate(8);
        originalBuffer.put(new byte[] { 10, 20, 30, 40, 50, 60, 70, 80 });
        // ready for reading
        originalBuffer.flip();
    }

    @AfterEach
    void teardownAfterEach() {
        originalBuffer = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    private static Stream<Arguments> validByteBufferProvider() {
        return Stream.of(// Simple heap buffer
        Arguments.of(ByteBuffer.wrap(new byte[] { 10, 20, 30 }), "Simple heap buffer"), // Direct buffer containing a known int value
        Arguments.of((ByteBuffer) ByteBuffer.allocateDirect(4).putInt(0x01020304).flip(), "Direct buffer with int 0x01020304"));
    }

    @Test
    void toByteBuffer_returnsReadOnlyBufferWithSameContent() {
        // Act
        ByteBuffer result = ByteBufferConversions.toByteBuffer(originalBuffer, converter);
        // Assert: result must be a read‑only view of the original buffer
        assertNotNull(result, "Resulting ByteBuffer should not be null");
        assertTrue(result.isReadOnly(), "Resulting ByteBuffer should be read‑only");
        assertEquals(originalBuffer.capacity(), result.capacity(), "Capacity should be unchanged");
        assertEquals(originalBuffer.limit(), result.limit(), "Limit should be unchanged");
        assertEquals(originalBuffer.position(), result.position(), "Position should be unchanged");
        // Verify that the underlying bytes are the same
        byte[] expected = new byte[originalBuffer.remaining()];
        originalBuffer.get(expected);
        // reset for later checks
        originalBuffer.rewind();
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual, "Byte content should be identical");
        // Verify that attempts to modify the read‑only buffer throw the expected exception
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 0));
    }

    @Test
    void toByteBuffer_throwsClassCastExceptionWhenSourceIsNotByteBuffer() {
        // Arrange
        Object notABuffer = "I am not a ByteBuffer";
        // Act & Assert
        assertThrows(ClassCastException.class, () -> ByteBufferConversions.toByteBuffer(notABuffer, converter), "Expected ClassCastException when source is not a ByteBuffer");
    }

    @ParameterizedTest(name = "{1}")
    @MethodSource("validByteBufferProvider")
    void toByteBuffer_validBuffers_returnReadOnlyView(ByteBuffer source, String description) {
        // Act
        ByteBuffer result = ByteBufferConversions.toByteBuffer(source, converter);
        // General assertions common to all valid cases
        assertNotNull(result);
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(source.capacity(), result.capacity(), "Capacity must be preserved");
        assertEquals(source.limit(), result.limit(), "Limit must be preserved");
        assertEquals(source.position(), result.position(), "Position must be preserved");
        // Content‑specific checks
        if (description.startsWith("Simple")) {
            byte[] expected = new byte[] { 10, 20, 30 };
            byte[] actual = new byte[result.remaining()];
            result.get(actual);
            assertArrayEquals(expected, actual, "Content bytes must match");
        } else {
            // Direct buffer case – read back the int
            assertEquals(0x01020304, result.getInt(), "Integer value must be unchanged");
        }
        // Mutation must fail
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 0));
    }

    @Test
    void toByteBuffer_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toByteBuffer(null, converter));
    }

    @Test
    void toByteBuffer_intArray_throwsClassCastException() {
        int[] intArray = new int[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> ByteBufferConversions.toByteBuffer(intArray, converter));
    }

    @Test
    void toByteBuffer_alreadyReadOnlySource_returnsReadOnlyViewWithSameContent() {
        ByteBuffer src = ByteBuffer.wrap(new byte[] { 5, 6, 7 }).asReadOnlyBuffer();
        ByteBuffer result = ByteBufferConversions.toByteBuffer(src, converter);
        assertTrue(result.isReadOnly(), "Result must be read‑only");
        assertEquals(src.capacity(), result.capacity());
        assertEquals(src.limit(), result.limit());
        assertEquals(src.position(), result.position());
        byte[] expected = new byte[] { 5, 6, 7 };
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
        assertThrows(ReadOnlyBufferException.class, () -> result.put((byte) 0));
    }

    @Test
    void toByteBuffer_preservesMarkPosition() {
        ByteBuffer src = ByteBuffer.allocate(10);
        src.put(new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 });
        src.position(3);
        // mark at position 3
        src.mark();
        // move past the mark
        src.position(6);
        ByteBuffer result = ByteBufferConversions.toByteBuffer(src, converter);
        assertTrue(result.isReadOnly());
        // The mark should survive the conversion – calling reset() must bring us back to 3
        result.reset();
        assertEquals(3, result.position(), "After reset() the position should be the marked value");
    }

    @Test
    void toByteBuffer_sliceView_isCorrectReadOnlySlice() {
        // Create a slice that starts at index 2 (value 30) and ends before index 5 (value 50)
        ByteBuffer src = ByteBuffer.wrap(new byte[] { 10, 20, 30, 40, 50, 60 });
        // start at 30
        src.position(2);
        // up to 50 (exclusive)
        src.limit(5);
        // creates a buffer with remaining = 3 (30,40,50)
        src = src.slice();
        ByteBuffer result = ByteBufferConversions.toByteBuffer(src, converter);
        assertTrue(result.isReadOnly());
        assertEquals(0, result.position(), "Slice view should start at position 0");
        assertEquals(3, result.limit(), "Slice view limit should equal remaining bytes (3)");
        assertEquals(3, result.remaining());
        byte[] expected = new byte[] { 30, 40, 50 };
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(expected, actual);
    }

    @Test
    void toByteBuffer_emptyBuffer_isReadOnlyEmpty() {
        ByteBuffer src = ByteBuffer.allocate(0);
        ByteBuffer result = ByteBufferConversions.toByteBuffer(src, converter);
        assertTrue(result.isReadOnly());
        assertEquals(0, result.capacity());
        assertEquals(0, result.position());
        assertEquals(0, result.limit());
        assertEquals(0, result.remaining());
    }

    @Test
    void toByteBuffer_underlyingArrayMutationIsVisible() {
        byte[] backing = new byte[] { 9, 9, 9 };
        ByteBuffer src = ByteBuffer.wrap(backing);
        ByteBuffer result = ByteBufferConversions.toByteBuffer(src, converter);
        assertTrue(result.isReadOnly());
        // Mutate the original array
        backing[0] = 1;
        // The change must be visible through the read‑only view
        result.rewind();
        assertEquals(1, result.get(), "First byte should reflect mutation of backing array");
    }

    @Test
    void toByteBuffer_nonNullConverterDoesNotAffectResult() {
        // Create a dummy Converter that would return null for any conversion.
        Converter dummy = mock(Converter.class);
        when(dummy.convert(any(), any())).thenReturn(null);
        ByteBuffer src = ByteBuffer.wrap(new byte[] { 42 });
        ByteBuffer result = ByteBufferConversions.toByteBuffer(src, dummy);
        assertTrue(result.isReadOnly());
        assertEquals(1, result.remaining());
        assertEquals(42, result.get(), "Byte value must be unchanged regardless of the converter");
    }
}