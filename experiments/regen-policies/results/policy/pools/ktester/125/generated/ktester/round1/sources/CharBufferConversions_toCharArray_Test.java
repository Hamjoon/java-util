package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.CharBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toCharArray_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter sharedConverter;

    @Mock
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

    @BeforeAll
    static void setupBeforeAll() {
        // The no‑arg constructor no longer exists; create with default options.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        sharedConverter = null;
    }

    private static Stream<TestCase> emptyBufferCases() {
        return Stream.of(new TestCase("", null, ArrayUtilities.EMPTY_CHAR_ARRAY, "An empty String should produce an empty char array (EMPTY_CHAR_ARRAY) because the underlying CharBuffer has no remaining characters."), new TestCase(CharBuffer.allocate(0), null, ArrayUtilities.EMPTY_CHAR_ARRAY, "An explicitly allocated empty CharBuffer has no remaining characters, so toCharArray must return EMPTY_CHAR_ARRAY."), new TestCase(null, null, NullPointerException.class, "Passing a null source object should cause a NullPointerException when toCharBuffer attempts to process it."));
    }

    private static Stream<TestCase> nonEmptyBufferCases() {
        return Stream.of(new TestCase("abc", null, new char[] { 'a', 'b', 'c' }, "A non‑empty String is converted to a CharBuffer containing the same characters; toCharArray should return a char array ['a','b','c']."), new TestCase(new char[] { 'x', 'y' }, null, new char[] { 'x', 'y' }, "A char[] input should be wrapped into a CharBuffer; the resulting char array must contain the same elements."), new TestCase(CharBuffer.wrap(new char[] { '1', '2', '3' }), null, new char[] { '1', '2', '3' }, "When a pre‑filled CharBuffer is supplied, toCharArray should copy its remaining characters into a new char array."), new TestCase("   leading and trailing   ", null, new char[] { ' ', ' ', ' ', 'l', 'e', 'a', 'd', 'i', 'n', 'g', ' ', 'a', 'n', 'd', ' ', 't', 'r', 'a', 'i', 'l', 'i', 'n', 'g', ' ', ' ', ' ' }, "String with whitespace should be preserved exactly; the resulting char array reflects all characters."));
    }

    private static Stream<TestCase> positionLimitCases() {
        CharBuffer bufferWithPos = CharBuffer.wrap(new char[] { 'a', 'b', 'c', 'd' });
        // remaining = {'c','d'}
        bufferWithPos.position(2);
        CharBuffer sliced = ByteBuffer.allocate(10).put("hello".getBytes()).flip().// contains "hello"
        slice().asCharBuffer();
        return Stream.of(new TestCase(bufferWithPos, null, new char[] { 'c', 'd' }, "CharBuffer with position set to 2 should only return the remaining characters ('c','d'), confirming that hasRemaining() respects the buffer's current position."), new TestCase(sliced, null, new char[] { 'h', 'e', 'l', 'l', 'o' }, "A sliced CharBuffer that contains the characters of \"hello\" should be converted correctly, testing that toCharArray works with buffers created via slice()."));
    }

    private static Stream<TestCase> nullConverterCases() {
        return Stream.of(new TestCase(ByteBuffer.wrap(new byte[] { 65, 66 }), null, NullPointerException.class, "A null Converter is supplied while the source is a ByteBuffer. The conversion to a CharBuffer requires the Converter, so toCharArray must throw NullPointerException."), new TestCase(new Object(), null, IllegalArgumentException.class, "Both the source object type and the Converter are unsupported (null). The method should fail fast with IllegalArgumentException indicating that the source type cannot be converted."));
    }

//     private static Stream<TestCase> unsupportedTypeCases() {
//         // A Converter that simply throws RuntimeException when asked to convert.
//         Converter throwingConverter = Mockito.mock(Converter.class);
//         Mockito.doThrow(new RuntimeException("conversion failed")).when(throwingConverter).convert(any(), any());
//         return Stream.of(new TestCase(Integer.valueOf(12345), new Converter(new ConverterOptions()), IllegalArgumentException.class, "An Integer source is not a supported type for toCharBuffer; the method should throw IllegalArgumentException."), new TestCase(new Date(), new Converter(new ConverterOptions()), IllegalArgumentException.class, "A java.util.Date source cannot be converted to a CharBuffer; toCharArray must raise IllegalArgumentException."), new TestCase("test", throwingConverter, RuntimeException.class, "The supplied Converter throws a RuntimeException during conversion; toCharArray should propagate this exception."));
//     }

    /**
     * Verify that an empty CharBuffer yields the constant EMPTY_CHAR_ARRAY.
     */
    @Test
    void toCharArray_EmptyBuffer_ReturnsEmptyConstant() {
        CharBuffer emptyBuffer = CharBuffer.allocate(0);
        char[] result = CharBufferConversions.toCharArray(emptyBuffer, sharedConverter);
        assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, result, "Empty CharBuffer should return the shared EMPTY_CHAR_ARRAY constant");
    }

    /**
     * Verify that a non‑empty CharBuffer is correctly transformed into a char array.
     */
    @Test
    void toCharArray_NonEmptyBuffer_ReturnsCorrectCharArray() {
        char[] source = new char[] { 'a', 'b', 'c', 'd', 'e' };
        CharBuffer buffer = CharBuffer.wrap(source);
        char[] result = CharBufferConversions.toCharArray(buffer, sharedConverter);
        assertNotNull(result, "Resulting char array must not be null");
        assertEquals(source.length, result.length, "Resulting array length must match source length");
        assertArrayEquals(source, result, "Resulting array content must match the buffer's characters");
    }

    /**
     * Verify that a CharBuffer with a non‑zero position returns only the remaining characters.
     */
    @Test
    void toCharArray_BufferWithOffset_ReturnsRemainingCharactersOnly() {
        char[] full = new char[] { 'x', 'y', 'z', 'w' };
        CharBuffer buffer = CharBuffer.wrap(full);
        // read 'x'
        buffer.get();
        // read 'y'
        buffer.get();
        char[] result = CharBufferConversions.toCharArray(buffer, sharedConverter);
        char[] expected = new char[] { 'z', 'w' };
        assertArrayEquals(expected, result, "Method must return only the characters that are remaining in the buffer");
    }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("emptyBufferCases")
//     void toCharArray_EmptyBufferCases(TestCase tc) {
//         if (tc.expected instanceof Class<?> expectedException) {
//             assertThrows(expectedException, () -> CharBufferConversions.toCharArray(tc.from, tc.converter), () -> tc.description);
//         } else {
//             char[] result = CharBufferConversions.toCharArray(tc.from, tc.converter);
//             assertSame(ArrayUtilities.EMPTY_CHAR_ARRAY, result, tc.description);
//         }
//     }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonEmptyBufferCases")
    void toCharArray_NonEmptyBufferCases(TestCase tc) {
        char[] result = CharBufferConversions.toCharArray(tc.from, tc.converter);
        assertArrayEquals((char[]) tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("positionLimitCases")
    void toCharArray_PositionLimitCases(TestCase tc) {
        char[] result = CharBufferConversions.toCharArray(tc.from, tc.converter);
        assertArrayEquals((char[]) tc.expected, result, tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullConverterCases")
    void toCharArray_NullConverterCases(TestCase tc) {
        assertThrows((Class<? extends Throwable>) tc.expected, () -> CharBufferConversions.toCharArray(tc.from, tc.converter), () -> tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedTypeCases")
    void toCharArray_UnsupportedTypeCases(TestCase tc) {
        assertThrows((Class<? extends Throwable>) tc.expected, () -> CharBufferConversions.toCharArray(tc.from, tc.converter), () -> tc.description);
    }
}