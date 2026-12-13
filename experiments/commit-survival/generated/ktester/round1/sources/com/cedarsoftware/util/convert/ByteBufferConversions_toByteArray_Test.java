package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toByteArray_Test {

    // a dummy converter – its behaviour is not relevant for these tests
    private Converter converter;

    /**
     * A minimal {@link Converter} implementation that does nothing but exists
     * to be passed where a non‑null instance is required.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    /**
     * A {@link Converter} that deliberately throws a {@link RuntimeException}
     * when any conversion method is invoked.  The actual conversion logic is
     * irrelevant for the test – we only need the exception to be thrown.
     */
//     private static class ThrowingConverter extends Converter {

        ThrowingConverter() {
//             super(new ConverterOptions());
        }

//         @Override
//         public Object convert(Object from, Class<?> toClass) {
//             throw new RuntimeException("Intentional conversion failure");
//         }
    }

    @BeforeEach
    void setupBeforeEach() {
        converter = mock(Converter.class);
    }

    /**
     * When {@code toByteBuffer} returns {@code null} the method must return the shared
     * {@code EMPTY_BYTE_ARRAY}.
     */
    @Test
    void toByteArray_returnsEmptyArrayWhenBufferIsNull() {
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(any(), any())).thenReturn(null);
            byte[] result = ByteBufferConversions.toByteArray("any input", converter);
            assertArrayEquals(EMPTY_BYTE_ARRAY, result, "Expected EMPTY_BYTE_ARRAY when buffer is null");
        }
    }

    /**
     * When the {@link ByteBuffer} has no remaining bytes (position == limit) the method
     * must also return {@code EMPTY_BYTE_ARRAY}.
     */
    @Test
    void toByteArray_returnsEmptyArrayWhenBufferHasNoRemaining() {
        ByteBuffer emptyBuffer = ByteBuffer.allocate(10);
        // move position to limit → no remaining bytes
        emptyBuffer.position(10);
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(any(), any())).thenReturn(emptyBuffer);
            byte[] result = ByteBufferConversions.toByteArray("irrelevant", converter);
            assertArrayEquals(EMPTY_BYTE_ARRAY, result, "Expected EMPTY_BYTE_ARRAY when buffer has no remaining bytes");
        }
    }

    /**
     * When the {@link ByteBuffer} contains data, the method must return a new byte array
     * containing exactly the remaining bytes.
     */
    @Test
    void toByteArray_returnsCopyOfRemainingBytes() {
        byte[] source = new byte[] { 1, 2, 3, 4, 5 };
        ByteBuffer buffer = ByteBuffer.wrap(source);
        // simulate that first two bytes have been read
        buffer.position(2);
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class, CALLS_REAL_METHODS)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(any(), any())).thenReturn(buffer);
            byte[] result = ByteBufferConversions.toByteArray("dummy", converter);
            byte[] expected = new byte[] { 3, 4, 5 };
            assertArrayEquals(expected, result, "Returned byte array should contain only the remaining bytes");
        }
    }

    /**
     * When the supplied {@link Converter} is {@code null} the call to the internal
     * {@code toByteBuffer} should throw a {@link NullPointerException},
     * which propagates out of {@code toByteArray}.
     */
    @Test
    void toByteArray_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toByteArray(new byte[] { 0x01, 0x02 }, null), "Expected NullPointerException when converter argument is null");
    }

    /**
     * Providing a source object of an unsupported type (e.g. {@link Integer})
     * should cause {@code toByteBuffer} to throw {@link IllegalArgumentException},
     * which propagates unchanged.
     */
    @Test
    void toByteArray_unsupportedSourceType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toByteArray(123, converter), "Expected IllegalArgumentException for unsupported source type");
    }

    /**
     * If the supplied {@link Converter} implementation throws a {@link RuntimeException}
     * during conversion, the exception must propagate out of {@code toByteArray}.
     */
    @Test
    void toByteArray_converterThrowsRuntimeException_propagatesException() {
        Converter throwingConverter = mock(Converter.class);
        when(throwingConverter.convert(any(), any())).thenThrow(new RuntimeException("Conversion failed"));
        assertThrows(RuntimeException.class, () -> ByteBufferConversions.toByteArray("some string", throwingConverter), "Expected RuntimeException to propagate from converter");
    }
}