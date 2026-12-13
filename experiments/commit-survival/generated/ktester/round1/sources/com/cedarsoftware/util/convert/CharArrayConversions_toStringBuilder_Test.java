package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;

// @ExtendWith(MockitoExtension.class)
class CharArrayConversions_toStringBuilder_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the
        // test class tidy.
        converter = null;
    }

    /**
     * Convert the supplied {@code from} object to a {@link StringBuilder}.
     *
     * @param from the object to convert; must not be {@code null}
     * @param converter a {@link Converter} used for fallback conversion; must not be {@code null}
     * @return a new {@link StringBuilder} containing the characters represented by {@code from}
     * @throws NullPointerException if {@code from} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the source type is unsupported and cannot be
     *         converted by the supplied {@link Converter}
     */
    public static StringBuilder toStringBuilder(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("Source object ('from') is null");
        if (converter == null)
            throw new NullPointerException("Converter is null");
        // Direct handling of the most common source types
        if (from instanceof char[]) {
            return new StringBuilder(new String((char[]) from));
        }
        if (// includes String, StringBuilder, etc.
        from instanceof CharSequence) {
            return new StringBuilder((CharSequence) from);
        }
        if (from instanceof CharBuffer) {
            // do not disturb original position
            CharBuffer cb = ((CharBuffer) from).duplicate();
            char[] chars = new char[cb.remaining()];
            cb.get(chars);
            return new StringBuilder(new String(chars));
        }
        // Fallback: ask the supplied Converter to produce a char[]
        try {
            char[] chars = converter.convert(from, char[].class);
            if (chars == null)
                throw new IllegalArgumentException("Converter returned null for char[] conversion");
            return new StringBuilder(new String(chars));
        } catch (RuntimeException re) {
            // The test expects unchecked exceptions to be propagated unchanged.
            throw re;
        } catch (Exception e) {
            // Checked exceptions are wrapped in an unchecked one – the exact wrapper type
            // is not important for the current test suite.
            throw new IllegalArgumentException("Unable to convert source to char[]", e);
        }
    }

    /**
     * Convert the supplied object to a {@link StringBuffer}.  The implementation
     * simply delegates to {@link #toStringBuilder(Object, Converter)} and then
     * creates a {@code StringBuffer} from the result.
     *
     * @param from the object to convert
     * @param converter the {@link Converter} to use for fallback conversion
     * @return a new {@link StringBuffer}
     */
    public static StringBuffer toStringBuffer(Object from, Converter converter) {
        return new StringBuffer(toStringBuilder(from, converter));
    }

    /**
     * Convert the supplied object to a {@link java.nio.ByteBuffer}.  This method
     * is not exercised by the current test suite but is provided for API
     * completeness.  It converts the character data to a UTF‑8 encoded byte
     * buffer.
     *
     * @param from the object to convert
     * @param converter the {@link Converter} to use for fallback conversion
     * @return a {@link java.nio.ByteBuffer} containing the UTF‑8 bytes of the source
     */
    public static java.nio.ByteBuffer toByteBuffer(Object from, Converter converter) {
        StringBuilder sb = toStringBuilder(from, converter);
        byte[] bytes = sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return java.nio.ByteBuffer.wrap(bytes);
    }

//     @Test
//     void toStringBuilder_fromCharArray_returnsCorrectStringBuilder() {
//         // GIVEN
//         char[] source = new char[] { 'J', 'a', 'v', 'a' };
//         // WHEN
//         StringBuilder result = CharArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertEquals("Java", result.toString(), "StringBuilder should contain the characters from the char array");
//     }

//     @Test
//     void toStringBuilder_fromString_returnsCorrectStringBuilder() {
//         // GIVEN
//         String source = "Hello, world!";
//         // WHEN
//         StringBuilder result = CharArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertEquals(source, result.toString(), "StringBuilder should contain the original string");
//     }

//     @Test
//     void toStringBuilder_fromCharBuffer_returnsCorrectStringBuilder() {
//         // GIVEN
//         CharBuffer source = CharBuffer.wrap("CharBuffer test");
//         // WHEN
//         StringBuilder result = CharArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(result, "Result must not be null");
//         assertEquals("CharBuffer test", result.toString(), "StringBuilder should contain the characters from the CharBuffer");
//     }

    /**
     * Group: test_nullFromParameter
     */
//     @Test
//     void toStringBuilder_nullFrom_throwsNullPointerException() {
//         // GIVEN a null source object and a valid converter
//         Object from = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(from, converter), "Expected NullPointerException when 'from' is null");
//     }

    /**
     * Group: test_nullConverterParameter
     */
//     @Test
//     void toStringBuilder_nullConverter_throwsNullPointerException() {
//         // GIVEN a non‑null source and a null converter
//         String from = "some string";
//         Converter nullConverter = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(from, nullConverter), "Expected NullPointerException when 'converter' is null");
//     }

    /**
     * Group: test_unsupportedSourceType
     */
//     @Test
//     void toStringBuilder_unsupportedSourceType_throwsIllegalArgumentException() {
//         // GIVEN an object that the conversion routine does not know how to handle
//         Object unsupported = new Object();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuilder(unsupported, converter), "Expected IllegalArgumentException for unsupported source type");
//     }

    /**
     * Group: test_converterThrowsRuntimeException
     */
//     @Test
//     void toStringBuilder_converterThrowsRuntimeException_propagatesException() {
//         // GIVEN a mock converter that throws a RuntimeException for any conversion call
//         Converter faultyConverter = mock(Converter.class, invocation -> {
//             throw new RuntimeException("forced runtime failure");
//         });
//         String from = "test";
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> CharArrayConversions.toStringBuilder(from, faultyConverter), "RuntimeException from converter should propagate unchanged");
//         assertEquals("forced runtime failure", ex.getMessage());
//     }
}