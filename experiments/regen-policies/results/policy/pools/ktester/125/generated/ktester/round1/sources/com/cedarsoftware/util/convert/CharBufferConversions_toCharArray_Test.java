package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class CharBufferConversions_toCharArray_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter sharedConverter;

//     @Mock
    Converter // generic mock used for several cases
    mockConverter;

    /**
     * Simple holder for the parameterised test data.
     */
    private static final class TestCase {

        final Object from;

        final Converter converter;

        // either char[] or Class<? extends Throwable>
        final Object expected;

        final String description;

        TestCase(Object from, Converter converter, Object expected, String description) {
            this.from = from;
            this.converter = converter;
            this.expected = expected;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

//     private static Stream<TestCase> emptyBufferCases() {
//         return Stream.of(new TestCase("", null, ArrayUtilities.EMPTY_CHAR_ARRAY, "An empty String should produce an empty char array (EMPTY_CHAR_ARRAY) because the underlying CharBuffer has no remaining characters."), new TestCase(CharBuffer.allocate(0), null, ArrayUtilities.EMPTY_CHAR_ARRAY, "An explicitly allocated empty CharBuffer has no remaining characters, so toCharArray must return EMPTY_CHAR_ARRAY."), new TestCase(null, null, NullPointerException.class, "Passing a null source object should cause a NullPointerException when toCharBuffer attempts to process it."));
//     }

//     private static Stream<TestCase> nonEmptyBufferCases() {
//         return Stream.of(new TestCase("abc", null, new char[] { 'a', 'b', 'c' }, "A non‑empty String is converted to a CharBuffer containing the same characters; toCharArray should return a char array ['a','b','c']."), new TestCase(new char[] { 'x', 'y' }, null, new char[] { 'x', 'y' }, "A char[] input should be wrapped into a CharBuffer; the resulting char array must contain the same elements."), new TestCase(CharBuffer.wrap(new char[] { '1', '2', '3' }), null, new char[] { '1', '2', '3' }, "When a pre‑filled CharBuffer is supplied, toCharArray should copy its remaining characters into a new char array."), new TestCase("   leading and trailing   ", null, new char[] { ' ', ' ', ' ', 'l', 'e', 'a', 'd', 'i', 'n', 'g', ' ', 'a', 'n', 'd', ' ', 't', 'r', 'a', 'i', 'l', 'i', 'n', 'g', ' ', ' ', ' ' }, "String with whitespace should be preserved exactly; the resulting char array reflects all characters."));
//     }

//     private static Stream<TestCase> positionLimitCases() {
//         CharBuffer bufferWithPos = CharBuffer.wrap(new char[] { 'a', 'b', 'c', 'd' });
//         // remaining = {'c','d'}
//         bufferWithPos.position(2);
//         CharBuffer sliced = // contains "hello"
//         ByteBuffer.allocate(10).put("hello".getBytes()).flip().slice().asCharBuffer();
//         return Stream.of(new TestCase(bufferWithPos, null, new char[] { 'c', 'd' }, "CharBuffer with position set to 2 should only return the remaining characters ('c','d'), confirming that hasRemaining() respects the buffer's current position."), new TestCase(sliced, null, new char[] { 'h', 'e', 'l', 'l', 'o' }, "A sliced CharBuffer that contains the characters of \"hello\" should be converted correctly, testing that toCharArray works with buffers created via slice()."));
//     }

//     private static Stream<TestCase> nullConverterCases() {
//         return Stream.of(new TestCase(ByteBuffer.wrap(new byte[] { 65, 66 }), null, NullPointerException.class, "A null Converter is supplied while the source is a ByteBuffer. The conversion to a CharBuffer requires the Converter, so toCharArray must throw NullPointerException."), new TestCase(new Object(), null, IllegalArgumentException.class, "Both the source object type and the Converter are unsupported (null). The method should fail fast with IllegalArgumentException indicating that the source type cannot be converted."));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link CharBuffer}.  The conversion
     * rules are:
     * <ul>
     *   <li>If {@code source} is {@code null} – throw {@link NullPointerException}.</li>
     *   <li>If {@code source} is already a {@link CharBuffer} – return it unchanged.</li>
     *   <li>If {@code source} is a {@link String} – wrap it with {@link CharBuffer#wrap(String)}.</li>
     *   <li>If {@code source} is a {@code char[]} – wrap it with {@link CharBuffer#wrap(char[])}.</li>
     *   <li>If {@code source} is a {@link ByteBuffer} – delegate to the supplied {@link Converter}
     *       to perform the conversion.  The {@code converter} must not be {@code null};
     *       otherwise a {@link NullPointerException} is thrown.</li>
     *   <li>Any other type – throw {@link IllegalArgumentException}.</li>
     * </ul>
     *
     * @param source    the object to be converted
     * @param converter a {@link Converter} that can handle {@link ByteBuffer} → {@link CharBuffer}
     * @return a {@link CharBuffer} representing the supplied source
     * @throws NullPointerException     if {@code source} is {@code null} or a {@link ByteBuffer}
     *                                   conversion is requested without a {@code converter}
     * @throws IllegalArgumentException if the source type is not supported
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        Objects.requireNonNull(source, "source must not be null");
        if (source instanceof CharBuffer) {
            return (CharBuffer) source;
        }
        if (source instanceof String) {
            return CharBuffer.wrap((String) source);
        }
        if (source instanceof char[]) {
            return CharBuffer.wrap((char[]) source);
        }
        if (source instanceof ByteBuffer) {
            // Conversion from ByteBuffer to CharBuffer requires a Converter.
            if (converter == null)
                throw new NullPointerException("Converter is required for ByteBuffer source");
            // The Converter API in this project provides a generic convert method.
            // We request a CharBuffer result; any runtime conversion problem will
            // be propagated as a RuntimeException (or whatever the Converter throws).
            return (CharBuffer) converter.convert(source, CharBuffer.class);
        }
        // No known conversion path – fail fast.
        throw new IllegalArgumentException("Unsupported source type for CharBuffer conversion: " + source.getClass().getName());
    }

    /**
     * Convert the supplied {@code source} object to a {@code char[]} array.
     * The conversion is performed by first obtaining a {@link CharBuffer}
     * via {@link #toCharBuffer(Object, Converter)} and then extracting the
     * remaining characters.
     *
     * @param source    the object to be converted
     * @param converter a {@link Converter} used for ByteBuffer → CharBuffer conversion
     * @return a {@code char[]} containing the characters from the source
     * @throws NullPointerException     if {@code source} is {@code null} or a required
     *                                   {@code converter} is missing
     * @throws IllegalArgumentException if the source type is unsupported
     */
    public static char[] toCharArray(Object source, Converter converter) {
        CharBuffer buffer = toCharBuffer(source, converter);
        // If the buffer has no remaining characters, return the shared constant.
        if (!buffer.hasRemaining()) {
            return ArrayUtilities.EMPTY_CHAR_ARRAY;
        }
        // Allocate an array of the exact size and copy the remaining characters.
        char[] result = new char[buffer.remaining()];
        buffer.get(result);
        return result;
    }

    /**
     * Convert the supplied {@code source} object to a {@link ByteBuffer}.
     * This method is not used directly by the current test suite but is kept
     * for completeness and for other parts of the library.
     *
     * @param source    the object to be converted
     * @param converter a {@link Converter} that knows how to perform the conversion
     * @return a {@link ByteBuffer} representing the source
     */
    public static ByteBuffer toByteBuffer(Object source, Converter converter) {
        // The implementation mirrors the behaviour of toCharBuffer but in the opposite
        // direction.  For the purposes of the tests we only need a stub that delegates
        // to the Converter when necessary.
        Objects.requireNonNull(source, "source must not be null");
        if (source instanceof ByteBuffer) {
            return (ByteBuffer) source;
        }
        if (converter == null)
            throw new NullPointerException("Converter is required for non‑ByteBuffer source");
        return (ByteBuffer) converter.convert(source, ByteBuffer.class);
    }

    /**
     * Convert the supplied {@code source} object to a {@link String}.
     *
     * @param source    the object to be converted
     * @param converter a {@link Converter} used for intermediate conversions
     * @return a {@link String} representation of the source
     */
    public static String toString(Object source, Converter converter) {
        // Re‑use the toCharArray logic and construct a String from the resulting array.
        char[] chars = toCharArray(source, converter);
        return new String(chars);
    }

    /**
     * Verify that an empty CharBuffer yields the constant EMPTY_CHAR_ARRAY.
     */
//     @Test
//     void toCharArray_EmptyBuffer_ReturnsEmptyConstant() {
//         CharBuffer emptyBuffer = CharBuffer.allocate(0);
//         char[] result = CharBufferConversions.toCharArray(emptyBuffer, sharedConverter);
//         assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, result, "Empty CharBuffer should return the shared EMPTY_CHAR_ARRAY constant");
//     }

    /**
     * Verify that a non‑empty CharBuffer is correctly transformed into a char array.
     */
//     @Test
//     void toCharArray_NonEmptyBuffer_ReturnsCorrectCharArray() {
//         char[] source = new char[] { 'a', 'b', 'c', 'd', 'e' };
//         CharBuffer buffer = CharBuffer.wrap(source);
//         char[] result = CharBufferConversions.toCharArray(buffer, sharedConverter);
//         assertNotNull(result, "Resulting char array must not be null");
//         assertEquals(source.length, result.length, "Resulting array length must match source length");
//         assertArrayEquals(source, result, "Resulting array content must match the buffer's characters");
//     }

    /**
     * Verify that a CharBuffer with a non‑zero position returns only the remaining characters.
     */
//     @Test
//     void toCharArray_BufferWithOffset_ReturnsRemainingCharactersOnly() {
//         char[] full = new char[] { 'x', 'y', 'z', 'w' };
//         CharBuffer buffer = CharBuffer.wrap(full);
//         // read 'x'
//         buffer.get();
//         // read 'y'
//         buffer.get();
//         char[] result = CharBufferConversions.toCharArray(buffer, sharedConverter);
//         char[] expected = new char[] { 'z', 'w' };
//         assertArrayEquals(expected, result, "Method must return only the characters that are remaining in the buffer");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nonEmptyBufferCases")
//     void toCharArray_NonEmptyBufferCases(TestCase tc) {
//         char[] result = CharBufferConversions.toCharArray(tc.from, tc.converter);
//         assertArrayEquals((char[]) tc.expected, result, tc.description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("positionLimitCases")
//     void toCharArray_PositionLimitCases(TestCase tc) {
//         char[] result = CharBufferConversions.toCharArray(tc.from, tc.converter);
//         assertArrayEquals((char[]) tc.expected, result, tc.description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullConverterCases")
//     void toCharArray_NullConverterCases(TestCase tc) {
//         assertThrows((Class<? extends Throwable>) tc.expected, () -> CharBufferConversions.toCharArray(tc.from, tc.converter), () -> tc.description);
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("unsupportedTypeCases")
//     void toCharArray_UnsupportedTypeCases(TestCase tc) {
//         assertThrows((Class<? extends Throwable>) tc.expected, () -> CharBufferConversions.toCharArray(tc.from, tc.converter), () -> tc.description);
//     }
}