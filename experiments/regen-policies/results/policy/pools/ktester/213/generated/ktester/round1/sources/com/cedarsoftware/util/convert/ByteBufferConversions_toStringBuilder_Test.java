package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.LinkedHashMap;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuilder_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used by the majority of tests.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor that uses default options.
//         converter = new Converter();
        // reuse the same instance for convenience
        defaultConverter = converter;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – not strictly necessary but keeps the pattern tidy.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Supplies arguments for the simple value‑based tests.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> simpleValueProvider() {
        // Use a fresh Converter instance for each argument set to avoid reliance on @BeforeAll timing.
//         Converter fresh = new Converter();
        return Stream.of(// null input – should produce the literal "null"
        arguments(null, fresh, "null", "StringBuilder containing \"null\""), // empty string – length 0
        arguments("", fresh, "", "StringBuilder with length 0"), // regular string
        arguments("Hello, World!", fresh, "Hello, World!", "StringBuilder containing \"Hello, World!\""), // CharBuffer input
        arguments(CharBuffer.wrap("abcXYZ"), fresh, "abcXYZ", "StringBuilder containing \"abcXYZ\""), // UTF‑8 byte array for \"Hello\"
        arguments(new byte[] { 72, 101, 108, 108, 111 }, fresh, "Hello", "StringBuilder containing \"Hello\""), // empty byte array
        arguments(new byte[] {}, fresh, "", "StringBuilder with length 0"), // ByteBuffer containing \"ABC\"
        arguments(ByteBuffer.wrap(new byte[] { 65, 66, 67 }), fresh, "ABC", "StringBuilder containing \"ABC\""));
    }

    @Test
    void toStringBuilder_fromString_returnsMatchingBuilder() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuilder sb = ByteBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder must not be null");
        assertEquals(source, sb.toString(), "StringBuilder content should match the original String");
    }

    @Test
    void toStringBuilder_fromCharBuffer_returnsMatchingBuilder() {
        // GIVEN
        CharBuffer charBuffer = CharBuffer.wrap("CharBufferTest");
        // WHEN
        StringBuilder sb = ByteBufferConversions.toStringBuilder(charBuffer, converter);
        // THEN
        assertNotNull(sb);
        assertEquals(charBuffer.toString(), sb.toString(), "StringBuilder should contain the same characters as the CharBuffer");
    }

    @Test
    void toStringBuilder_fromByteBuffer_returnsMatchingBuilder() {
        // GIVEN
        String expected = "ByteBufferData";
        ByteBuffer byteBuffer = ByteBuffer.wrap(expected.getBytes());
        // WHEN
        StringBuilder sb = ByteBufferConversions.toStringBuilder(byteBuffer, converter);
        // THEN
        assertNotNull(sb);
        assertEquals(expected, sb.toString(), "StringBuilder should contain the decoded bytes from the ByteBuffer");
    }

    @Test
    void toStringBuilder_fromByteArray_returnsMatchingBuilder() {
        // GIVEN
        String expected = "ByteArray";
        byte[] bytes = expected.getBytes();
        // WHEN
        StringBuilder sb = ByteBufferConversions.toStringBuilder(bytes, converter);
        // THEN
        assertNotNull(sb);
        assertEquals(expected, sb.toString(), "StringBuilder should contain the decoded bytes from the byte array");
    }

    @Test
    void toStringBuilder_fromMapContainingValueKey_returnsMatchingBuilder() {
        // GIVEN
        // The Converter treats a Map with a "_v" (or "value") key as a scalar for many conversions.
        // ByteBufferConversions delegates to the generic conversion mechanism, so we can
        // verify that a map is handled correctly.
        String expected = "MapValue";
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        // MapConversions.VALUE == "_v"
        map.put(MapConversions.VALUE, expected);
        // WHEN
        StringBuilder sb = ByteBufferConversions.toStringBuilder(map, converter);
        // THEN
        assertNotNull(sb);
        assertEquals(expected, sb.toString(), "StringBuilder should contain the value extracted from the map");
    }

//     @ParameterizedTest(name = "{3}")
//     @MethodSource("simpleValueProvider")
//     void toStringBuilder_variousSimpleInputs(Object from, Converter converter, String expectedContent, String description) {
//         StringBuilder sb = ByteBufferConversions.toStringBuilder(from, conv);
//         assertNotNull(sb, "Resulting StringBuilder must not be null");
//         assertEquals(expectedContent, sb.toString(), "Unexpected StringBuilder content for case: " + description);
//     }

    /**
     * Large data (5 000 'x' characters) test.
     */
    @Test
    void toStringBuilder_largeDataInput() {
        // Build a string consisting of 5 000 'x' characters.
        StringBuilder large = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            large.append('x');
        }
        String source = large.toString();
        StringBuilder sb = ByteBufferConversions.toStringBuilder(source, defaultConverter);
        assertNotNull(sb);
        assertEquals(5000, sb.length(), "StringBuilder length should be 5000");
        assertTrue(sb.chars().allMatch(ch -> ch == 'x'), "All characters must be 'x'");
    }

    /**
     * Unsupported source type – expect IllegalArgumentException.
     */
    @Test
    void toStringBuilder_unsupportedType_throws() {
        Integer unsupported = 42;
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(unsupported, defaultConverter), "Conversion of an unsupported type should throw IllegalArgumentException");
    }

    /**
     * Converter that throws a RuntimeException during conversion.
     */
    @Test
    void toStringBuilder_converterThrowsException_propagates() {
        // Mock a Converter that throws RuntimeException for any method invocation.
        Converter throwingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("forced failure");
        });
        assertThrows(RuntimeException.class, () -> ByteBufferConversions.toStringBuilder("test", throwingConverter), "Exception from the supplied Converter must propagate");
    }

    /**
     * Null Converter argument – expect NullPointerException.
     */
    @Test
    void toStringBuilder_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuilder("sample text", null), "Passing a null Converter should result in NullPointerException");
    }

    /**
     * Converter that returns null CharBuffer – new StringBuilder(null) should NPE.
     */
    @Test
    void toStringBuilder_converterReturnsNullCharBuffer_throwsNPE() {
        // Mock a Converter that returns null for any method (including the CharBuffer conversion).
        Converter nullReturningConverter = Mockito.mock(Converter.class, invocation -> null);
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuilder("any", nullReturningConverter), "A null CharBuffer from the Converter must cause NullPointerException");
    }

    /**
     * Malformed UTF‑8 byte array – expect IllegalArgumentException (or similar).
     */
    @Test
    void toStringBuilder_malformedUtf8ByteArray_throws() {
        // invalid single‑byte start of a 2‑byte sequence
        byte[] malformed = new byte[] { (byte) 0xC0 };
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(malformed, defaultConverter), "Malformed UTF‑8 byte array should trigger IllegalArgumentException");
    }

    /**
     * Malformed UTF‑8 ByteBuffer – expect IllegalArgumentException (or similar).
     */
    @Test
    void toStringBuilder_malformedUtf8ByteBuffer_throws() {
        // incomplete 3‑byte sequence
        ByteBuffer malformed = ByteBuffer.wrap(new byte[] { (byte) 0xE0, (byte) 0x80 });
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(malformed, defaultConverter), "Malformed UTF‑8 ByteBuffer should trigger IllegalArgumentException");
    }
}