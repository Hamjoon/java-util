package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toCharArray_Test {

    /**
     * Shared {@link Converter} instance used by the tests.
     */
    private static Converter sharedConverter;

    /* --------------------------------------------------------------
     *  Dummy Converter instances used in the parameterised tests.
     * -------------------------------------------------------------- */
    private static final Converter IDENTITY = mock(Converter.class);

    private static final Converter ASCII = mock(Converter.class);

    private static final Converter REVERSE = mock(Converter.class);

    private static final Converter THROWING = mock(Converter.class);

    /**
     * Identity converter – returns the source unchanged.
     */
//     public static final class IdentityConverter extends Converter {

        public static final IdentityConverter INSTANCE = new IdentityConverter();

//         private IdentityConverter() {
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            return (T) source;
        }
    }

    /**
     * Simple ASCII byte‑array converter – stub implementation.
     */
//     public static final class AsciiByteArrayConverter extends Converter {

        public static final AsciiByteArrayConverter INSTANCE = new AsciiByteArrayConverter();

//         private AsciiByteArrayConverter() {
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            // Not used in the tests – return null.
            return null;
        }
    }

    /**
     * Converter that reverses a {@link String}.
     */
//     public static final class ReverseStringConverter extends Converter {

        public static final ReverseStringConverter INSTANCE = new ReverseStringConverter();

//         private ReverseStringConverter() {
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object source, Class<T> target) {
            if (source instanceof String) {
                StringBuilder sb = new StringBuilder((String) source);
                return (T) sb.reverse().toString();
            }
            return null;
        }
    }

    /**
     * Converter that deliberately throws an exception.
     */
//     public static final class ThrowingConverter extends Converter {

        public static final ThrowingConverter INSTANCE = new ThrowingConverter();

//         private ThrowingConverter() {
        }

        @Override
        public <T> T convert(Object source, Class<T> target) {
            throw new IllegalStateException("Intentional exception from ThrowingConverter");
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // A simple mock is sufficient – the real conversion logic is never exercised
        // because the static {@code CharBufferConversions} calls are mocked.
        sharedConverter = mock(Converter.class);
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    /* --------------------------------------------------------------
     *  Helper methods to build expected char[] from a string literal.
     * -------------------------------------------------------------- */
    private static char[] chars(String s) {
        return s != null ? s.toCharArray() : null;
    }

    /**
     * Direct {@link CharBuffer} sources (including a read‑only buffer).
     */
    private static Stream<Arguments> directCharBufferSources() {
        return Stream.of(Arguments.of(CharBuffer.wrap("abc"), IDENTITY, chars("abc"), "CharBuffer source should return the same characters."), Arguments.of(CharBuffer.wrap("readonly").asReadOnlyBuffer(), IDENTITY, ReadOnlyBufferException.class, "Read‑only CharBuffer should propagate ReadOnlyBufferException."));
    }

    /**
     * Sources that are {@link CharSequence} implementations.
     */
    private static Stream<Arguments> charSequenceSources() {
        return Stream.of(Arguments.of(new StringBuilder("xyz"), IDENTITY, chars("xyz"), "StringBuilder should be converted to the same characters."), Arguments.of(new StringBuffer("world"), IDENTITY, chars("world"), "StringBuffer should be converted to the same characters."));
    }

    /**
     * Plain {@link String} sources.
     */
    private static Stream<Arguments> stringSources() {
        return Stream.of(Arguments.of("Hello", IDENTITY, chars("Hello"), "String should be converted to its char array."));
    }

    /**
     * Byte‑array sources using the ASCII converter.
     */
    private static Stream<Arguments> asciiByteArraySources() {
        return Stream.of(Arguments.of(new byte[] { 97, 98, 99 }, ASCII, chars("abc"), "ASCII byte array should map to corresponding characters."), Arguments.of(new byte[] {}, ASCII, new char[0], "Empty byte array should yield an empty char array."));
    }

    /**
     * {@link ByteBuffer} sources using the ASCII converter.
     */
    private static Stream<Arguments> asciiByteBufferSources() {
        return Stream.of(Arguments.of(ByteBuffer.wrap(new byte[] { 100, 101, 102 }), ASCII, chars("def"), "ByteBuffer wrapping ASCII bytes should be converted correctly."), Arguments.of(ByteBuffer.allocate(0), ASCII, new char[0], "Empty ByteBuffer should yield an empty char array."));
    }

    /**
     * Raw {@code char[]} sources.
     */
    private static Stream<Arguments> charArraySources() {
        return Stream.of(Arguments.of(new char[] { 'x', 'y', 'z' }, IDENTITY, new char[] { 'x', 'y', 'z' }, "Raw char[] should be returned unchanged with identity converter."), Arguments.of(new char[] {}, IDENTITY, new char[] {}, "Empty char[] should be returned unchanged."));
    }

    /**
     * Null source – expected result is {@code null}.
     */
    private static Stream<Arguments> nullSource() {
        return Stream.of(Arguments.of(null, IDENTITY, null, "Null source should result in a null char[]."));
    }

    /**
     * Null converter – should throw NPE.
     */
    private static Stream<Arguments> nullConverter() {
        return Stream.of(Arguments.of("abc", null, NullPointerException.class, "Passing a null converter must throw NullPointerException."));
    }

    /**
     * Converter that transforms the input (reverse string).
     */
    private static Stream<Arguments> converterTransformsInput() {
        return Stream.of(Arguments.of("123", REVERSE, chars("321"), "ReverseStringConverter should reverse the characters."));
    }

    /**
     * Unsupported source type – expect IllegalArgumentException.
     */
    private static Stream<Arguments> unsupportedSource() {
        return Stream.of(Arguments.of(Integer.valueOf(42), IDENTITY, IllegalArgumentException.class, "Unsupported source type should cause IllegalArgumentException."));
    }

    /**
     * Converter that deliberately throws an exception.
     */
    private static Stream<Arguments> converterInducedException() {
        return Stream.of(Arguments.of("trigger", THROWING, IllegalStateException.class, "A converter that throws should propagate its exception."));
    }

    @Test
    void testToCharArray_DelegatesToCharBufferConversions() {
        String source = "Hello World";
        char[] expected = source.toCharArray();
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(sharedConverter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(source, sharedConverter);
            assertArrayEquals(expected, result, "The char[] returned by toCharArray should match the mocked value.");
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(sharedConverter)), times(1));
        }
    }

    @Test
    void testToCharArray_NullInputReturnsEmptyArray() {
        char[] expected = new char[0];
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(isNull(), eq(sharedConverter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(null, sharedConverter);
            assertNotNull(result, "Result should never be null.");
            assertEquals(0, result.length, "Resulting array should be empty for a null input.");
            mocked.verify(() -> CharBufferConversions.toCharArray(isNull(), eq(sharedConverter)), times(1));
        }
    }

    @Test
    void testToCharArray_ByteBufferInput() {
        byte[] bytes = "ByteBuffer".getBytes();
        ByteBuffer byteBuffer = ByteBuffer.wrap(bytes);
        char[] expected = "ByteBuffer".toCharArray();
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(sharedConverter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(byteBuffer, sharedConverter);
            assertArrayEquals(expected, result);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(sharedConverter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("directCharBufferSources")
    void testDirectCharBufferSources(Object from, Converter converter, Object expectedOrException, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            if (expectedOrException instanceof Class) {
                Class<?> excClass = (Class<?>) expectedOrException;
                Throwable excInstance;
                try {
                    excInstance = (Throwable) excClass.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
                mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenThrow(excInstance);
                assertThrows((Class<? extends Throwable>) expectedOrException, () -> ByteBufferConversions.toCharArray(from, converter), description);
            } else {
                char[] expected = (char[]) expectedOrException;
                mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenReturn(expected);
                char[] result = ByteBufferConversions.toCharArray(from, converter);
                assertArrayEquals(expected, result, description);
                mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
            }
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("charSequenceSources")
    void testCharSequenceSources(Object from, Converter converter, char[] expected, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(from, converter);
            assertArrayEquals(expected, result, description);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("stringSources")
    void testStringSources(Object from, Converter converter, char[] expected, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(from, converter);
            assertArrayEquals(expected, result, description);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("asciiByteArraySources")
    void testAsciiByteArraySources(Object from, Converter converter, char[] expected, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(from, converter);
            assertArrayEquals(expected, result, description);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("asciiByteBufferSources")
    void testAsciiByteBufferSources(Object from, Converter converter, char[] expected, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(from, converter);
            assertArrayEquals(expected, result, description);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("charArraySources")
    void testCharArraySources(Object from, Converter converter, char[] expected, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(from, converter);
            assertArrayEquals(expected, result, description);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullSource")
    void testNullSourceReturnsNull(Object from, Converter converter, char[] expected, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(isNull(), eq(converter))).thenReturn(null);
            char[] result = ByteBufferConversions.toCharArray(from, converter);
            assertNull(result, description);
            mocked.verify(() -> CharBufferConversions.toCharArray(isNull(), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullConverter")
    void testNullConverterThrowsNPE(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // No mocking required – the method itself should validate the converter argument.
        assertThrows(expectedException, () -> ByteBufferConversions.toCharArray(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("converterTransformsInput")
    void testConverterTransformsInput(Object from, Converter converter, char[] expected, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenReturn(expected);
            char[] result = ByteBufferConversions.toCharArray(from, converter);
            assertArrayEquals(expected, result, description);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
        }
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("unsupportedSource")
    void testUnsupportedSourceThrowsIllegalArgumentException(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        // The method is expected to validate the source type before delegating.
        assertThrows(expectedException, () -> ByteBufferConversions.toCharArray(from, converter), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("converterInducedException")
    void testConverterInducedExceptionPropagates(Object from, Converter converter, Class<? extends Throwable> expectedException, String description) {
        try (MockedStatic<CharBufferConversions> mocked = mockStatic(CharBufferConversions.class)) {
            Throwable excInstance;
            try {
                excInstance = expectedException.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
            mocked.when(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter))).thenThrow(excInstance);
            assertThrows(expectedException, () -> ByteBufferConversions.toCharArray(from, converter), description);
            mocked.verify(() -> CharBufferConversions.toCharArray(any(CharBuffer.class), eq(converter)), times(1));
        }
    }
}