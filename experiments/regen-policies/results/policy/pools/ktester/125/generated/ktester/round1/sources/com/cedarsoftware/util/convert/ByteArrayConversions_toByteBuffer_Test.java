package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toByteBuffer_Test {

    @Mock
    private Converter // not used by the method, but required for signature
    mockConverter;

    private static Stream<Arguments> nonByteArrayProvider() {
        return Stream.of(// String
        Arguments.of("hello"), // int[]
        Arguments.of(new int[] { 1, 2, 3 }), // boxed Byte
        Arguments.of(Byte.valueOf((byte) 5)), // short[]
        Arguments.of(new short[] { 1, 2 }), // long[]
        Arguments.of(new long[] { 1L, 2L }), // boolean[]
        Arguments.of(new boolean[] { true, false }), // float[]
        Arguments.of(new float[] { 1.0f, 2.0f }), // double[]
        Arguments.of(new double[] { 1.0, 2.0 }), // String[]
        Arguments.of(new String[] { "a", "b" }), // byte[][]
        Arguments.of(new byte[][] { { 1, 2 }, { 3, 4 } }));
    }

    @Test
    void toByteBuffer_WithValidByteArray_ReturnsCorrectByteBuffer() {
        // GIVEN
        byte[] source = new byte[] { 10, 20, 30, 40 };
        // WHEN
        ByteBuffer result = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting ByteBuffer should not be null");
        assertEquals(source.length, result.remaining(), "ByteBuffer should contain the same number of bytes");
        byte[] actual = new byte[result.remaining()];
        result.get(actual);
        assertArrayEquals(source, actual, "ByteBuffer contents must match the source array");
    }

    @Test
    void toByteBuffer_WithNullArray_ThrowsNullPointerException() {
        // GIVEN
        byte[] source = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toByteBuffer(source, mockConverter), "Calling toByteBuffer with a null byte[] should throw NPE");
    }

    @Test
    void toByteBuffer_WithNonByteArray_ThrowsClassCastException() {
        // GIVEN
        Object notAByteArray = "not a byte array";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> ByteArrayConversions.toByteBuffer(notAByteArray, mockConverter), "Calling toByteBuffer with a non‑byte[] should throw ClassCastException");
    }

    @Test
    void toByteBuffer_WithEmptyArray_ReturnsEmptyBuffer() {
        byte[] source = new byte[0];
        ByteBuffer buf = ByteArrayConversions.toByteBuffer(source, mockConverter);
        assertNotNull(buf);
        assertEquals(0, buf.capacity());
        assertEquals(0, buf.remaining());
    }

    @Test
    void toByteBuffer_WithSignedBytes_PreservesValues() {
        byte[] source = new byte[] { 127, (byte) -128, 0 };
        ByteBuffer buf = ByteArrayConversions.toByteBuffer(source, mockConverter);
        assertEquals(source.length, buf.remaining());
        byte[] actual = new byte[buf.remaining()];
        buf.get(actual);
        assertArrayEquals(source, actual);
    }

    @Test
    void toByteBuffer_ConverterIsIgnored_EvenIfItThrows() {
        // Configure the mock to throw on any method call, but make the stubbing lenient
        // because the method under test never uses the converter.
        lenient().doThrow(new RuntimeException("Should not be called")).when(mockConverter).convert(any(), any());
        byte[] source = new byte[] { 9, 8, 7 };
        // The method never touches the converter, so no exception should be thrown
        ByteBuffer buf = ByteArrayConversions.toByteBuffer(source, mockConverter);
        assertNotNull(buf);
        assertEquals(3, buf.remaining());
        byte[] actual = new byte[buf.remaining()];
        buf.get(actual);
        assertArrayEquals(source, actual);
    }

    @Test
    void toByteBuffer_ModifyOriginalArray_ReflectedInBuffer() {
        byte[] source = new byte[] { 10, 20, 30 };
        ByteBuffer buf = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // Change the original array after wrapping
        source[0] = 99;
        // Buffer should see the change because it shares the backing array
        assertEquals(99, buf.get(0));
    }

    @Test
    void toByteBuffer_ModifyBuffer_ReflectedInOriginalArray() {
        byte[] source = new byte[] { 40, 50, 60 };
        ByteBuffer buf = ByteArrayConversions.toByteBuffer(source, mockConverter);
        // Modify the buffer directly
        buf.put(1, (byte) 55);
        // Original array must reflect the modification
        assertEquals(55, source[1]);
    }

    @Test
    void toByteBuffer_WithLargeArray_WrapsCorrectly() {
        final int size = 65536;
        byte[] source = new byte[size];
        // Fill with a repeating pattern 0..255
        for (int i = 0; i < size; i++) {
            source[i] = (byte) (i & 0xFF);
        }
        ByteBuffer buf = ByteArrayConversions.toByteBuffer(source, mockConverter);
        assertEquals(size, buf.capacity());
        assertEquals(0, buf.position());
        assertEquals(size, buf.limit());
        // Verify a few random positions
        assertEquals((byte) 0, buf.get(0));
        assertEquals((byte) 255, buf.get(255));
        // pattern repeats
        assertEquals((byte) 0, buf.get(256));
        assertEquals((byte) (size - 1 & 0xFF), buf.get(size - 1));
    }
}
