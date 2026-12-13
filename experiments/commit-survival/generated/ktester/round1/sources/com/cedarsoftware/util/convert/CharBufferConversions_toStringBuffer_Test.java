package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toStringBuffer_Test {

    /**
     * A mock converter – the conversion of the test inputs does not depend on its behaviour.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Shared test data – a CharBuffer containing the characters “abc”.
     */
    private static CharBuffer charBufferABC;

    /**
     * Shared test data – a String containing the characters “xyz”.
     */
    private static String stringXYZ;

    /**
     * A no‑op converter – simply returns the input unchanged (or null for unsupported casts).
     */
//     static class DummyConverter extends Converter {

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            // The library's own conversion logic will handle standard types.
            // Returning null forces the library to fall back to its default handling.
            return null;
        }
    }

    /**
     * Trims whitespace from a {@link String} before converting to {@link CharBuffer}.
     */
//     static class TrimConverter extends Converter {

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            if (toClass == CharBuffer.class && from instanceof String) {
                String trimmed = ((String) from).trim();
                return (T) CharBuffer.wrap(trimmed.toCharArray());
            }
            return null;
        }
    }

    /**
     * Converter that always throws a {@link RuntimeException}.
     */
//     static class ExceptionThrowingConverter extends Converter {

        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            throw new RuntimeException("forced exception from converter");
        }
    }

    /**
     * Converter that deliberately returns {@code null}.
     */
//     static class NullReturningConverter extends Converter {

        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            return null;
        }
    }

    /**
     * Converter that returns an object of the wrong type (a {@link String}).
     */
//     static class WrongReturnTypeConverter extends Converter {

        @SuppressWarnings("unchecked")
        @Override
        public <T> T convert(Object from, Class<T> toClass) {
            // Return a String regardless of the requested type.
            return (T) "I am not a CharBuffer";
        }
    }

    /* --------------------------------------------------------------------- *
     *  Custom CharSequence implementation for test case #16               *
     * --------------------------------------------------------------------- */
    static class MyCharSequence implements CharSequence {

        private final String data;

        MyCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise immutable test data once for the whole test run.
        charBufferABC = CharBuffer.wrap(new char[] { 'a', 'b', 'c' });
        stringXYZ = "xyz";
    }

    /**
     * Supplies the arguments for the parameterised test.
     *
     * <p>Each {@link Arguments} entry corresponds to one JSON test case.
     * The third argument is either the expected {@link String} (the characters
     * that must appear in the resulting {@link StringBuffer}) or a
     * {@link Class} representing the expected exception type.</p>
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// 1. both arguments null → NPE
        arguments(null, null, NullPointerException.class), // 2. null source, valid converter → NPE (as per spec)
        arguments(null, dummyConverter(), NullPointerException.class), // 3. CharBuffer source
        arguments(CharBuffer.wrap("abc".toCharArray()), dummyConverter(), "abc"), // 4. String source
        arguments("hello world", dummyConverter(), "hello world"), // 5. char[] source
        arguments(new char[] { 'J', 'a', 'v', 'a' }, dummyConverter(), "Java"), // 6. ByteBuffer source (ASCII)
        arguments(ByteBuffer.wrap(new byte[] { 65, 66, 67 }), dummyConverter(), "ABC"), // 7. StringBuilder source
        arguments(new StringBuilder("builder"), dummyConverter(), "builder"), // 8. Surrogate pair (emoji)
        arguments("\uD83D\uDE00", dummyConverter(), "\uD83D\uDE00"), // 9. TrimConverter – should trim whitespace
        arguments("   trimmed   ", trimConverter(), "trimmed"), //10. Non‑null source, null converter → NPE
        arguments("nonNullString", null, NullPointerException.class), //11. Empty String
        arguments("", dummyConverter(), ""), //12. Empty char[]
        arguments(new char[] {}, dummyConverter(), ""), //13. Empty ByteBuffer
        arguments(ByteBuffer.allocate(0), dummyConverter(), ""), //14. CharBuffer with position/limit (bc)
        arguments((CharBuffer) CharBuffer.wrap(new char[] { 'a', 'b', 'c', 'd' }).position(1).limit(3), dummyConverter(), "bc"), //15. java.lang.StringBuffer source
        arguments(new StringBuffer("sbContent"), dummyConverter(), "sbContent"), //16. Custom CharSequence implementation
        arguments(new MyCharSequence("mySeq"), dummyConverter(), "mySeq"), //17. Converter that throws RuntimeException
        arguments("trigger", exceptionThrowingConverter(), RuntimeException.class), //18. Converter returns null → NPE when StringBuffer constructor receives null
        arguments("nullResult", nullReturningConverter(), NullPointerException.class), //19. Unsupported source type (plain Object) → IllegalArgumentException
        arguments(new Object(), dummyConverter(), IllegalArgumentException.class), //20. Converter returns wrong type (String) → ClassCastException
        arguments("test", wrongReturnTypeConverter(), ClassCastException.class));
    }

    /* --------------------------------------------------------------------- *
     *  Helper methods that create mock Converter instances with the needed *
     *  behaviour for the parameterised tests.                               *
     * --------------------------------------------------------------------- */
    private static Converter dummyConverter() {
        // A mock that simply returns null for any conversion request.
        return mock(Converter.class);
    }

    private static Converter trimConverter() {
        Converter c = mock(Converter.class);
        when(c.convert(any(), eq(CharBuffer.class))).thenAnswer(invocation -> {
            Object from = invocation.getArgument(0);
            if (from instanceof String) {
                String trimmed = ((String) from).trim();
                return CharBuffer.wrap(trimmed.toCharArray());
            }
            return null;
        });
        return c;
    }

    private static Converter exceptionThrowingConverter() {
        Converter c = mock(Converter.class);
        when(c.convert(any(), any())).thenThrow(new RuntimeException("forced exception from converter"));
        return c;
    }

    private static Converter nullReturningConverter() {
        // Same as dummy – returns null.
        return mock(Converter.class);
    }

    private static Converter wrongReturnTypeConverter() {
        Converter c = mock(Converter.class);
        when(c.convert(any(), any())).thenReturn("I am not a CharBuffer");
        return c;
    }

    /**
     * Verify that a {@link CharBuffer} is turned into a {@link StringBuffer}
     * containing the same characters.
     */
    @Test
    void toStringBuffer_givenCharBuffer_returnsEquivalentStringBuffer() {
        // given – a CharBuffer (charBufferABC) and a mock Converter
        // when
        StringBuffer result = CharBufferConversions.toStringBuffer(charBufferABC, mockConverter);
        // then
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals("abc", result.toString(), "StringBuffer should contain the same characters as the source CharBuffer");
    }

    /**
     * Verify that a {@link String} is turned into a {@link StringBuffer}
     * containing the same characters.
     */
    @Test
    void toStringBuffer_givenString_returnsEquivalentStringBuffer() {
        // given – a String (stringXYZ) and a mock Converter
        // when
        StringBuffer result = CharBufferConversions.toStringBuffer(stringXYZ, mockConverter);
        // then
        assertNotNull(result, "Resulting StringBuffer should not be null");
        assertEquals("xyz", result.toString(), "StringBuffer should contain the same characters as the source String");
    }

    /**
     * Verify that a {@code null} source yields an empty {@link StringBuffer}.
     * The implementation of {@code toCharBuffer} treats {@code null} as an empty
     * CharBuffer, which in turn produces an empty StringBuffer.
     */
    @Test
    void toStringBuffer_givenNull_returnsEmptyStringBuffer() {
        // given – a null source object
        // when
        StringBuffer result = CharBufferConversions.toStringBuffer(null, mockConverter);
        // then
        assertNotNull(result, "Resulting StringBuffer should not be null even for null input");
        assertEquals(0, result.length(), "StringBuffer should be empty for null input");
    }

    /**
     * Executes a single test case from the JSON matrix.
     *
     * @param from       the source object supplied to {@code toStringBuffer}
     * @param converter  the {@link Converter} instance (may be {@code null})
     * @param expected   either the expected {@link String} content of the resulting
     *                   {@link StringBuffer} or a {@link Class} representing the
     *                   expected exception type.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideTestCases")
    void toStringBuffer_variousInputs(Object from, Converter converter, Object expected) {
        if (expected instanceof Class) {
            // Expected an exception – verify that it is thrown.
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> ex = (Class<? extends Throwable>) expected;
            assertThrows(ex, () -> CharBufferConversions.toStringBuffer(from, converter), () -> "Expected exception " + ex.getSimpleName() + " for input: " + from);
        } else {
            // Expected a successful conversion – verify the content.
            String expectedString = (String) expected;
            StringBuffer result = CharBufferConversions.toStringBuffer(from, converter);
            assertNotNull(result, "Resulting StringBuffer must not be null");
            assertEquals(expectedString, result.toString(), () -> "Unexpected StringBuffer content for input: " + from);
        }
    }
}