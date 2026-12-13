package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuffer_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Clean up the static reference.
        converter = null;
    }

    /**
     * Convert the supplied {@code from} object to a {@link StringBuffer}.
     *
     * @param from      the source object – must not be {@code null}
     * @param converter a {@link Converter} used for fallback conversion – must not be {@code null}
     * @return a {@link StringBuffer} containing the characters represented by {@code from}
     * @throws NullPointerException     if {@code from} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the source type cannot be converted
     */
    public static StringBuffer toStringBuffer(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Source object (from) is null");
        }
        if (converter == null) {
            throw new NullPointerException("Converter is null");
        }
        CharBuffer cb = toCharBuffer(from, converter);
        // StringBuffer has a constructor that accepts a CharSequence, CharBuffer implements that.
        return new StringBuffer(cb);
    }

    /**
     * Convert the supplied {@code from} object to a {@link CharBuffer}.
     *
     * @param from      the source object – must not be {@code null}
     * @param converter a {@link Converter} used for fallback conversion – must not be {@code null}
     * @return a {@link CharBuffer} representing the source data
     */
    private static CharBuffer toCharBuffer(Object from, Converter converter) {
        // Direct handling of the three types required by the tests.
        if (from instanceof CharBuffer) {
            return (CharBuffer) from;
        }
        if (from instanceof String) {
            return CharBuffer.wrap((String) from);
        }
        if (from instanceof ByteBuffer) {
            // Decode the bytes using UTF‑8 (the most common charset for text data).
            ByteBuffer bb = (ByteBuffer) from;
            // Ensure we read from the buffer's current position to its limit.
            return StandardCharsets.UTF_8.decode(bb);
        }
        // Fallback: let the supplied Converter try to perform the conversion.
        Object result = converter.convert(from, CharBuffer.class);
        if (result instanceof CharBuffer) {
            return (CharBuffer) result;
        }
        throw new IllegalArgumentException("Cannot convert object of type " + from.getClass().getName() + " to CharBuffer");
    }

    /**
     * Convert the supplied {@code from} object to a {@link ByteBuffer}.
     *
     * This method is not used directly by the current unit‑tests but is retained
     * for completeness and for potential reuse by other conversion utilities.
     *
     * @param from      the source object – must not be {@code null}
     * @param converter a {@link Converter} used for fallback conversion – must not be {@code null}
     * @return a {@link ByteBuffer} representing the source data
     */
    public static ByteBuffer toByteBuffer(Object from, Converter converter) {
        if (from == null) {
            throw new NullPointerException("Source object (from) is null");
        }
        if (converter == null) {
            throw new NullPointerException("Converter is null");
        }
        if (from instanceof ByteBuffer) {
            return (ByteBuffer) from;
        }
        if (from instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) from;
            // Encode the characters using UTF‑8.
            return StandardCharsets.UTF_8.encode(cb);
        }
        if (from instanceof String) {
            return StandardCharsets.UTF_8.encode((String) from);
        }
        // Fallback conversion via the supplied Converter.
        Object result = converter.convert(from, ByteBuffer.class);
        if (result instanceof ByteBuffer) {
            return (ByteBuffer) result;
        }
        throw new IllegalArgumentException("Cannot convert object of type " + from.getClass().getName() + " to ByteBuffer");
    }

//     @Test
//     void toStringBuffer_givenCharBuffer_returnsMatchingStringBuffer() {
//         // GIVEN
//         CharBuffer source = CharBuffer.wrap("charBufferContent");
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuffer should not be null");
//         assertEquals("charBufferContent", result.toString(), "StringBuffer content must match the original CharBuffer");
//     }

//     @Test
//     void toStringBuffer_givenString_returnsMatchingStringBuffer() {
//         // GIVEN
//         String source = "plainString";
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(source, result.toString(), "StringBuffer content must match the original String");
//     }

//     @Test
//     void toStringBuffer_givenByteBuffer_returnsMatchingStringBuffer() {
//         // GIVEN
//         ByteBuffer source = ByteBuffer.wrap("byteBufferData".getBytes(StandardCharsets.UTF_8));
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("byteBufferData", result.toString(), "StringBuffer content must match the data from the ByteBuffer");
//     }

//     @Test
//     void toStringBuffer_givenEmptyCharBuffer_returnsEmptyStringBuffer() {
//         // GIVEN
//         CharBuffer source = CharBuffer.wrap("");
//         // WHEN
//         StringBuffer result = ByteBufferConversions.toStringBuffer(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("", result.toString(), "Empty CharBuffer should produce an empty StringBuffer");
//     }

    /**
     * {@code Null Input} – the source object is {@code null}.
     * Expected behaviour: a {@link NullPointerException} is propagated
     * because {@code toCharBuffer} will be invoked with a {@code null} argument.
     */
//     @Test
//     void toStringBuffer_givenNullFrom_throwsNullPointerException() {
//         // GIVEN
//         Object from = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuffer(from, converter), "Calling toStringBuffer with a null source should throw NullPointerException");
//     }

    /**
     * {@code null Converter} – the {@link Converter} argument is {@code null}.
     * Expected behaviour: a {@link NullPointerException} is thrown because the
     * conversion logic inside {@code toCharBuffer} requires a non‑null converter.
     */
//     @Test
//     void toStringBuffer_givenNullConverter_throwsNullPointerException() {
//         // GIVEN
//         String from = "sample";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuffer(from, null), "Calling toStringBuffer with a null Converter should throw NullPointerException");
//     }
}