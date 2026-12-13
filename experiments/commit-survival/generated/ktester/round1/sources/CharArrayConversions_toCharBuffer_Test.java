package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toCharBuffer_Test {

    /**
     * The Converter is not used by the implementation of {@code toCharBuffer},
     *  but we provide a mock to satisfy the method signature.
     */
    @Mock
    private Converter mockConverter;

    /**
     * Supplies the arguments for {@link #toCharBuffer_normalCases}.
     */
    private static Stream<Arguments> normalCasesProvider() {
        return Stream.of(// Standard case – "Hello"
        Arguments.of("Standard case: 'Hello'", "Hello".toCharArray(), false), // Empty array
        Arguments.of("Edge case: empty array", "".toCharArray(), false), // Single character
        Arguments.of("Single‑character array", "a".toCharArray(), false), // Full alphanumeric sequence (62 characters)
        Arguments.of("Larger array: alphanumeric sequence", "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789".toCharArray(), false), // Mutability verification
        Arguments.of("Mutable array – modifications should be visible", "mutable".toCharArray(), true), // Unicode surrogate pair (emoji)
        Arguments.of("Unicode surrogate pair (emoji)", // length 2 (high & low surrogate)
        "😀".toCharArray(), false), // Control characters \u0000, \u0001, \u0002
        Arguments.of("Control characters \\u0000 \\u0001 \\u0002", "\u0000\u0001\u0002".toCharArray(), false), // Whitespace characters: space, tab, newline
        Arguments.of("Whitespace characters: space, tab, newline", " \t\n".toCharArray(), false));
    }

    /**
     * Supplies the arguments for {@link #toCharBuffer_exceptionCases}.
     */
    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// Null source
        Arguments.of("Null source should throw NullPointerException", null, NullPointerException.class), // Integer (not a char[])
        Arguments.of("Integer source should throw ClassCastException", 12345, ClassCastException.class), // Boolean (not a char[])
        Arguments.of("Boolean source should throw ClassCastException", true, ClassCastException.class), // String object (not a char[])
        Arguments.of("String source should throw ClassCastException", "Hello", ClassCastException.class), // byte[] array
        Arguments.of("byte[] source should throw ClassCastException", new byte[] { 65, 66, 67 }, ClassCastException.class), // Two‑dimensional char array
        Arguments.of("char[][] source should throw ClassCastException", new char[][] { { 'a', 'b' }, { 'c', 'd' } }, ClassCastException.class));
    }

    /**
     * Verify that a valid {@code char[]} is wrapped correctly in a {@link CharBuffer}.
     * The returned buffer should contain the same characters and be backed by the original array.
     */
    @Test
    void toCharBuffer_withValidCharArray_returnsWrappedCharBuffer() {
        // GIVEN
        char[] source = new char[] { 'a', 'b', 'c', 'd' };
        // WHEN
        CharBuffer result = CharArrayConversions.toCharBuffer(source, mockConverter);
        // THEN
        assertNotNull(result, "Resulting CharBuffer must not be null");
        assertEquals(source.length, result.remaining(), "CharBuffer should have the same number of remaining characters as the source array");
        // Verify the content matches
        for (int i = 0; i < source.length; i++) {
            assertEquals(source[i], result.get(i), "Character at position " + i + " should match the source array");
        }
        // Verify that the buffer is backed by the original array (modifying the array changes the buffer)
        source[1] = 'z';
        assertEquals('z', result.get(1), "CharBuffer must reflect changes made to the backing array");
    }

    /**
     * Verify that passing an object that is not a {@code char[]} results in a {@link ClassCastException}.
     */
    @Test
    void toCharBuffer_withInvalidObject_throwsClassCastException() {
        // GIVEN
        Object notACharArray = new int[] { 1, 2, 3 };
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toCharBuffer(notACharArray, mockConverter), "Calling toCharBuffer with a non‑char[] argument should throw ClassCastException");
    }

    /**
     * Verify that a {@code null} argument for {@code from} results in a {@link NullPointerException}.
     * The implementation performs an unchecked cast, which triggers NPE when the reference is null.
     */
    @Test
    void toCharBuffer_withNullFrom_throwsNullPointerException() {
        // GIVEN
        Object nullObject = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toCharBuffer(nullObject, mockConverter), "Calling toCharBuffer with a null source should throw NullPointerException");
    }

    /**
     * Parameterised test covering the normal scenarios described in the
     * JSON group {@code toCharBuffer_NormalCases}.
     *
     * Each argument supplies:
     * <ul>
     *   <li>a description (for readability in test reports),</li>
     *   <li>a {@code char[]} source array,</li>
     *   <li>a flag indicating whether the test should verify mutability
     *       (i.e., that changes to the original array are reflected in the buffer).</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("normalCasesProvider")
    void toCharBuffer_normalCases(String description, char[] source, boolean verifyMutability) {
        // WHEN
        CharBuffer buffer = CharArrayConversions.toCharBuffer(source, mockConverter);
        // THEN – basic properties
        assertNotNull(buffer, "Resulting CharBuffer must not be null");
        assertEquals(source.length, buffer.remaining(), "CharBuffer.remaining() must equal the length of the source array");
        // THEN – content equality
        for (int i = 0; i < source.length; i++) {
            assertEquals(source[i], buffer.get(i), "Character at position " + i + " should match the source array");
        }
        // THEN – mutability check (if requested)
        if (verifyMutability && source.length > 0) {
            char original = source[0];
            // simple mutation
            source[0] = (char) (original + 1);
            assertEquals(source[0], buffer.get(0), "CharBuffer must reflect modifications made to the backing array");
        }
    }

    /**
     * Parameterised test covering the exception scenarios described in the
     * JSON groups {@code toCharBuffer_ExceptionCases} and
     * {@code toCharBuffer_AdditionalExceptionCases}.
     *
     * Each argument supplies a description and the object to be passed as
     * the {@code from} parameter.  The expected exception class is also
     * supplied.
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("exceptionCasesProvider")
    void toCharBuffer_exceptionCases(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> CharArrayConversions.toCharBuffer(from, mockConverter), description);
    }
}
