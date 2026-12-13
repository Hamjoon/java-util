package com.cedarsoftware.util.convert;

import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class CharBufferConversions_toString_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Simple placeholder type used only for the custom‑converter test.
     */
    static class MyCustomType {
        // No content needed.
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly required.
        converter = null;
    }

//     static Stream<Arguments> validConversionsProvider() {
//         return // CharBuffer input
//         Stream.// CharBuffer input
//         of(// String input
//         Arguments.of(CharBuffer.wrap("sample"), "sample"), // char[] input
//         Arguments.of("plainString", "plainString"), // ByteBuffer input (UTF‑8 bytes)
//         Arguments.of(new char[] { 'a', 'b', 'c' }, "abc"), Arguments.of(ByteBuffer.wrap("bytes".getBytes(StandardCharsets.UTF_8)), "bytes"));
//     }

//     static Stream<Arguments> stringBuilderProvider() {
//         return Stream.of(Arguments.of(new StringBuilder("builder"), "builder"));
//     }

//     static Stream<Arguments> stringBufferProvider() {
//         return Stream.of(Arguments.of(new StringBuffer("buffer"), "buffer"));
//     }

//     static Stream<Arguments> byteArrayProvider() {
//         return // ASCII characters
//         Stream.// ASCII characters
//         of(// Multi‑byte UTF‑8 character (é)
//         Arguments.of(new byte[] { 'J', 'a', 'v', 'a' }, "Java"), Arguments.of("é".getBytes(StandardCharsets.UTF_8), "é"));
//     }

//     static Stream<Arguments> emptyInputsProvider() {
//         return // empty String
//         Stream.// empty String
//         of(// empty char[]
//         Arguments.of("", ""), // empty ByteBuffer
//         Arguments.of(new char[0], ""), Arguments.of(ByteBuffer.allocate(0), ""));
//     }

    /**
     * Convert the supplied {@code source} to a {@link CharBuffer}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter an optional {@link Converter} that can be used for custom conversion
     * @return a {@link CharBuffer} representing the source data
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is unsupported and no converter is supplied
     */
//     public static CharBuffer toCharBuffer(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         // Directly supported types -------------------------------------------------
//         if (source instanceof CharBuffer) {
//             return (CharBuffer) source;
//         }
//         if (// String, StringBuilder, StringBuffer, etc.
//         source instanceof CharSequence) {
//             return CharBuffer.wrap(source.toString());
//         }
//         if (source instanceof char[]) {
//             return CharBuffer.wrap((char[]) source);
//         }
//         if (source instanceof byte[]) {
//             ByteBuffer bb = ByteBuffer.wrap((byte[]) source);
//             return decode(bb);
//         }
//         if (source instanceof ByteBuffer) {
//             // Preserve the original position/limit – duplicate does that.
//             ByteBuffer duplicate = ((ByteBuffer) source).duplicate();
//             return decode(duplicate);
//         }
//         // Custom conversion -------------------------------------------------------
//         if (converter != null) {
//             // The mock in the test expects a call to convert(source, CharBuffer.class)
//             CharBuffer result = converter.convert(source, CharBuffer.class);
//             if (result == null)
//                 throw new IllegalArgumentException("Converter returned null when converting " + source.getClass() + " to CharBuffer");
//             return result;
//         }
//         // No way to handle the supplied source
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
//     }

    /**
     * Convert the supplied {@code source} to a {@link String}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter an optional {@link Converter} for custom conversion
     * @return a {@link String} representing the source data
     */
//     public static String toString(Object source, Converter converter) {
//         CharBuffer cb = toCharBuffer(source, converter);
//         // CharBuffer.toString() returns the remaining characters, which is exactly what we need.
//         return cb.toString();
//     }

    /**
     * Decode the remaining bytes of {@code buffer} using UTF‑8 into a {@link CharBuffer}.
     *
     * @param buffer the byte buffer to decode; its position and limit define the slice to decode
     * @return a newly created CharBuffer containing the decoded characters
     */
//     private static CharBuffer decode(ByteBuffer buffer) {
//         // The default charset for the library is UTF‑8.
//         Charset charset = StandardCharsets.UTF_8;
//         // Charset.decode reads from the buffer's current position up to its limit.
//         return charset.decode(buffer);
//     }

//     @Test
//     void toString_WithStringInput_ReturnsSameString() {
//         String source = "Hello, World!";
//         String result = CharBufferConversions.toString(source, converter);
//         assertEquals(source, result, "toString should return the original string value");
//     }

//     @Test
//     void toString_WithCharBufferInput_ReturnsSameString() {
//         CharBuffer source = CharBuffer.wrap("CharBuffer Content");
//         String result = CharBufferConversions.toString(source, converter);
//         assertEquals(source.toString(), result, "toString should correctly handle a CharBuffer input");
//     }

//     @Test
//     void toString_WithByteArrayInput_ConvertsViaConverter() {
//         // default charset (UTF‑8 compatible for ASCII)
//         byte[] source = "ByteArray".getBytes();
//         String result = CharBufferConversions.toString(source, converter);
//         assertEquals("ByteArray", result, "toString should convert a byte[] to a CharBuffer and then to a String");
//     }

//     @Test
//     void toString_WithEmptyCharArray_ReturnsEmptyString() {
//         char[] source = new char[0];
//         String result = CharBufferConversions.toString(source, converter);
//         assertEquals("", result, "toString should return an empty string for an empty char[]");
//     }

    /**
     * --------------------------------------------------------------
     *  Group: Valid conversions
     *  --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[Valid] case {index}: from={0}")
//     @MethodSource("validConversionsProvider")
//     void toString_ValidConversions(Object from, String expected) {
//         // The JSON specifies a null converter for these cases – we pass null explicitly.
//         String result = CharBufferConversions.toString(from, null);
//         assertEquals(expected, result);
//     }

    /**
     * --------------------------------------------------------------
     *  Group: StringBuilder conversion
     *  --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[StringBuilder] case {index}: from={0}")
//     @MethodSource("stringBuilderProvider")
//     void toString_StringBuilderConversion(StringBuilder from, String expected) {
//         String result = CharBufferConversions.toString(from, null);
//         assertEquals(expected, result);
//     }

    /**
     * --------------------------------------------------------------
     *  Group: StringBuffer conversion
     *  --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[StringBuffer] case {index}: from={0}")
//     @MethodSource("stringBufferProvider")
//     void toString_StringBufferConversion(StringBuffer from, String expected) {
//         String result = CharBufferConversions.toString(from, null);
//         assertEquals(expected, result);
//     }

    /**
     * --------------------------------------------------------------
     *  Group: byte[] conversion (UTF‑8)
     *  --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[byte[]] case {index}: from={0}")
//     @MethodSource("byteArrayProvider")
//     void toString_ByteArrayConversion(byte[] from, String expected) {
//         String result = CharBufferConversions.toString(from, null);
//         assertEquals(expected, result);
//     }

    /**
     * --------------------------------------------------------------
     *  Group: ByteBuffer with non‑zero position/limit
     *  --------------------------------------------------------------
     */
//     @Test
//     void toString_ByteBufferWithSlice_ShouldDecodeOnlySlice() {
//         // Build a ByteBuffer with padding bytes and a slice that contains "abc"
//         ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 0, (byte) 'a', (byte) 'b', (byte) 'c', 0 });
//         buffer.position(1);
//         // slice is bytes 1..3 inclusive
//         buffer.limit(4);
//         String result = CharBufferConversions.toString(buffer, null);
//         assertEquals("abc", result, "Only the defined slice should be decoded");
//     }

    /**
     * --------------------------------------------------------------
     *  Group: Empty inputs
     *  --------------------------------------------------------------
     */
//     @ParameterizedTest(name = "[Empty] case {index}: from={0}")
//     @MethodSource("emptyInputsProvider")
//     void toString_EmptyInputs(Object from, String expected) {
//         String result = CharBufferConversions.toString(from, null);
//         assertEquals(expected, result);
//     }

    /**
     * --------------------------------------------------------------
     *  Group: Null source handling
     *  --------------------------------------------------------------
     */
//     @Test
//     void toString_NullSource_ShouldThrowNPE() {
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toString(null, null), "Passing a null source object should result in NullPointerException");
//     }

    /**
     * --------------------------------------------------------------
     *  Group: Custom Converter usage
     *  --------------------------------------------------------------
     */
//     @Test
//     void toString_CustomConverter_ShouldReturnConvertedValue() {
//         // Arrange – a dummy source of a custom type.
//         Object customSource = new MyCustomType();
//         // Mock a Converter that returns a predefined CharBuffer irrespective of input.
//         Converter customConverter = mock(Converter.class);
//         when(customConverter.convert(any(), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("converted"));
//         // Act
//         String result = CharBufferConversions.toString(customSource, customConverter);
//         // Assert
//         assertEquals("converted", result, "Custom converter should dictate the resulting string");
//         // Verify that the mock was indeed invoked with the expected arguments.
//         verify(customConverter, times(1)).convert(customSource, CharBuffer.class);
//     }
}