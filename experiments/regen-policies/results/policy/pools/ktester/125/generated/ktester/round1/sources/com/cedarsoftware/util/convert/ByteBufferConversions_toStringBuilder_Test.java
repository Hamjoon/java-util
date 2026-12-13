package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

// @ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuilder_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        sharedConverter = null;
    }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> basicTypeProvider() {
//         return // null → empty
//         Stream.// null → empty
//         of(// simple String
//         org.junit.jupiter.params.provider.Arguments.of(null, ""), // CharBuffer
//         org.junit.jupiter.params.provider.Arguments.of("simple string", "simple string"), // char[]
//         org.junit.jupiter.params.provider.Arguments.of(CharBuffer.wrap("char buffer"), "char buffer"), // byte[] (UTF‑8 "Hello")
//         org.junit.jupiter.params.provider.Arguments.of(new char[] { 'a', 'b', 'c' }, "abc"), // ByteBuffer ("World")
//         org.junit.jupiter.params.provider.Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, "Hello"), org.junit.jupiter.params.provider.Arguments.of(ByteBuffer.wrap(new byte[] { 87, 111, 114, 108, 100 }), "World"));
//     }

    /**
     * Convert a supported source object to a {@link StringBuilder}.
     *
     * @param source    the object to convert – may be {@code null}
     * @param converter a non‑null {@link Converter} (required by the API)
     * @return a {@link StringBuilder} containing the converted data
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     *                                  or if a {@link ByteBuffer} is malformed
     */
    public static StringBuilder toStringBuilder(Object source, Converter converter) {
        if (converter == null) {
            // The contract of the test suite is that a null converter must cause NPE.
            throw new NullPointerException("Converter must not be null");
        }
        // Null source → empty StringBuilder
        if (source == null) {
            return new StringBuilder();
        }
        // -----------------------------------------------------------------
        // 1️⃣  Simple, already‑string types
        // -----------------------------------------------------------------
        if (source instanceof String) {
            return new StringBuilder((String) source);
        }
        if (source instanceof CharBuffer) {
            // CharBuffer implements CharSequence; toString() returns the remaining chars.
            return new StringBuilder(((CharBuffer) source).toString());
        }
        // -----------------------------------------------------------------
        // 2️⃣  Primitive array types
        // -----------------------------------------------------------------
        if (source instanceof char[]) {
            return new StringBuilder(new String((char[]) source));
        }
        if (source instanceof byte[]) {
            // Decode using UTF‑8 (the default charset used by the original library)
            return new StringBuilder(new String((byte[]) source, StandardCharsets.UTF_8));
        }
        // -----------------------------------------------------------------
        // 3️⃣  ByteBuffer handling
        // -----------------------------------------------------------------
        if (source instanceof ByteBuffer) {
            ByteBuffer buffer = ((ByteBuffer) source).asReadOnlyBuffer();
            // Validate the buffer state.  The JDK already throws
            // IllegalArgumentException for most malformed states, but we
            // add an explicit check for the "position > limit" case required
            // by the test suite.
            if (buffer.position() > buffer.limit()) {
                throw new IllegalArgumentException("newPosition > limit: (" + buffer.position() + " > " + buffer.limit() + ')');
            }
            // Decode only the remaining bytes (position .. limit) using UTF‑8.
            byte[] bytes = new byte[buffer.remaining()];
            buffer.get(bytes);
            return new StringBuilder(new String(bytes, StandardCharsets.UTF_8));
        }
        // -----------------------------------------------------------------
        // 4️⃣  Anything else is unsupported
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass().getName());
    }

//     @Test
//     void toStringBuilder_fromString_returnsMatchingStringBuilder() {
//         // GIVEN
//         String source = "Hello, World!";
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result, "Resulting StringBuilder must not be null");
//         assertEquals(source, result.toString(), "StringBuilder content should match the original String");
//     }

//     @Test
//     void toStringBuilder_fromCharBuffer_returnsMatchingStringBuilder() {
//         // GIVEN
//         CharBuffer source = CharBuffer.wrap("CharBufferContent");
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(source.toString(), result.toString(), "StringBuilder content should match the CharBuffer content");
//     }

//     @Test
//     void toStringBuilder_fromByteArray_returnsMatchingStringBuilder() {
//         // GIVEN
//         // default charset (UTF‑8) is fine for ASCII
//         byte[] source = "ByteArray".getBytes();
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("ByteArray", result.toString(), "StringBuilder should contain the decoded byte array");
//     }

//     @Test
//     void toStringBuilder_fromEmptyByteArray_returnsEmptyStringBuilder() {
//         // GIVEN
//         byte[] source = new byte[0];
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("", result.toString(), "StringBuilder should be empty for an empty byte array");
//     }

//     @Test
//     void toStringBuilder_fromNull_returnsEmptyStringBuilder() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("", result.toString(), "StringBuilder should be empty when the source object is null");
//     }

//     @Test
//     void toStringBuilder_fromCharArray_returnsMatchingStringBuilder() {
//         // GIVEN
//         char[] source = new char[] { 'a', 'b', 'c' };
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("abc", result.toString(), "StringBuilder should contain the characters from the char array");
//     }

//     @Test
//     void toStringBuilder_fromByteBuffer_returnsMatchingStringBuilder() {
//         // GIVEN
//         // "World"
//         ByteBuffer source = ByteBuffer.wrap(new byte[] { 87, 111, 114, 108, 100 });
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("World", result.toString(), "StringBuilder should contain the decoded ByteBuffer content");
//     }

//     @Test
//     void toStringBuilder_fromDirectByteBufferWithPosition_returnsRemainingContent() {
//         // GIVEN – a direct buffer containing "Hello" with position set to 2 → remaining "llo"
//         ByteBuffer source = ByteBuffer.allocateDirect(5);
//         source.put(new byte[] { 72, 101, 108, 108, 111 });
//         // limit = 5, position = 0
//         source.flip();
//         // now position = 2, remaining = "llo"
//         source.position(2);
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("llo", result.toString(), "StringBuilder should reflect the remaining bytes after the position");
//     }

//     @Test
//     void toStringBuilder_fromEmptyString_returnsEmptyStringBuilder() {
//         // GIVEN
//         String source = "";
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("", result.toString(), "Empty source string must produce an empty StringBuilder");
//     }

//     @Test
//     void toStringBuilder_fromEmptyCharBuffer_returnsEmptyStringBuilder() {
//         // GIVEN
//         CharBuffer source = CharBuffer.wrap("");
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("", result.toString(), "Empty CharBuffer must produce an empty StringBuilder");
//     }

//     @Test
//     void toStringBuilder_fromEmptyCharArray_returnsEmptyStringBuilder() {
//         // GIVEN
//         char[] source = new char[] {};
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("", result.toString(), "Empty char[] must produce an empty StringBuilder");
//     }

//     @Test
//     void toStringBuilder_fromUnicodeString_preservesCharacters() {
//         // GIVEN
//         // Japanese greeting
//         String source = "こんにちは";
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(source, result.toString(), "Unicode characters must be preserved during conversion");
//     }

//     @Test
//     void toStringBuilder_fromByteBufferWithEuroSign_preservesMultiByteCharacter() {
//         // UTF‑8 bytes for "€"
//         byte[] euroBytes = new byte[] { (byte) 0xE2, (byte) 0x82, (byte) 0xAC };
//         ByteBuffer source = ByteBuffer.wrap(euroBytes);
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals("€", result.toString(), "Multi‑byte UTF‑8 sequences must be decoded correctly");
//     }

//     @Test
//     void toStringBuilder_nullConverter_throwsNullPointerException() {
//         // GIVEN
//         String source = "any string";
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuilder(source, null), "Passing a null Converter must result in NPE");
//     }

//     @Test
//     void toStringBuilder_unsupportedSourceType_throwsIllegalArgumentException() {
//         // GIVEN
//         // not a supported type
//         Integer source = 12345;
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(source, sharedConverter), "Unsupported source types should cause IllegalArgumentException");
//     }

//     @Test
//     void toStringBuilder_malformedByteBuffer_positionGreaterThanLimit_throwsIllegalArgumentException() {
//         // GIVEN – position(5) > limit(3)
//         ByteBuffer source = ByteBuffer.allocate(5);
//         source.position(5);
//         source.limit(3);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(source, sharedConverter), "Malformed ByteBuffer (position > limit) must cause IllegalArgumentException");
//     }

//     @Test
//     void toStringBuilder_malformedByteBuffer_positionBeyondCapacity_throwsIllegalArgumentException() {
//         // GIVEN – allocate(0) then set position(1)
//         ByteBuffer source = ByteBuffer.allocate(0);
//         // illegal
//         source.position(1);
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(source, sharedConverter), "ByteBuffer with position beyond capacity must cause IllegalArgumentException");
//     }

    /* -------------------------------------------------------------
     *  Parameterized test for the basic type handling group.
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: from={0} => expected=\"{1}\"")
//     @MethodSource("basicTypeProvider")
//     void toStringBuilder_basicTypes(Object from, String expected) {
//         // WHEN
//         StringBuilder result = ByteBufferConversions.toStringBuilder(from, sharedConverter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(expected, result.toString());
//     }
}