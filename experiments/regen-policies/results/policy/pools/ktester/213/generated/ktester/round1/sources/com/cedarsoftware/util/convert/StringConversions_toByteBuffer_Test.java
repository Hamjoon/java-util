package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class StringConversions_toByteBuffer_Test {

    private static Converter converter;

    private static Converter defaultConverter;

    /**
     * Simple holder for happy‑path arguments.
     */
    private static class ArgumentsHolder {

        final Object input;

        final Converter converter;

        final byte[] expectedBytes;

        final String description;

        ArgumentsHolder(Object input, Converter converter, byte[] expectedBytes, String description) {
            this.input = input;
            this.converter = converter;
            this.expectedBytes = expectedBytes;
            this.description = description;
        }

        // JUnit 5's @MethodSource expects a single argument, so we wrap the holder.
        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Holder for error‑scenario arguments.
     */
    private static class ErrorCaseHolder {

        final Object input;

        final Converter converter;

        final Class<? extends Throwable> expectedException;

        final String description;

        ErrorCaseHolder(Object input, Converter converter, Class<? extends Throwable> expectedException, String description) {
            this.input = input;
            this.converter = converter;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise a real Converter instance for the happy‑path tests.
//         defaultConverter = new Converter();
        converter = defaultConverter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static references.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Extracts the remaining bytes from a ByteBuffer without altering its state.
     */
    private static byte[] remainingBytes(ByteBuffer bb) {
        // keep original position/limit intact
        ByteBuffer dup = bb.asReadOnlyBuffer();
        byte[] arr = new byte[dup.remaining()];
        dup.get(arr);
        return arr;
    }

    /**
     * Simple {@link Converter} mock that converts any object to its {@code toString()}
     *  UTF‑8 representation.
     */
    private static Converter stringBasedMock() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(byte[].class))).thenAnswer(invocation -> {
            Object src = invocation.getArgument(0);
            return src == null ? new byte[0] : src.toString().getBytes(StandardCharsets.UTF_8);
        });
        return mock;
    }

    /**
     * Data for the “happy path” supported types.
     */
    private static Stream<ArgumentsHolder> happyPathProvider() {
        return Stream.of(// null → empty buffer
        new ArgumentsHolder(null, defaultConverter, new byte[0], "null input should produce an empty buffer"), // empty byte[]
        new ArgumentsHolder(new byte[0], defaultConverter, new byte[0], "empty byte array"), // non‑empty byte[]
        new ArgumentsHolder(new byte[] { 1, 2, 3 }, defaultConverter, new byte[] { 1, 2, 3 }, "raw byte array is wrapped unchanged"), // String (ASCII)
        new ArgumentsHolder("abc", defaultConverter, "abc".getBytes(StandardCharsets.UTF_8), "String → UTF‑8 bytes"), // String (non‑ASCII)
        new ArgumentsHolder("é", defaultConverter, "é".getBytes(StandardCharsets.UTF_8), "String with multibyte UTF‑8 character"), // StringBuilder (CharSequence)
        new ArgumentsHolder(new StringBuilder("xyz"), defaultConverter, "xyz".getBytes(StandardCharsets.UTF_8), "StringBuilder treated like CharSequence"), // CharBuffer
        new ArgumentsHolder(CharBuffer.wrap(new char[] { 'p', 'q' }), defaultConverter, "pq".getBytes(StandardCharsets.UTF_8), "CharBuffer conversion"), // ByteBuffer with zero position
        new ArgumentsHolder(ByteBuffer.wrap(new byte[] { 4, 5, 6 }), defaultConverter, new byte[] { 4, 5, 6 }, "ByteBuffer (position 0)"), // ByteBuffer with non‑zero position
        new ArgumentsHolder(ByteBuffer.wrap(new byte[] { 10, 20, 30, 40 }).position(2), defaultConverter, new byte[] { 30, 40 }, "ByteBuffer with position 2 → only remaining bytes"), // Read‑only ByteBuffer
        new ArgumentsHolder(ByteBuffer.wrap(new byte[] { 7, 8, 9 }).asReadOnlyBuffer(), defaultConverter, new byte[] { 7, 8, 9 }, "Read‑only ByteBuffer should still be converted"), // Sliced view
        new ArgumentsHolder(ByteBuffer.wrap(new byte[] { 1, 2, 3, 4, 5 }).position(1).limit(4).slice(), defaultConverter, new byte[] { 2, 3, 4 }, "Sliced ByteBuffer view"));
    }

    /**
     * Data for error‑handling scenarios that involve a custom {@link Converter}.
     */
    private static Stream<ErrorCaseHolder> errorCaseProvider() {
        return Stream.of(// Unsupported type with a converter that throws IllegalArgumentException
        new ErrorCaseHolder(new Object(), mockConverterThrowing(IllegalArgumentException.class, "unsupported type"), IllegalArgumentException.class, "Converter throws IllegalArgumentException for unknown type"), // Converter returns null → NPE from ByteBuffer.wrap
        new ErrorCaseHolder(new Object(), mockConverterReturning(null), NullPointerException.class, "Converter returns null byte[] leading to NPE"), // Converter throws unchecked RuntimeException
        new ErrorCaseHolder("test", mockConverterThrowing(RuntimeException.class, "converter failure"), RuntimeException.class, "Converter throws RuntimeException, should propagate"), // Converter throws specific IllegalStateException
        new ErrorCaseHolder(new Object(), mockConverterThrowing(IllegalStateException.class, "bad state"), IllegalStateException.class, "Converter throws IllegalStateException, should propagate"), // Converter returns wrong type (int[])
        new ErrorCaseHolder("123", mockConverterReturning(new int[] { 1, 2, 3 }), ClassCastException.class, "Converter returns int[] instead of byte[], causing ClassCastException"));
    }

    /**
     * Returns a mock {@link Converter} that throws the given exception type when
     *  {@code convert(..., byte[].class)} is invoked.
     */
    private static Converter mockConverterThrowing(Class<? extends Throwable> exClass, String message) {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(byte[].class))).thenThrow(createException(exClass, message));
        return mock;
    }

    /**
     * Returns a mock {@link Converter} that returns the supplied object (may be null or of wrong type).
     */
    private static Converter mockConverterReturning(Object returnValue) {
        Converter mock = mock(Converter.class);
        // Use thenAnswer so the return type can be anything (including null or a wrong type).
        when(mock.convert(any(), eq(byte[].class))).thenAnswer(invocation -> returnValue);
        return mock;
    }

    /**
     * Utility to instantiate an exception of the requested type with a message.
     */
    private static Throwable createException(Class<? extends Throwable> exClass, String message) {
        try {
            return exClass.getConstructor(String.class).newInstance(message);
        } catch (Exception e) {
            // Fallback – wrap in RuntimeException if reflective construction fails.
            return new RuntimeException(message, e);
        }
    }

    @Test
    void toByteBuffer_givenNull_returnsEmptyBuffer() {
        ByteBuffer result = StringConversions.toByteBuffer(null, converter);
        assertNotNull(result, "Resulting ByteBuffer should never be null");
        assertEquals(0, result.remaining(), "ByteBuffer for null input should be empty");
    }

    @Test
    void toByteBuffer_givenByteArray_wrapsArrayContents() {
        byte[] source = new byte[] { 1, 2, 3, 4 };
        ByteBuffer result = StringConversions.toByteBuffer(source, converter);
        assertNotNull(result);
        assertEquals(source.length, result.remaining());
        // Verify each byte matches the source array.
        for (byte b : source) {
            assertEquals(b, result.get());
        }
    }

    @Test
    void toByteBuffer_givenString_convertsUsingUTF8() {
        String text = "abcXYZ";
        ByteBuffer result = StringConversions.toByteBuffer(text, converter);
        assertNotNull(result);
        byte[] expected = text.getBytes(StandardCharsets.UTF_8);
        assertEquals(expected.length, result.remaining());
        for (byte b : expected) {
            assertEquals(b, result.get());
        }
    }

    @Test
    void toByteBuffer_givenByteBuffer_copiesContent() {
        byte[] data = new byte[] { 9, 8, 7 };
        ByteBuffer source = ByteBuffer.wrap(data);
        ByteBuffer result = StringConversions.toByteBuffer(source, converter);
        assertNotNull(result);
        assertEquals(data.length, result.remaining());
        // Ensure the content is identical.
        for (byte b : data) {
            assertEquals(b, result.get());
        }
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("happyPathProvider")
    void toByteBuffer_happyPath(ArgumentsHolder holder) {
        ByteBuffer result = StringConversions.toByteBuffer(holder.input, holder.converter);
        assertNotNull(result, "Resulting ByteBuffer must not be null");
        assertArrayEquals(holder.expectedBytes, remainingBytes(result), "ByteBuffer content does not match expectation");
    }

    @Test
    void toByteBuffer_directByteBuffer_throwsUnsupportedOperationException() {
        ByteBuffer direct = ByteBuffer.allocateDirect(4);
        assertThrows(UnsupportedOperationException.class, () -> StringConversions.toByteBuffer(direct, defaultConverter), "Direct ByteBuffer should trigger UnsupportedOperationException");
    }

    @Test
    void toByteBuffer_directReadOnlyByteBuffer_throwsUnsupportedOperationException() {
        ByteBuffer directReadOnly = ByteBuffer.allocateDirect(4).asReadOnlyBuffer();
        assertThrows(UnsupportedOperationException.class, () -> StringConversions.toByteBuffer(directReadOnly, defaultConverter), "Read‑only direct ByteBuffer should also trigger UnsupportedOperationException");
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("errorCaseProvider")
    void toByteBuffer_errorScenarios(ErrorCaseHolder holder) {
        assertThrows(holder.expectedException, () -> StringConversions.toByteBuffer(holder.input, holder.converter), holder.description);
    }

    @Test
    void toByteBuffer_nullConverter_andUnsupportedObject_throwsIllegalArgumentException() {
        // The implementation ultimately calls toByteArray which validates the converter.
        assertThrows(IllegalArgumentException.class, () -> StringConversions.toByteBuffer(new Object(), null), "Passing null Converter for an unsupported type must raise IllegalArgumentException");
    }
}