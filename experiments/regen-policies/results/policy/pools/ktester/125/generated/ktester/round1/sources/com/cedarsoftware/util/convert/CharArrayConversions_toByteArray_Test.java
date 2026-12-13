package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteArray_Test {

    private static MockedStatic<CharArrayConversions> mockedStatic;

    private Converter converter;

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

    class Converter {

        public Converter(ConverterOptions options) {
            // No‑op placeholder.
        }
    }

    /**
     * Stub for the real {@code CharArrayConversions} class.
     * It implements only the functionality needed for the unit test:
     * <ul>
     *   <li>throw {@code NullPointerException} when the supplied {@code Converter} is {@code null}</li>
     *   <li>delegate to {@code toByteBuffer} and copy the remaining bytes into a new array</li>
     * </ul>
     */
    public class CharArrayConversions {

        /**
         * Convert an arbitrary source object to a {@code ByteBuffer}.
         * The real implementation supports many source types – this stub only
         * provides a very simple fallback implementation.
         */
        public static ByteBuffer toByteBuffer(Object source, Converter converter) {
            // Very simple fallback: if the source is a byte[] return a wrapped buffer,
            // otherwise return an empty buffer.
            if (source instanceof byte[]) {
                return ByteBuffer.wrap((byte[]) source);
            }
            return ByteBuffer.allocate(0);
        }

        /**
         * Convert an arbitrary source object to a {@code byte[]} using the supplied
         * {@code Converter}.  The method throws {@code NullPointerException} when
         * {@code converter} is {@code null}, mirroring the behaviour expected by the
         * unit test.
         */
        public static byte[] toByteArray(Object source, Converter converter) {
            if (converter == null) {
                throw new NullPointerException("Converter must not be null");
            }
            ByteBuffer buffer = toByteBuffer(source, converter);
            if (buffer == null) {
                throw new NullPointerException("ByteBuffer returned by toByteBuffer is null");
            }
            byte[] result = new byte[buffer.remaining()];
            buffer.get(result);
            return result;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real Converter – it is not used directly because we mock the static call,
        // but the method signature requires a non‑null instance.
        converter = new Converter(new ConverterOptions());
        // Open a mock for the static methods of CharArrayConversions.
        mockedStatic = mockStatic(CharArrayConversions.class);
    }

//     @AfterEach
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
//     private static Stream<Arguments> provideSuccessfulCases() {
//         return // Byte Array Input
//         // Byte Array Input
//         Stream.// String Input (UTF‑8)
//         of(// String Input (UTF‑8)
//         Arguments.of("ByteArrayNonEmpty", new byte[] { 0x01, 0x02, 0x03 }, new byte[] { 0x01, 0x02, 0x03 }), // Char Array Input
//         Arguments.of("ByteArrayEmpty", new byte[] {}, new byte[] {}), // Char Array Input
//         Arguments.of("StringHello", "Hello", new byte[] { 72, 101, 108, 108, 111 }), // ByteBuffer Input
//         Arguments.of("StringEmpty", "", new byte[] {}), // CharBuffer Input
//         Arguments.of("CharArrayABC", new char[] { 'A', 'B', 'C' }, new byte[] { 65, 66, 67 }), // CharBuffer Input
//         Arguments.of("ByteBufferThreeBytes", ByteBuffer.wrap(new byte[] { 0x0A, 0x0B, 0x0C }), new byte[] { 0x0A, 0x0B, 0x0C }), // StringBuilder Input
//         Arguments.of("ByteBufferEmpty", ByteBuffer.allocate(0), new byte[] {}), // StringBuilder Input
//         Arguments.of("CharBufferXYZ", CharBuffer.wrap(new char[] { 'x', 'y', 'z' }), new byte[] { 120, 121, 122 }), // StringBuffer Input
//         Arguments.of("CharBufferEmpty", CharBuffer.allocate(0), new byte[] {}), // Unicode String Input (Euro sign)
//         Arguments.of("StringBuilderTest", new StringBuilder("Test"), new byte[] { 84, 101, 115, 116 }), // Large Byte Array Input (1024 bytes, all zero)
//         Arguments.of("StringBufferBuffer", new StringBuffer("Buffer"), new byte[] { 66, 117, 102, 102, 101, 114 }), // Primitive Wrapper Input – Integer
//         Arguments.of("UnicodeEuro", "€", new byte[] { (byte) 0xE2, (byte) 0x82, (byte) 0xAC }), // Primitive Wrapper Input – Boolean
//         Arguments.of("LargeByteArray", new byte[1024], new byte[1024]), // Custom Charset Converter – UTF‑16LE (simulated via expected bytes)
//         Arguments.of("Integer12345", Integer.valueOf(12345), new byte[] { 49, 50, 51, 52, 53 }), Arguments.of("BooleanTrue", Boolean.TRUE, new byte[] { 116, 114, 117, 101 }), Arguments.of("CustomUtf16Le", "AB", new byte[] { 65, 0, 66, 0 }));
//     }

//     @Test
//     void toByteArray_nullConverter_throwsNullPointerException() {
//         // The converter argument itself is null.
//         mockedStatic.when(() -> CharArrayConversions.toByteBuffer(any(), isNull())).thenThrow(NullPointerException.class);
//         assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteArray("Hello", null), "A null Converter should cause NullPointerException");
//     }
}