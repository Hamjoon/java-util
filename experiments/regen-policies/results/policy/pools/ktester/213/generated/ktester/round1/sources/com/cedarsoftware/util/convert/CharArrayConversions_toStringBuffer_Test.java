package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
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
class CharArrayConversions_toStringBuffer_Test {

    /**
     * Converter used for all tests – created once because it is thread‑safe and inexpensive.
     */
    private static Converter converter;

    /**
     * Shared default converter – used for the cases that do not need a custom mock.
     */
    private static Converter defaultConverter;

    /**
     * Simple {@link CharSequence} implementation used in the custom‑CharSequence test.
     */
    private static final class MyCharSequence implements CharSequence {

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

    private static final class EmptyInputCase {

        final Object source;

        final String description;

        EmptyInputCase(Object source, String description) {
            this.source = source;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use the default Converter constructor – it provides the built‑in conversions needed for the tests.
//         converter = new Converter();
//         defaultConverter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but null‑out the reference for completeness.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Supplies empty‑input test data for parameterized execution.
     */
    private static Stream<EmptyInputCase> emptyInputProvider() {
        return Stream.of(new EmptyInputCase("", "empty String"), new EmptyInputCase(new char[0], "empty char[]"), new EmptyInputCase(CharBuffer.allocate(0), "empty CharBuffer"));
    }

    @Test
    void toStringBuffer_givenString_returnsMatchingStringBuffer() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(source, result.toString(), "StringBuffer should contain the same characters as the source String");
    }

    @Test
    void toStringBuffer_givenCharArray_returnsMatchingStringBuffer() {
        // GIVEN
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(new String(source), result.toString(), "StringBuffer should contain the characters from the source char[]");
    }

    @Test
    void toStringBuffer_givenCharBuffer_returnsMatchingStringBuffer() {
        // GIVEN
        java.nio.CharBuffer source = java.nio.CharBuffer.wrap("CharBufferTest");
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result);
        assertEquals(source.toString(), result.toString(), "StringBuffer should contain the characters from the source CharBuffer");
    }

    @Test
    void toStringBuffer_givenNull_returnsEmptyStringBuffer() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(source, converter);
        // THEN
        assertNotNull(result, "Result should not be null even when source is null");
        assertEquals(0, result.length(), "Resulting StringBuffer should be empty when the source object is null");
    }

    /* -------------------------------------------------------------
     *  1. Null Input – both parameters null
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenNullFromAndNullConverter_returnsEmptyStringBuffer() {
        // WHEN
        StringBuffer result = CharArrayConversions.toStringBuffer(null, null);
        // THEN
        assertNotNull(result, "Result must never be null");
        assertEquals(0, result.length(), "Result should be empty when both arguments are null");
    }

    /* -------------------------------------------------------------
     *  2. CharBuffer input – converter null (already covered) and converter present (ignored)
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenCharBufferAndNonNullConverter_ignoresConverter() {
        CharBuffer source = CharBuffer.wrap("ignore");
        Converter mockConverter = mock(Converter.class);
        // Even if the mock would return something else, it must not be called.
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("should not be used"));
        StringBuffer result = CharArrayConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("ignore", result.toString(), "When source is a CharBuffer the converter must be ignored");
        // Verify that the mock was never invoked.
        verifyNoInteractions(mockConverter);
    }

    /* -------------------------------------------------------------
     *  3. String input – default converter (already covered) and overriding converter
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenStringAndOverridingConverter_usesConverterResult() {
        String source = "original";
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(source), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("converted"));
        StringBuffer result = CharArrayConversions.toStringBuffer(source, mockConverter);
        assertNotNull(result);
        assertEquals("converted", result.toString(), "Converter should take precedence over built‑in String handling");
    }

    /* -------------------------------------------------------------
     *  4. StringBuilder input – already covered, but also test isolation
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenMutableStringBuilder_isolatedFromLaterChanges() {
        StringBuilder mutable = new StringBuilder("mutable");
        StringBuffer result = CharArrayConversions.toStringBuffer(mutable, defaultConverter);
        // mutate after conversion
        mutable.append("X");
        assertEquals("mutable", result.toString(), "Resulting StringBuffer must be a snapshot, not affected by later mutations");
    }

    /* -------------------------------------------------------------
     *  5. Char array input – already covered, but include empty case via parameterized test
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{0}")
    @MethodSource("emptyInputProvider")
    void toStringBuffer_givenEmptyInputs_returnsEmptyStringBuffer(EmptyInputCase testCase) {
        StringBuffer result = CharArrayConversions.toStringBuffer(testCase.source, defaultConverter);
        assertNotNull(result);
        assertEquals(0, result.length(), "Empty input (" + testCase.description + ") must produce an empty StringBuffer");
    }

    /* -------------------------------------------------------------
     *  6. Byte array with a working mock converter
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenByteArrayAndConverter_convertsViaConverter() {
        // ASCII "ABC"
        byte[] source = new byte[] { 65, 66, 67 };
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(source), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("ABC"));
        StringBuffer result = CharArrayConversions.toStringBuffer(source, mockConverter);
        assertEquals("ABC", result.toString(), "Converter should translate byte[] -> CharBuffer -> StringBuffer");
    }

    /* -------------------------------------------------------------
     *  7. Byte array without a converter – expect IllegalArgumentException
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenByteArrayAndNullConverter_throwsIllegalArgumentException() {
        byte[] source = new byte[] { 65, 66, 67 };
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuffer(source, null), "Raw byte[] without a Converter must cause an IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  8. Unsupported type (e.g., Integer) without converter – expect IllegalArgumentException
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenUnsupportedTypeAndNullConverter_throwsIllegalArgumentException() {
        Integer source = 12345;
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuffer(source, null), "Unsupported source type must trigger IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  9. Converter that throws a RuntimeException – should propagate
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenConverterThatThrows_propagatesException() {
        byte[] source = new byte[] { 0, 1, 2 };
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(eq(source), eq(CharBuffer.class))).thenThrow(new RuntimeException("Conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharArrayConversions.toStringBuffer(source, mockConverter));
        assertEquals("Conversion failed", ex.getMessage(), "Exception from Converter must be propagated unchanged");
    }

    /* -------------------------------------------------------------
     * 10. Null source with a converter that returns a literal CharBuffer
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenNullSourceAndConverter_returnsConverterResult() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(isNull(), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("null"));
        StringBuffer result = CharArrayConversions.toStringBuffer(null, mockConverter);
        assertEquals("null", result.toString(), "Converter should be invoked for a null source when it is non‑null");
    }

    /* -------------------------------------------------------------
     * 11. Custom CharSequence implementation
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenCustomCharSequence_convertsCorrectly() {
        MyCharSequence source = new MyCharSequence("custom");
        StringBuffer result = CharArrayConversions.toStringBuffer(source, defaultConverter);
        assertEquals("custom", result.toString(), "A user‑defined CharSequence must be treated like any other CharSequence");
    }

    /* -------------------------------------------------------------
     * 12. Converter returns a sub‑buffer (position/limit set)
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenConverterReturnsSubBuffer_respectsRemainingCharacters() {
        Converter mockConverter = mock(Converter.class);
        CharBuffer full = CharBuffer.wrap("ABCDEFG");
        // points at 'C'
        full.position(2);
        // limit at 'F' (exclusive) -> remaining "CDE"
        full.limit(5);
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(full);
        StringBuffer result = CharArrayConversions.toStringBuffer("ignored", mockConverter);
        assertEquals("CDE", result.toString(), "StringBuffer constructor must use only the remaining characters of the CharBuffer");
    }

    /* -------------------------------------------------------------
     * 13. Converter returns null – expect NullPointerException from StringBuffer ctor
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenConverterReturnsNull_throwsNullPointerException() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer(new byte[] { 65, 66, 67 }, mockConverter), "Passing null CharBuffer to StringBuffer ctor should raise NPE");
    }

    /* -------------------------------------------------------------
     * 14. Byte array with a converter that interprets ISO‑8859‑1 (ASCII) – same as test 6
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenByteArrayAndIsoConverter_behavesAsExpected() {
        // 'A','B','C'
        byte[] source = new byte[] { 65, 66, 67 };
        Converter mockConverter = mock(Converter.class);
        // Simulate ISO‑8859‑1 conversion
        when(mockConverter.convert(eq(source), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap(new String(source, java.nio.charset.StandardCharsets.ISO_8859_1)));
        StringBuffer result = CharArrayConversions.toStringBuffer(source, mockConverter);
        assertEquals("ABC", result.toString(), "ISO‑8859‑1 conversion via mock should produce \"ABC\"");
    }

    /* -------------------------------------------------------------
     * 15. String input with null converter – already covered in the base class,
     *     but we repeat here for completeness.
     * ------------------------------------------------------------- */
    @Test
    void toStringBuffer_givenStringAndNullConverter_returnsMatchingStringBuffer() {
        String source = "world";
        StringBuffer result = CharArrayConversions.toStringBuffer(source, null);
        assertEquals("world", result.toString(), "Null converter should still allow conversion of a plain String");
    }
}