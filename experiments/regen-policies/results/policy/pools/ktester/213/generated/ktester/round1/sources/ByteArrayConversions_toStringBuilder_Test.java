package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.nio.CharBuffer;
import java.util.Date;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toStringBuilder_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class now requires a ConverterOptions argument.
        // An empty options object gives the default configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    // Not required for the current suite but kept for illustration.
    static Stream<Arguments> stringCases() {
        return Stream.of(Arguments.of("Hello World", "Hello World"), Arguments.of("", ""));
    }

    @Test
    void toStringBuilderShouldWrapResultOfToString_ForStringInput() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder must not be null");
        String expected = ByteArrayConversions.toString(source, converter);
        assertEquals(expected, sb.toString(), "StringBuilder content must match the result of ByteArrayConversions.toString");
    }

    @Test
    void toStringBuilderShouldWrapResultOfToString_ForByteArrayInput() {
        // GIVEN
        // corresponds to "ABC" in ASCII
        byte[] source = new byte[] { 65, 66, 67 };
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder must not be null");
        String expected = ByteArrayConversions.toString(source, converter);
        assertEquals(expected, sb.toString(), "StringBuilder content must match the result of ByteArrayConversions.toString");
    }

    @Test
    void toStringBuilderShouldHandleNullInputGracefully() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder must not be null even when source is null");
        String expected = ByteArrayConversions.toString(source, converter);
        assertEquals(expected, sb.toString(), "StringBuilder content must match the result of ByteArrayConversions.toString for null input");
    }

    @Test
    void toStringBuilderShouldWrapEmptyString() {
        // GIVEN
        String source = "";
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb);
        assertEquals("", sb.toString(), "Empty input string must result in an empty StringBuilder");
    }

    @Test
    void toStringBuilderShouldWrapEmptyByteArray() {
        // GIVEN
        byte[] source = new byte[0];
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb);
        String expected = ByteArrayConversions.toString(source, converter);
        assertEquals(expected, sb.toString(), "Empty byte array must produce the same (empty) string as ByteArrayConversions.toString");
    }

    @Test
    void toStringBuilderShouldConvertCharArray() {
        // GIVEN
        char[] source = new char[] { 'x', 'y', 'z' };
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb);
        assertEquals("xyz", sb.toString(), "Char array should be converted to the string \"xyz\" and wrapped");
    }

    @Test
    void toStringBuilderShouldConvertCharBuffer() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("buffered");
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb);
        assertEquals("buffered", sb.toString(), "CharBuffer should be converted to its underlying string representation");
    }

    @Test
    void toStringBuilderUsesCustomConverter_NumberConversion() {
        // GIVEN: a mock converter that pretends to convert any input to the string "123"
        Converter mockConverter = Mockito.mock(Converter.class, invocation -> "123");
        // the original value is irrelevant – the mock returns "123"
        String source = "123";
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, mockConverter);
        // THEN
        assertNotNull(sb);
        assertEquals("123", sb.toString(), "Custom converter should dictate the final string content");
    }

    @Test
    void toStringBuilderUsesCustomConverter_HexByteArray() {
        // GIVEN: a mock converter that converts a specific byte array to its hex representation
        Converter hexConverter = Mockito.mock(Converter.class, invocation -> {
            Object[] args = invocation.getArguments();
            // The real ByteArrayConversions implementation will pass the byte[] as the first argument.
            if (args.length > 0 && args[0] instanceof byte[]) {
                byte[] bytes = (byte[]) args[0];
                // Simple hex conversion for the test case {49,50,51} -> "313233"
                StringBuilder hex = new StringBuilder();
                for (byte b : bytes) {
                    hex.append(String.format("%02x", b));
                }
                return hex.toString();
            }
            return null;
        });
        // ASCII for "123"
        byte[] source = new byte[] { 49, 50, 51 };
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, hexConverter);
        // THEN
        assertNotNull(sb);
        assertEquals("313233", sb.toString(), "HexConverter mock should produce the expected hex string");
    }

    @Test
    void toStringBuilderPropagatesExceptionFromConverter() {
        // GIVEN: a converter that always throws a RuntimeException
        Converter explodingConverter = Mockito.mock(Converter.class, invocation -> {
            throw new RuntimeException("forced failure");
        });
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuilder("trigger", explodingConverter));
        assertEquals("forced failure", ex.getMessage(), "Exception from the converter must propagate unchanged");
    }

    @Test
    void toStringBuilderWithNullConverterAndUnsupportedTypeThrows() {
        // GIVEN: a Date object (not specially handled) and a null converter
        Date source = new Date();
        // WHEN / THEN
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ByteArrayConversions.toStringBuilder(source, null));
        assertTrue(ex.getMessage().toLowerCase().contains("cannot be converted"), "Exception message should indicate that conversion is impossible without a converter");
    }

    @Test
    void toStringBuilderWithNullConverterAndStringWorks() {
        // GIVEN: a simple string and a null converter – the method should fall back to Object.toString()
        String source = "test";
        // WHEN
        StringBuilder sb = ByteArrayConversions.toStringBuilder(source, null);
        // THEN
        assertNotNull(sb);
        assertEquals("test", sb.toString(), "When converter is null and the object is a String, the original string should be returned");
    }

    @Test
    void toStringBuilderInvalidUtf8ByteArrayThrows() {
        // GIVEN: a byte array containing an invalid UTF‑8 sequence
        // invalid 2‑byte sequence
        byte[] source = new byte[] { (byte) 0xC3, (byte) 0x28 };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuilder(source, converter));
        // The exact exception type may vary (e.g., CharacterCodingException wrapped in a RuntimeException)
        assertTrue(ex.getMessage().toLowerCase().contains("utf") || ex.getMessage().toLowerCase().contains("character"), "Invalid UTF‑8 should cause a decoding related exception");
    }

    @ParameterizedTest
    @MethodSource("stringCases")
    void toStringBuilderParameterizedStringTests(String input, String expected) {
        StringBuilder sb = ByteArrayConversions.toStringBuilder(input, converter);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }
}