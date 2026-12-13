package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toByteBuffer_Test {

    /**
     * The {@link Converter} instance used for all tests.
     */
    private static Converter converter;

    /* --------------------------------------------------------------
     *  Tests that involve a custom (mocked) Converter
     * -------------------------------------------------------------- */
    @Mock
    Converter // injected by MockitoExtension
    mockConverter;

    /**
     * Helper holder for the parameterised test.
     */
    private static final class ArgumentsHolder {

        final Object from;

        final Converter converter;

        final int expectedRemaining;

        final String description;

        ArgumentsHolder(Object from, Converter converter, int expectedRemaining, String description) {
            this.from = from;
            this.converter = converter;
            this.expectedRemaining = expectedRemaining;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // The library now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Ensure the mock returns a non‑null {@link ConverterOptions}.
     */
    @BeforeEach
    void stubMockOptions() {
//         when(mockConverter.getOptions()).thenReturn(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Helper that extracts the byte array from a {@link ByteBuffer} without altering its position.
     */
    private static byte[] toByteArray(ByteBuffer buffer) {
        ByteBuffer dup = buffer.duplicate();
        byte[] bytes = new byte[dup.remaining()];
        dup.get(bytes);
        return bytes;
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for null / empty inputs
     * -------------------------------------------------------------- */
    private static Stream<ArgumentsHolder> nullAndEmptyProvider() {
        return Stream.of(// both arguments null – the method should treat it as “null source”
        new ArgumentsHolder(null, null, 0, "When both arguments are null the method should delegate to toByteArray which returns an empty byte array, resulting in an empty ByteBuffer."), // empty byte array with null converter
        new ArgumentsHolder(new byte[0], null, 0, "An empty byte[] should be wrapped directly, producing an empty ByteBuffer."));
    }

    @Test
    void toByteBuffer_fromByteArray_returnsWrappedBytes() {
        byte[] source = new byte[] { 10, 20, 30, 40 };
        ByteBuffer result = StringConversions.toByteBuffer(source, converter);
        assertNotNull(result, "Resulting ByteBuffer must not be null");
        assertEquals(source.length, result.remaining(), "ByteBuffer should contain exactly the same number of bytes as the source array");
        assertArrayEquals(source, toByteArray(result), "The content of the ByteBuffer must match the original byte array");
    }

    @Test
    void toByteBuffer_fromString_returnsUtf8EncodedBytes() {
        String source = "Hello, 世界";
        ByteBuffer result = StringConversions.toByteBuffer(source, converter);
        assertNotNull(result);
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, toByteArray(result), "String should be encoded to UTF‑8 bytes and wrapped in the ByteBuffer");
    }

    @Test
    void toByteBuffer_fromByteBuffer_returnsCopyOfOriginalBytes() {
        byte[] original = new byte[] { 1, 2, 3, 4, 5 };
        ByteBuffer source = ByteBuffer.wrap(original).asReadOnlyBuffer();
        ByteBuffer result = StringConversions.toByteBuffer(source, converter);
        assertNotNull(result);
        assertNotSame(source, result, "Resulting ByteBuffer should be a new instance, not the original");
        assertArrayEquals(original, toByteArray(result), "Content of the resulting ByteBuffer must match the original bytes");
    }

    @Test
    void toByteBuffer_fromNull_returnsEmptyByteBuffer() {
        ByteBuffer result = StringConversions.toByteBuffer(null, converter);
        assertNotNull(result, "Result should never be null even for a null source");
        assertEquals(0, result.remaining(), "A null source must produce an empty ByteBuffer (no remaining bytes)");
        // The implementation returns a fresh empty buffer; we only need to verify emptiness.
        assertEquals(ByteBuffer.wrap(new byte[0]), result, "Resulting buffer must be an empty ByteBuffer");
    }

    @Test
    void toByteBuffer_fromUnsupportedType_throwsException() {
        Object unsupported = new Object();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByteBuffer(unsupported, converter), "Converting an unsupported type should throw IllegalArgumentException");
        assertTrue(ex.getMessage().contains("byte[]"), "Exception message should indicate that conversion to byte[] failed");
    }

    @ParameterizedTest(name = "{index}: {2} – {3}")
    @MethodSource("nullAndEmptyProvider")
    void toByteBuffer_nullOrEmptyInputs(ArgumentsHolder holder) {
        ByteBuffer result = StringConversions.toByteBuffer(holder.from, holder.converter);
        assertNotNull(result, "Result must never be null");
        assertEquals(holder.expectedRemaining, result.remaining(), "ByteBuffer should have the expected number of remaining bytes");
        assertEquals(holder.expectedRemaining, result.capacity(), "ByteBuffer capacity should match the expected size for empty inputs");
    }

    @Test
    void toByteBuffer_fromCharBuffer_returnsUtf8EncodedBytes() {
        CharBuffer source = CharBuffer.wrap("abcXYZ");
        ByteBuffer result = StringConversions.toByteBuffer(source, converter);
        assertNotNull(result);
        byte[] expected = "abcXYZ".getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, toByteArray(result));
    }

    @Test
    void toByteBuffer_customConverter_returnsProvidedBytes() {
        byte[] mockedBytes = new byte[] { 0x10, 0x20, 0x30 };
        when(mockConverter.convert(eq("custom"), eq(byte[].class))).thenReturn(mockedBytes);
        ByteBuffer result = StringConversions.toByteBuffer("custom", mockConverter);
        assertNotNull(result);
        assertArrayEquals(mockedBytes, toByteArray(result));
        verify(mockConverter).convert(eq("custom"), eq(byte[].class));
    }

    @Test
    void toByteBuffer_converterReturnsNull_throwsNPE() {
        when(mockConverter.convert(any(), eq(byte[].class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> StringConversions.toByteBuffer("anyValue", mockConverter));
        // No “unnecessary stubbing” because the convert stub is actually used.
    }

    @Test
    void toByteBuffer_converterThrowsException_propagatesIt() {
        when(mockConverter.convert(any(), eq(byte[].class))).thenThrow(new IllegalStateException("converter failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toByteBuffer("trigger", mockConverter));
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void toByteBuffer_unsupportedTypeWithNonByteArrayReturningConverter_throwsClassCastException() {
        when(mockConverter.convert(any(), eq(byte[].class))).thenAnswer(invocation -> (byte[]) (Object) new Object());
        assertThrows(ClassCastException.class, () -> StringConversions.toByteBuffer(new Object(), mockConverter));
    }

    @Test
    void toByteBuffer_nullSourceWithNonNullConverter_propagatesConverterException() {
        when(mockConverter.convert(isNull(), eq(byte[].class))).thenThrow(new IllegalArgumentException("null not allowed"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toByteBuffer(null, mockConverter));
        assertEquals("null not allowed", ex.getMessage());
    }
}