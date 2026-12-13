package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toByteBuffer_Test {

    private Converter mockConverter;

    private ConverterOptions mockOptions;

    private MockedStatic<CharBufferConversions> mockedStatic;

    @BeforeEach
    void setupBeforeEach() {
        // Create mocks for Converter and its options
        mockConverter = mock(Converter.class);
        mockOptions = mock(ConverterOptions.class);
        // Lenient stubbing – some tests will replace these stubs, so they must not be
        // considered "unnecessary" by Mockito's strictness rules.
        lenient().when(mockConverter.getOptions()).thenReturn(mockOptions);
        lenient().when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
        // Mock static methods of CharBufferConversions.
        mockedStatic = Mockito.mockStatic(CharBufferConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock
        if (mockedStatic != null) {
            mockedStatic.close();
        }
    }

    /**
     * Helper that forces the static {@code toByteBuffer} call to execute the real method.
     */
    private void enableRealToByteBuffer() {
        mockedStatic.when(() -> CharBufferConversions.toByteBuffer(any(), any())).thenCallRealMethod();
    }

    /**
     * Converts a {@link ByteBuffer} to a byte array without altering its position.
     */
    private static byte[] toByteArray(ByteBuffer buffer) {
        ByteBuffer dup = buffer.duplicate();
        byte[] bytes = new byte[dup.remaining()];
        dup.get(bytes);
        return bytes;
    }

    private static Stream<Arguments> basicStringProvider() {
        return Stream.of(Arguments.of("abc", new byte[] { 97, 98, 99 }, "Converts a simple ASCII String to a ByteBuffer using UTF‑8 charset."), Arguments.of("", new byte[] {}, "Converts an empty String; result should be an empty ByteBuffer."));
    }

    @Test
    void testToByteBufferEncodesCorrectly() {
        // GIVEN
        String input = "hello world";
        CharBuffer expectedCharBuffer = CharBuffer.wrap(input);
        mockedStatic.when(() -> CharBufferConversions.toCharBuffer(eq(input), eq(mockConverter))).thenReturn(expectedCharBuffer);
        // Ensure we call the real implementation of toByteBuffer
        enableRealToByteBuffer();
        // WHEN
        ByteBuffer actual = CharBufferConversions.toByteBuffer(input, mockConverter);
        // THEN
        ByteBuffer expected = StandardCharsets.UTF_8.encode(expectedCharBuffer);
        assertEquals(expected, actual, "The ByteBuffer should contain the UTF-8 encoded bytes of the input string");
    }

    @Test
    void testToByteBufferWithEmptyString() {
        // GIVEN
        String input = "";
        CharBuffer emptyCharBuffer = CharBuffer.wrap(input);
        mockedStatic.when(() -> CharBufferConversions.toCharBuffer(eq(input), eq(mockConverter))).thenReturn(emptyCharBuffer);
        // Use the real method for toByteBuffer
        enableRealToByteBuffer();
        // WHEN
        ByteBuffer actual = CharBufferConversions.toByteBuffer(input, mockConverter);
        // THEN
        ByteBuffer expected = StandardCharsets.UTF_8.encode(emptyCharBuffer);
        assertEquals(expected, actual, "The ByteBuffer should be empty when the input string is empty");
    }

    @Test
    void testToByteBufferWithNullInput() {
        // GIVEN
        Object input = null;
        CharBuffer nullCharBuffer = CharBuffer.wrap("");
        mockedStatic.when(() -> CharBufferConversions.toCharBuffer(isNull(), eq(mockConverter))).thenReturn(nullCharBuffer);
        // Use the real method for toByteBuffer
        enableRealToByteBuffer();
        // WHEN
        ByteBuffer actual = CharBufferConversions.toByteBuffer(null, mockConverter);
        // THEN
        ByteBuffer expected = StandardCharsets.UTF_8.encode(nullCharBuffer);
        assertEquals(expected, actual, "The ByteBuffer should be empty when the input is null");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicStringProvider")
    void testToByteBuffer_BasicStringConversion(String input, byte[] expectedBytes, String description) {
        // GIVEN
        enableRealToByteBuffer();
        CharBuffer charBuf = CharBuffer.wrap(input);
        mockedStatic.when(() -> CharBufferConversions.toCharBuffer(eq(input), eq(mockConverter))).thenReturn(charBuf);
        // WHEN
        ByteBuffer actual = CharBufferConversions.toByteBuffer(input, mockConverter);
        // THEN
        assertNotNull(actual, "Resulting ByteBuffer must not be null");
        assertArrayEquals(expectedBytes, toByteArray(actual), "ByteBuffer content does not match expected UTF‑8 bytes");
    }

    @Test
    void testToByteBuffer_NullConverter_ThrowsNPE() {
        // GIVEN
        enableRealToByteBuffer();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", null), "Passing a null Converter should throw NullPointerException");
    }

    @Test
    void testToByteBuffer_ConverterWithNullOptions_ThrowsNPE() {
        // GIVEN
        enableRealToByteBuffer();
        // options are null for this test
        when(mockConverter.getOptions()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", mockConverter), "Null options should cause a NullPointerException when charset is accessed");
    }

    @Test
    void testToByteBuffer_ConverterWithNullCharset_ThrowsNPE() {
        // GIVEN
        enableRealToByteBuffer();
        // charset is null
        when(mockOptions.getCharset()).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", mockConverter), "Null charset should cause a NullPointerException during encoding");
    }

    @Test
    void testToByteBuffer_UnsupportedSourceType_ThrowsIllegalArgumentException() {
        // GIVEN
        enableRealToByteBuffer();
        Integer unsupported = 123;
        mockedStatic.when(() -> CharBufferConversions.toCharBuffer(eq(unsupported), eq(mockConverter))).thenThrow(new IllegalArgumentException("Unsupported source type"));
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteBuffer(unsupported, mockConverter), "Unsupported source type should result in IllegalArgumentException");
    }

    @Test
    void testToByteBuffer_NullSourceObject_ThrowsNPE() {
        // GIVEN
        enableRealToByteBuffer();
        mockedStatic.when(() -> CharBufferConversions.toCharBuffer(isNull(), eq(mockConverter))).thenThrow(new NullPointerException("Source object is null"));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer(null, mockConverter), "Null source object should cause NullPointerException");
    }
}
