package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.nio.CharBuffer;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteArray_Test extends RuntimeException {

    private static MockedStatic<CharArrayConversions> mockedStatic;

    private Converter converter;

//     private static final ConverterOptions DEFAULT_OPTIONS = new ConverterOptions();

    /**
     * Minimal stub for the library's {@code ConversionException}.
     * In the real project this class exists; the stub allows the test code to compile
     * when the actual class is not on the class‑path of the kata environment.
     */
    class ConversionException extends RuntimeException {

        public ConversionException(String message) {
            super(message);
        }
    }

    /**
     * Minimal stub for {@code ConverterOptions} used to construct a {@code Converter}.
     * The real library provides richer functionality; only a placeholder is needed here.
     */
    class ConverterOptions {
    }

    /**
     * Minimal stub for the library's {@code Converter}.
     * The real implementation is far more complex; for these tests we only need a
     * concrete, non‑null instance to satisfy the method signature.
     */
    class Converter {

        public Converter(ConverterOptions options) {
            // No‑op constructor for testing purposes.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter – it is not used directly because we mock the static call,
        // but the method signature requires a non‑null instance.
        converter = new Converter(new ConverterOptions());
        // Open a mock for the static methods of CharArrayConversions.
        mockedStatic = mockStatic(CharArrayConversions.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid interference with other tests.
        mockedStatic.close();
    }

    /**
     * Provides a stream of arguments for successful conversion scenarios.
     * Each argument consists of:
     *   - a descriptive name (used only for readability)
     *   - the source object passed to {@code toByteArray}
     *   - the expected byte array result
     *
     * The static {@code toByteBuffer} call is mocked to return a buffer that
     * wraps the expected bytes, regardless of the input parameters.
     */
    private static Stream<Arguments> provideSuccessfulCases() {
        return // Byte Array Input
        Stream.// Byte Array Input
        of(// String Input (UTF‑8)
        Arguments.of("ByteArrayNonEmpty", new byte[] { 0x01, 0x02, 0x03 }, new byte[] { 0x01, 0x02, 0x03 }), // String Input (UTF‑8)
        Arguments.of("ByteArrayEmpty", new byte[] {}, new byte[] {}), // Char Array Input
        Arguments.of("StringHello", "Hello", new byte[] { 72, 101, 108, 108, 111 }), // Char Array Input
        Arguments.of("StringEmpty", "", new byte[] {}), // ByteBuffer Input
        Arguments.of("CharArrayABC", new char[] { 'A', 'B', 'C' }, new byte[] { 65, 66, 67 }), // CharBuffer Input
        Arguments.of("ByteBufferThreeBytes", ByteBuffer.wrap(new byte[] { 0x0A, 0x0B, 0x0C }), new byte[] { 0x0A, 0x0B, 0x0C }), // CharBuffer Input
        Arguments.of("ByteBufferEmpty", ByteBuffer.allocate(0), new byte[] {}), // StringBuilder Input
        Arguments.of("CharBufferXYZ", CharBuffer.wrap(new char[] { 'x', 'y', 'z' }), new byte[] { 120, 121, 122 }), // StringBuilder Input
        Arguments.of("CharBufferEmpty", CharBuffer.allocate(0), new byte[] {}), // StringBuffer Input
        Arguments.of("StringBuilderTest", new StringBuilder("Test"), new byte[] { 84, 101, 115, 116 }), // Unicode String Input (Euro sign)
        Arguments.of("StringBufferBuffer", new StringBuffer("Buffer"), new byte[] { 66, 117, 102, 102, 101, 114 }), // Large Byte Array Input (1024 bytes, all zero)
        Arguments.of("UnicodeEuro", "€", new byte[] { (byte) 0xE2, (byte) 0x82, (byte) 0xAC }), // Primitive Wrapper Input – Integer
        Arguments.of("LargeByteArray", new byte[1024], new byte[1024]), // Primitive Wrapper Input – Boolean
        Arguments.of("Integer12345", Integer.valueOf(12345), new byte[] { 49, 50, 51, 52, 53 }), // Custom Charset Converter – UTF‑16LE (simulated via expected bytes)
        Arguments.of("BooleanTrue", Boolean.TRUE, new byte[] { 116, 114, 117, 101 }), Arguments.of("CustomUtf16Le", "AB", new byte[] { 65, 0, 66, 0 }));
    }

//     @Test
//     void toByteArray_returnsExactBytesFromByteBuffer() {
//         // GIVEN
//         byte[] expected = new byte[] { 10, 20, 30, 40, 50 };
//         ByteBuffer buffer = ByteBuffer.wrap(expected);
//         // Mock the static call to toByteBuffer to return our prepared buffer.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(buffer);
//         // WHEN
//         byte[] actual = CharArrayConversions.toByteArray("any source", converter);
//         // THEN
//         assertArrayEquals(expected, actual, "The byte array returned should match the buffer contents");
//     }

//     @Test
//     void toByteArray_handlesEmptyByteBuffer() {
//         // GIVEN
//         byte[] expected = new byte[0];
//         ByteBuffer emptyBuffer = ByteBuffer.wrap(expected);
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(emptyBuffer);
//         // WHEN
//         byte[] actual = CharArrayConversions.toByteArray(null, converter);
//         // THEN
//         assertArrayEquals(expected, actual, "An empty ByteBuffer should result in an empty byte array");
//     }

//     @Test
//     void toByteArray_usesRemainingPortionOnly() {
//         // GIVEN
//         // Create a buffer with capacity larger than the remaining bytes.
//         byte[] full = new byte[] { 1, 2, 3, 4, 5, 6, 7, 8 };
//         ByteBuffer buffer = ByteBuffer.wrap(full);
//         // Move position to skip the first three bytes; remaining should be {4,5,6,7,8}
//         buffer.position(3);
//         byte[] expected = new byte[] { 4, 5, 6, 7, 8 };
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(buffer);
//         // WHEN
//         byte[] actual = CharArrayConversions.toByteArray(new Object(), converter);
//         // THEN
//         assertArrayEquals(expected, actual, "Only the remaining bytes of the buffer should be returned");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("provideSuccessfulCases")
//     void toByteArray_successfulScenarios(String caseName, Object from, byte[] expected) {
//         // Mock the static call to return a ByteBuffer that wraps the expected bytes.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(ByteBuffer.wrap(expected));
//         // WHEN
//         byte[] actual = CharArrayConversions.toByteArray(from, converter);
//         // THEN
//         assertArrayEquals(expected, actual, () -> "Case '" + caseName + "' should produce the expected byte array");
//     }

//     @Test
//     void toByteArray_nullSource_throwsNullPointerException() {
//         // Simulate the real implementation throwing NPE when source is null.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(isNull(), any())).thenThrow(NullPointerException.class);
//         assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteArray(null, converter), "A null source object should cause NullPointerException");
//     }

    @Test
    void toByteArray_nullConverter_throwsNullPointerException() {
        // The converter argument itself is null.
        mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), isNull())).thenThrow(NullPointerException.class);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteArray("Hello", null), "A null Converter should cause NullPointerException");
    }

//     @Test
//     void toByteArray_converterThrowsConversionException_propagates() {
//         // Simulate a custom converter that throws ConversionException.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenThrow(new ConversionException("Conversion failed"));
//         assertThrows(ConversionException.class, () -> CharArrayConversions.toByteArray("test", converter), "ConversionException from the converter should propagate");
//     }

//     @Test
//     void toByteArray_converterReturnsNullByteBuffer_throwsNullPointerException() {
//         // The converter returns null instead of a ByteBuffer.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteArray("any", converter), "A null ByteBuffer from the converter should cause NullPointerException");
//     }

//     @Test
//     void toByteArray_malformedByteBuffer_throwsIllegalArgumentException() {
//         // Simulate a malformed buffer where remaining() would be negative.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenThrow(new IllegalArgumentException("Malformed buffer"));
//         assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toByteArray("ignored", converter), "A malformed ByteBuffer should cause IllegalArgumentException");
//     }

//     @Test
//     void toByteArray_unsupportedType_throwsConversionException() {
//         // Simulate an unsupported source type (e.g., java.util.Date).
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenThrow(new ConversionException("Unsupported type"));
//         assertThrows(ConversionException.class, () -> CharArrayConversions.toByteArray(new java.util.Date(), converter), "Unsupported source types should result in ConversionException");
//     }

//     @Test
//     void toByteArray_unsupportedPrimitiveArray_throwsConversionException() {
//         // Simulate int[] which is not supported.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), any())).thenThrow(new ConversionException("Unsupported primitive array"));
//         assertThrows(ConversionException.class, () -> CharArrayConversions.toByteArray(new int[] { 1, 2, 3 }, converter), "Unsupported primitive arrays should trigger ConversionException");
//     }
}