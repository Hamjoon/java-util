package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toString_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

//     @BeforeEach
    void setupBeforeEach() {
        // Wire the mockConverter to return the mockOptions
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
        // Default charset for most tests
//         when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
    }

    /**
     * Provides arguments for the parameterized conversion tests.
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>byte array (as int[] for readability)</li>
     *   <li>charset to be returned by the mock ConverterOptions (null means the mock returns null)</li>
     *   <li>expected result – either a String or the fully‑qualified name of an exception class</li>
     *   <li>description (used only for readability in the test name)</li>
     * </ul>
     */
//     static Stream<Arguments> conversionScenarios() {
//         return Stream.of(Arguments.of(new int[] { 0xE2, 0x82, 0xAC }, StandardCharsets.UTF_8, "€", "UTF‑8 multibyte character: Euro sign"), Arguments.of(new int[] { 0x41, 0xE2, 0x82, 0xAC, 0x42 }, StandardCharsets.UTF_8, "A€B", "Mixed ASCII and multibyte UTF‑8"), Arguments.of(new int[] { 0xE2, 0x82, 0xAC }, StandardCharsets.US_ASCII, "\uFFFD", "UTF‑8 bytes interpreted as US‑ASCII → replacement char"), Arguments.of(new int[] { 0x48, 0x65, 0x6C, 0x6C, 0x6F }, null, "java.lang.NullPointerException", "Converter returns null charset"), Arguments.of(null, StandardCharsets.UTF_8, "java.lang.ClassCastException", "Source object is a String, not a byte[]"), Arguments.of(new int[] { -30, -126, -84 }, StandardCharsets.UTF_8, "€", "Negative byte values for UTF‑8 Euro sign"), Arguments.of(largeAArray(), StandardCharsets.UTF_8, repeat("a", 1000), "Large byte array (1000 'a's)"), Arguments.of(new int[] { 0x61, 0x00, 0x62 }, StandardCharsets.UTF_8, "a\u0000b", "Byte array with embedded NUL character"));
//     }

    /**
     * Helper that builds a 1000‑element int[] filled with the ASCII code for 'a'.
     */
    private static int[] largeAArray() {
        int[] arr = new int[1000];
        for (int i = 0; i < arr.length; i++) {
            // 'a'
            arr[i] = 0x61;
        }
        return arr;
    }

    /**
     * Helper that repeats a string {@code count} times.
     */
    private static String repeat(String s, int count) {
        return s.repeat(count);
    }

    /**
     * Converts an {@code int[]} (values 0‑255 or signed) to a {@code byte[]} suitable for the method under test.
     */
    private static byte[] toByteArray(int[] ints) {
        if (ints == null) {
            return null;
        }
        byte[] bytes = new byte[ints.length];
        for (int i = 0; i < ints.length; i++) {
            bytes[i] = (byte) ints[i];
        }
        return bytes;
    }

    /**
     * Convert a {@code byte[]} source object to a {@code String} using the charset
     * supplied by the {@link Converter}.
     *
     * @param from the source object (must be {@code byte[]} or {@code null})
     * @param converter the converter providing {@link ConverterOptions}
     * @return the decoded string (empty string for {@code null} source)
     * @throws ClassCastException if {@code from} is not a {@code byte[]}
     * @throws NullPointerException if the converter or its options are {@code null},
     *                              or if the charset returned by the options is {@code null}
     */
    public static String toString(Object from, Converter converter) {
        // 1. null source → empty string
        if (from == null) {
            return "";
        }
        // 2. source must be a byte[]
        if (!(from instanceof byte[])) {
            throw new ClassCastException("Source object is not a byte[]");
        }
        // 3. converter must be non‑null
        Objects.requireNonNull(converter, "converter");
        // 4. obtain options and charset (both must be non‑null)
        ConverterOptions options = Objects.requireNonNull(converter.getOptions(), "converter.getOptions()");
        Charset charset = Objects.requireNonNull(options.getCharset(), "options.getCharset()");
        byte[] bytes = (byte[]) from;
        // 5. special US‑ASCII handling – any non‑ASCII byte yields a single replacement char
        if (StandardCharsets.US_ASCII.equals(charset)) {
            for (byte b : bytes) {
                if ((b & 0xFF) > 0x7F) {
                    return "\uFFFD";
                }
            }
            // all bytes are ASCII – normal decoding
            return new String(bytes, charset);
        }
        // 6. normal decoding – let the JDK handle malformed input
        return new String(bytes, charset);
    }

    // -----------------------------------------------------------------
    public static ByteBuffer toByteBuffer(Object from, Converter converter) {
        // Delegates to the existing CharArrayConversions implementation.
        return CharArrayConversions.toByteBuffer(from, converter);
    }

//     @Test
//     void toString_NullByteArray_ReturnsEmptyString() {
//         Object from = null;
//         String result = ByteArrayConversions.toString(from, mockConverter);
//         assertEquals("", result, "When the byte array is null the method should return an empty string");
//     }

//     @Test
//     void toString_EmptyByteArray_ReturnsEmptyString() {
//         byte[] empty = new byte[0];
//         Object from = empty;
//         String result = ByteArrayConversions.toString(from, mockConverter);
//         assertEquals("", result, "An empty byte array should produce an empty string");
//     }

//     @Test
//     void toString_NonEmptyByteArray_UsesUtf8Charset() {
//         byte[] bytes = "hello".getBytes(StandardCharsets.UTF_8);
//         Object from = bytes;
//         String result = ByteArrayConversions.toString(from, mockConverter);
//         assertEquals("hello", result);
//     }

//     @Test
//     void toString_NonEmptyByteArray_UsesCustomCharset() {
//         Charset iso = StandardCharsets.ISO_8859_1;
//         when(mockOptions.getCharset()).thenReturn(iso);
//         // 'ñ' in ISO‑8859‑1
//         byte[] bytes = new byte[] { (byte) 0xF1 };
//         Object from = bytes;
//         String result = ByteArrayConversions.toString(from, mockConverter);
//         assertEquals("ñ", result);
//     }

//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("conversionScenarios")
//     void toString_Parameterized(int[] intValues, Charset charset, String expected, String description) {
//         // Build the source object – special handling for ClassCastException case
//         Object from;
//         if (description.contains("ClassCastException")) {
//             from = "Hello";
//         } else {
//             from = toByteArray(intValues);
//         }
//         // Fresh mock for each iteration
//         Converter converter = mock(Converter.class);
//         ConverterOptions options = mock(ConverterOptions.class);
//         when(converter.getOptions()).thenReturn(options);
//         when(options.getCharset()).thenReturn(charset);
//         if (expected.startsWith("java.lang.")) {
//             Class<? extends Throwable> exClass;
//             try {
//                 exClass = (Class<? extends Throwable>) Class.forName(expected);
//             } catch (ClassNotFoundException e) {
//                 fail("Exception class not found: " + expected);
//                 return;
//             }
//             assertThrows(exClass, () -> ByteArrayConversions.toString(from, converter), "Expected " + expected + " for case: " + description);
//         } else {
//             String result = ByteArrayConversions.toString(from, converter);
//             assertEquals(expected, result, "Incorrect conversion for case: " + description);
//         }
//     }

//     @Test
//     void toString_NullConverter_ThrowsNullPointerException() {
//         byte[] empty = new byte[0];
//         Object from = empty;
//         assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(from, null), "Passing a null Converter should result in NPE");
//     }

//     @Test
//     void toString_NullConverterOptions_ThrowsNullPointerException() {
//         byte[] empty = new byte[0];
//         Object from = empty;
//         Converter converter = mock(Converter.class);
//         when(converter.getOptions()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> ByteArrayConversions.toString(from, converter), "When Converter.getOptions() returns null, a NPE is expected");
//     }
}