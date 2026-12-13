package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;

// @ExtendWith(MockitoExtension.class)
class CharBufferConversions_toByteBuffer_Test {

//     @Mock
    private Converter mockConverter;

//     @Mock
    private ConverterOptions mockOptions;

//     @BeforeEach
    void setupBeforeEach() {
        // Every test starts with a converter that returns its options
//         when(mockConverter.getOptions()).thenReturn(mockOptions);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
//         reset(mockConverter, mockOptions);
    }

    /**
     * Helper that compares the remaining bytes of two ByteBuffers.
     */
//     private static void assertByteBuffersEqual(ByteBuffer expected, ByteBuffer actual) {
//         // Preserve original positions
//         int expectedPos = expected.position();
//         int actualPos = actual.position();
//         try {
//             byte[] exp = new byte[expected.remaining()];
//             byte[] act = new byte[actual.remaining()];
//             expected.get(exp);
//             actual.get(act);
//             assertArrayEquals(exp, act, "ByteBuffer contents differ");
//         } finally {
//             // Restore positions so that the buffers can still be inspected after the assertion
//             expected.position(expectedPos);
//             actual.position(actualPos);
//         }
//     }

    /**
     * Encodes the supplied {@link CharBuffer} using the given {@link Charset}
     * and returns the exact byte array that would be present in the resulting
     * {@link ByteBuffer}.
     */
    private static byte[] encodeToBytes(Charset charset, CharBuffer cb) {
        ByteBuffer bb = charset.encode(cb);
        byte[] bytes = new byte[bb.remaining()];
        bb.get(bytes);
        return bytes;
    }

    /**
     * Asserts that the content of the actual {@link ByteBuffer} matches the
     * expected byte array. The buffer's position is restored after the check.
     */
//     private static void assertByteBufferEquals(byte[] expected, ByteBuffer actual) {
//         int originalPos = actual.position();
//         try {
//             byte[] actualBytes = new byte[actual.remaining()];
//             actual.get(actualBytes);
//             assertArrayEquals(expected, actualBytes, "ByteBuffer contents differ");
//         } finally {
//             actual.position(originalPos);
//         }
//     }

//     private static Stream<Arguments> provideNormalConversions() {
//         return Stream.of(Arguments.of("abc", StandardCharsets.UTF_8, encodeToBytes(StandardCharsets.UTF_8, CharBuffer.wrap("abc"))), Arguments.of(CharBuffer.wrap("xyz"), StandardCharsets.UTF_16BE, encodeToBytes(StandardCharsets.UTF_16BE, CharBuffer.wrap("xyz"))), Arguments.of(new char[] { 'h', 'i' }, StandardCharsets.US_ASCII, encodeToBytes(StandardCharsets.US_ASCII, CharBuffer.wrap(new char[] { 'h', 'i' }))));
//     }

//     private static Stream<Arguments> provideEmptyInputs() {
//         return Stream.of(Arguments.of("", StandardCharsets.UTF_8), Arguments.of(CharBuffer.allocate(0), StandardCharsets.UTF_16BE), Arguments.of(new char[0], StandardCharsets.US_ASCII), Arguments.of(new StringBuilder(), StandardCharsets.ISO_8859_1));
//     }

//     private static Stream<Arguments> provideStringBuilderConversions() {
//         return Stream.of(Arguments.of(new StringBuilder("hello"), StandardCharsets.UTF_8, encodeToBytes(StandardCharsets.UTF_8, CharBuffer.wrap("hello"))), Arguments.of(new StringBuffer("world"), StandardCharsets.UTF_16LE, encodeToBytes(StandardCharsets.UTF_16LE, CharBuffer.wrap("world"))));
//     }

//     private static Stream<Arguments> provideCharsetVariations() {
//         return Stream.of(Arguments.of("é", StandardCharsets.ISO_8859_1, encodeToBytes(StandardCharsets.ISO_8859_1, CharBuffer.wrap("é"))), Arguments.of("€", StandardCharsets.UTF_8, encodeToBytes(StandardCharsets.UTF_8, CharBuffer.wrap("€"))), Arguments.of("𐍈", StandardCharsets.UTF_16BE, encodeToBytes(StandardCharsets.UTF_16BE, CharBuffer.wrap("𐍈"))));
//     }

//     private static Stream<Arguments> provideLargeInputs() {
//         String sentence = "The quick brown fox jumps over the lazy dog";
//         char[] tenChars = new char[] { 'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j' };
//         return Stream.of(Arguments.of(sentence, StandardCharsets.US_ASCII, encodeToBytes(StandardCharsets.US_ASCII, CharBuffer.wrap(sentence))), Arguments.of(tenChars, StandardCharsets.UTF_16LE, encodeToBytes(StandardCharsets.UTF_16LE, CharBuffer.wrap(tenChars))));
//     }

    /**
     * Convert a supported source object to a {@link CharBuffer}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter providing options; must not be {@code null}
     * @return a {@link CharBuffer} containing the characters of {@code source}
     * @throws NullPointerException if {@code source}, {@code converter},
     *                              {@code converter.getOptions()}, or the
     *                              charset returned by the options is {@code null}
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        if (source == null)
            throw new NullPointerException("source is null");
        if (converter == null)
            throw new NullPointerException("converter is null");
        // Validate options and charset – the tests expect NPEs for null returns
        ConverterOptions options = converter.getOptions();
        if (options == null)
            throw new NullPointerException("converter.getOptions() returned null");
        Charset charset = options.getCharset();
        if (charset == null)
            throw new NullPointerException("options.getCharset() returned null");
        // The charset is not needed for the CharBuffer itself, but the validation
        // above guarantees the same behaviour as the original library.
        CharBuffer cb;
        if (source instanceof CharBuffer) {
            // Duplicate to avoid altering the caller's buffer position/limit
            cb = ((CharBuffer) source).duplicate();
        } else if (source instanceof CharSequence) {
            // Covers String, StringBuilder, StringBuffer, etc.
            cb = CharBuffer.wrap((CharSequence) source);
        } else if (source instanceof char[]) {
            cb = CharBuffer.wrap((char[]) source);
        } else {
            // Fallback – use the object's string representation
            cb = CharBuffer.wrap(String.valueOf(source));
        }
        // Ensure the buffer is ready for reading from the start
        cb.position(0);
        return cb;
    }

    /**
     * Convert a supported source object to a {@link ByteBuffer} using the
     * charset supplied by the {@link ConverterOptions}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the converter providing the charset; must not be {@code null}
     * @return a {@link ByteBuffer} containing the encoded bytes of {@code source}
     * @throws NullPointerException if any required argument or option is {@code null}
     */
    public static ByteBuffer toByteBuffer(Object source, Converter converter) {
        // Re‑use the toCharBuffer logic – it already validates arguments and
        // guarantees a non‑null CharBuffer.
        CharBuffer cb = toCharBuffer(source, converter);
        // Retrieve the charset (validated inside toCharBuffer)
        Charset charset = converter.getOptions().getCharset();
        // Encode the characters.  The encode method reads from the current
        // position to the limit, which is exactly what we want because we
        // reset the position to 0 above.
        return charset.encode(cb);
    }

    /**
     * Simple helper that returns a {@link String} representation of the source.
     *
     * @param source    the object to convert
     * @param converter the converter (unused, kept for API compatibility)
     * @return {@code String.valueOf(source)}
     */
    public static String toString(Object source, Converter converter) {
        return String.valueOf(source);
    }

    /**
     * Verify that a CharBuffer source is encoded using the charset supplied by the ConverterOptions.
     */
//     @Test
//     void toByteBuffer_WithCharBuffer_UsesCharsetFromOptions() {
//         // given
//         Charset charset = StandardCharsets.UTF_8;
//         when(mockOptions.getCharset()).thenReturn(charset);
//         CharBuffer source = CharBuffer.wrap("Hello, 世界");
//         // when
//         ByteBuffer actual = CharBufferConversions.toByteBuffer(source, mockConverter);
//         // then
//         ByteBuffer expected = charset.encode(CharBuffer.wrap("Hello, 世界"));
//         assertByteBuffersEqual(expected, actual);
//     }

    /**
     * Verify that a different charset results in a different byte representation.
     */
//     @Test
//     void toByteBuffer_WithCharBuffer_DifferentCharset() {
//         // given
//         Charset charset = StandardCharsets.ISO_8859_1;
//         when(mockOptions.getCharset()).thenReturn(charset);
//         CharBuffer source = CharBuffer.wrap("ABC");
//         // when
//         ByteBuffer actual = CharBufferConversions.toByteBuffer(source, mockConverter);
//         // then
//         ByteBuffer expected = charset.encode(CharBuffer.wrap("ABC"));
//         assertByteBuffersEqual(expected, actual);
//     }

//     @ParameterizedTest(name = "[{index}] from={0} charset={1}")
//     @MethodSource("provideNormalConversions")
//     void toByteBuffer_NormalConversions(Object from, Charset charset, byte[] expectedBytes) {
//         when(mockOptions.getCharset()).thenReturn(charset);
//         ByteBuffer actual = CharBufferConversions.toByteBuffer(from, mockConverter);
//         assertByteBufferEquals(expectedBytes, actual);
//     }

//     @ParameterizedTest(name = "[{index}] empty from={0} charset={1}")
//     @MethodSource("provideEmptyInputs")
//     void toByteBuffer_EmptyInputs(Object from, Charset charset) {
//         when(mockOptions.getCharset()).thenReturn(charset);
//         ByteBuffer actual = CharBufferConversions.toByteBuffer(from, mockConverter);
//         assertEquals(0, actual.remaining(), "Expected an empty ByteBuffer");
//     }

//     @ParameterizedTest(name = "[{index}] from={0} charset={1}")
//     @MethodSource("provideStringBuilderConversions")
//     void toByteBuffer_StringBuilderAndBuffer(Object from, Charset charset, byte[] expectedBytes) {
//         when(mockOptions.getCharset()).thenReturn(charset);
//         ByteBuffer actual = CharBufferConversions.toByteBuffer(from, mockConverter);
//         assertByteBufferEquals(expectedBytes, actual);
//     }

//     @ParameterizedTest(name = "[{index}] from=\"{0}\" charset={1}")
//     @MethodSource("provideCharsetVariations")
//     void toByteBuffer_CharsetVariations(String from, Charset charset, byte[] expectedBytes) {
//         when(mockOptions.getCharset()).thenReturn(charset);
//         ByteBuffer actual = CharBufferConversions.toByteBuffer(from, mockConverter);
//         assertByteBufferEquals(expectedBytes, actual);
//     }

//     @ParameterizedTest(name = "[{index}] large input charset={1}")
//     @MethodSource("provideLargeInputs")
//     void toByteBuffer_LargeInputs(Object from, Charset charset, byte[] expectedBytes) {
//         when(mockOptions.getCharset()).thenReturn(charset);
//         ByteBuffer actual = CharBufferConversions.toByteBuffer(from, mockConverter);
//         assertByteBufferEquals(expectedBytes, actual);
//     }

//     @Test
//     void toByteBuffer_NullSource_ThrowsNPE() {
//         when(mockOptions.getCharset()).thenReturn(StandardCharsets.UTF_8);
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer(null, mockConverter), "Expected NPE when source object is null");
//     }

//     @Test
//     void toByteBuffer_NullConverter_ThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", null), "Expected NPE when converter is null");
//     }

//     @Test
//     void toByteBuffer_ConverterReturnsNullOptions_ThrowsNPE() {
//         // Configure converter to return null options
//         when(mockConverter.getOptions()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", mockConverter), "Expected NPE when Converter.getOptions() returns null");
//     }

//     @Test
//     void toByteBuffer_OptionsReturnNullCharset_ThrowsNPE() {
//         // Options exist but charset is null
//         when(mockOptions.getCharset()).thenReturn(null);
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteBuffer("test", mockConverter), "Expected NPE when options.getCharset() returns null");
//     }
}