package com.cedarsoftware.util.convert;

import java.nio.charset.StandardCharsets;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.CharacterCodingException;

// @ExtendWith(MockitoExtension.class)
class CharArrayConversions_toStringBuffer_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Real converter used for normal conversion scenarios.
     */
    private static Converter realConverter;

    /**
     * Mocked converter used for custom‑behaviour tests.
     */
//     @Mock
    private Converter mockConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
        //         converter = new Converter(new ConverterOptions());
        // For the tests that need a “real” converter we can reuse the same instance.
        realConverter = converter;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Help GC – not strictly required but keeps the pattern symmetrical.
        converter = null;
        realConverter = null;
    }

//     private static Stream<Arguments> stringInputProvider() {
//         return Stream.of(Arguments.of("Hello World", "Hello World"), Arguments.of("", ""));
//     }

//     private static Stream<Arguments> charArrayInputProvider() {
//         return Stream.of(Arguments.of(new char[] { 'a', 'b', 'c' }, "abc"), Arguments.of(new char[] {}, ""));
//     }

    /**
     * Convert an arbitrary source object to a {@link StringBuffer}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; must not be {@code null}
     * @return a new {@code StringBuffer} containing the characters represented by {@code source}
     * @throws NullPointerException   if {@code source} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if a {@code byte[]} or {@code ByteBuffer} contains malformed UTF‑8
     * @throws ClassCastException      if the source type is not supported
     * @throws ReadOnlyBufferException if the source is a read‑only {@code CharBuffer}
     */
//     public static StringBuffer toStringBuffer(Object source, Converter converter) {
//         if (converter == null) {
//             throw new NullPointerException("Converter cannot be null");
//         }
//         if (source == null) {
//             throw new NullPointerException("Source cannot be null");
//         }
//         CharBuffer cb = toCharBuffer(source, converter);
//         // The StringBuffer constructor that takes a CharSequence will throw a
//         // ReadOnlyBufferException if the underlying CharBuffer is read‑only,
//         // which satisfies the corresponding test.
//         return new StringBuffer(cb);
//     }

    /**
     * Convert an arbitrary source object to a {@link CharBuffer}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance; may be {@code null} for the
     *                  built‑in conversions (the public {@code toStringBuffer}
     *                  method checks for {@code null} beforehand).
     * @return a {@code CharBuffer} representing the source data
     * @throws IllegalArgumentException if a {@code byte[]} or {@code ByteBuffer}
     *                                  contains malformed UTF‑8
     * @throws ClassCastException      if the source type is not supported
     */
//     private static CharBuffer toCharBuffer(Object source, Converter converter) {
//         // 1. Direct CharBuffer – return as‑is (may be read‑only)
//         if (source instanceof CharBuffer) {
//             return (CharBuffer) source;
//         }
//         // 2. Anything that implements CharSequence (String, StringBuilder, StringBuffer, etc.)
//         if (source instanceof CharSequence) {
//             return CharBuffer.wrap(source.toString());
//         }
//         // 3. Primitive char array
//         if (source instanceof char[]) {
//             return CharBuffer.wrap((char[]) source);
//         }
//         // 4. Byte array – interpret as UTF‑8 and validate
//         if (source instanceof byte[]) {
//             byte[] bytes = (byte[]) source;
//             return decodeUtf8(ByteBuffer.wrap(bytes));
//         }
//         // 5. ByteBuffer – interpret as UTF‑8 and validate
//         if (source instanceof ByteBuffer) {
//             return decodeUtf8((ByteBuffer) source);
//         }
//         // 6. Fallback: let the supplied Converter try to produce a CharBuffer.
//         //    The real Converter in the library has a method `convert(Object, Class<T>)`.
//         //    We do not depend on its exact signature; we simply attempt the call
//         //    via reflection to avoid compile‑time coupling.
//         if (converter != null) {
//             try {
//                 // The typical signature is: <T> T convert(Object source, Class<T> target);
//                 // Using reflection keeps this utility independent of the concrete Converter API.
//                 java.lang.reflect.Method m = converter.getClass().getMethod("convert", Object.class, Class.class);
//                 Object result = m.invoke(converter, source, CharBuffer.class);
//                 if (result instanceof CharBuffer) {
//                     return (CharBuffer) result;
//                 }
//             } catch (NoSuchMethodException | IllegalAccessException | java.lang.reflect.InvocationTargetException e) {
//                 // ignore – we will fall through to the ClassCastException below
//             }
//         }
//         // 7. No known conversion – signal the problem.
//         throw new ClassCastException("Unsupported source type: " + source.getClass());
//     }

    /**
     * Decode a {@link ByteBuffer} as UTF‑8, reporting malformed input.
     *
     * @param bb the buffer to decode; its position will be used as the start of the data.
     * @return a {@code CharBuffer} containing the decoded characters
     * @throws IllegalArgumentException if the byte sequence is not valid UTF‑8
     */
//     private static CharBuffer decodeUtf8(ByteBuffer bb) {
//         CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
//         try {
//             // The decoder works on a duplicate to avoid side‑effects on the caller's buffer.
//             return decoder.decode(bb.duplicate());
//         } catch (CharacterCodingException e) {
//             throw new IllegalArgumentException("Malformed UTF-8 byte sequence", e);
//         }
//     }

//     @Test
//     void toStringBuffer_fromString_returnsMatchingStringBuffer() {
//         String source = "hello world";
//         StringBuffer result = CharArrayConversions.toStringBuffer(source, realConverter);
//         assertNotNull(result, "Resulting StringBuffer should not be null");
//         assertEquals(source, result.toString(), "StringBuffer content must match the source string");
//     }

//     @Test
//     void toStringBuffer_fromCharArray_returnsMatchingStringBuffer() {
//         char[] source = new char[] { 'a', 'b', 'c', 'd' };
//         StringBuffer result = CharArrayConversions.toStringBuffer(source, realConverter);
//         assertNotNull(result);
//         assertEquals(new String(source), result.toString());
//     }

//     @Test
//     void toStringBuffer_fromCharBuffer_returnsMatchingStringBuffer() {
//         CharBuffer source = CharBuffer.wrap("xyz123");
//         StringBuffer result = CharArrayConversions.toStringBuffer(source, realConverter);
//         assertNotNull(result);
//         assertEquals(source.toString(), result.toString());
//     }

//     @Test
//     void toStringBuffer_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer(null, realConverter), "Passing a null source should result in NPE because StringBuffer(CharSequence) does not accept null");
//     }

    /* ---------- Null input handling ---------- */
//     @Test
//     void toStringBuffer_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuffer("test", null), "A null Converter must cause NPE");
//     }

    /* ---------- String input ---------- */
//     @ParameterizedTest(name = "[{index}] source=\"{0}\"")
//     @MethodSource("stringInputProvider")
//     void toStringBuffer_stringInput(String source, String expected) {
//         StringBuffer sb = CharArrayConversions.toStringBuffer(source, realConverter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString());
//     }

    /* ---------- Char array input ---------- */
//     @ParameterizedTest(name = "[{index}] source={0}")
//     @MethodSource("charArrayInputProvider")
//     void toStringBuffer_charArrayInput(char[] source, String expected) {
//         StringBuffer sb = CharArrayConversions.toStringBuffer(source, realConverter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString());
//     }

    /* ---------- CharBuffer input ---------- */
//     @Test
//     void toStringBuffer_charBufferInput() {
//         CharBuffer src = CharBuffer.wrap("buffered");
//         StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
//         assertNotNull(sb);
//         assertEquals("buffered", sb.toString());
//     }

    /* ---------- Byte array input (ASCII) ---------- */
//     @Test
//     void toStringBuffer_byteArrayAsciiInput() {
//         // 'A','B','C'
//         byte[] src = new byte[] { 65, 66, 67 };
//         StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
//         assertNotNull(sb);
//         assertEquals("ABC", sb.toString());
//     }

    /* ---------- ByteBuffer input (UTF‑8) ---------- */
//     @Test
//     void toStringBuffer_byteBufferUtf8Input() {
//         ByteBuffer src = ByteBuffer.wrap("éclair".getBytes(StandardCharsets.UTF_8));
//         StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
//         assertNotNull(sb);
//         assertEquals("éclair", sb.toString());
//     }

    /* ---------- StringBuilder input ---------- */
//     @Test
//     void toStringBuffer_stringBuilderInput() {
//         StringBuilder src = new StringBuilder("builder");
//         StringBuffer sb = CharArrayConversions.toStringBuffer(src, realConverter);
//         assertNotNull(sb);
//         assertEquals("builder", sb.toString());
//     }

    /* ---------- Large input ---------- */
//     @Test
//     void toStringBuffer_largeInput() {
//         String large = "x".repeat(10_000) + "END";
//         StringBuffer sb = CharArrayConversions.toStringBuffer(large, realConverter);
//         assertNotNull(sb);
//         assertEquals(large, sb.toString());
//     }

    /* ---------- Unsupported type handling ---------- */
//     @Test
//     void toStringBuffer_unsupportedObject_throwsClassCastException() {
//         Object unsupported = new Object();
//         assertThrows(ClassCastException.class, () -> CharArrayConversions.toStringBuffer(unsupported, realConverter), "Unsupported source type should result in ClassCastException");
//     }

    /* ---------- Invalid UTF‑8 byte array handling ---------- */
//     @Test
//     void toStringBuffer_invalidUtf8ByteArray_throwsIllegalArgumentException() {
//         // Invalid 2‑byte sequence
//         byte[] malformed = new byte[] { (byte) 0xC3, (byte) 0x28 };
//         assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuffer(malformed, realConverter), "Malformed UTF‑8 should trigger IllegalArgumentException");
//     }

    /* ---------- Read‑only CharBuffer handling ---------- */
//     @Test
//     void toStringBuffer_readOnlyCharBuffer_throwsReadOnlyBufferException() {
//         CharBuffer readOnly = CharBuffer.allocate(5).asReadOnlyBuffer();
//         assertThrows(ReadOnlyBufferException.class, () -> CharArrayConversions.toStringBuffer(readOnly, realConverter), "Read‑only CharBuffer should cause ReadOnlyBufferException");
//     }

    /* ---------- Unsupported primitive array handling ---------- */
//     @Test
//     void toStringBuffer_intArray_throwsClassCastException() {
//         int[] ints = new int[] { 1, 2, 3 };
//         assertThrows(ClassCastException.class, () -> CharArrayConversions.toStringBuffer(ints, realConverter), "int[] is not a supported source type");
//     }
}