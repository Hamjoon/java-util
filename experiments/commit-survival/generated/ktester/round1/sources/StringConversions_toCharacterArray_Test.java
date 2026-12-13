package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharacterArray_Test {

    @Mock
    private Converter // not used by the method but required by the signature
    mockConverter;

    /**
     * Simple wrapper around a {@link String}.
     */
    private static final class MyCharSequence implements CharSequence {

        private final String data;

        MyCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * A {@link CharSequence} whose length changes after {@code length()} is called.
     * This simulates a concurrent‑modification scenario that should trigger
     * {@link IndexOutOfBoundsException} when {@code charAt} is invoked with an
     * index that is no longer valid.
     */
    private static final class FlakyCharSequence implements CharSequence {

        private String data;

        FlakyCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            // report the original length
            int len = data.length();
            // mutate the underlying data after length() has been observed
            if (len > 1) {
                // shrink to length 1
                data = data.substring(0, 1);
            }
            return len;
        }

        @Override
        public char charAt(int index) {
            return data.charAt(index);
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

    /**
     * A {@link CharSequence} that deliberately throws an {@link IllegalStateException}
     * from {@code charAt}.  The test verifies that the exception propagates unchanged.
     */
    private static final class ExceptionCharSequence implements CharSequence {

        private final String data;

        ExceptionCharSequence(String data) {
            this.data = data;
        }

        @Override
        public int length() {
            return data.length();
        }

        @Override
        public char charAt(int index) {
            throw new IllegalStateException("forced exception");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return data.subSequence(start, end);
        }

        @Override
        public String toString() {
            return data;
        }
    }

//     private static Stream<ArgumentsHolder> validCharSequenceProvider() {
//         return Stream.of(// Empty String
//         Arguments.of("", new Character[0]), // Simple String
//         Arguments.of("abc", new Character[] { 'a', 'b', 'c' }), // StringBuilder (implements CharSequence)
//         Arguments.of(new StringBuilder("XYZ"), new Character[] { 'X', 'Y', 'Z' }), // CharBuffer.wrap(...)
//         Arguments.of(CharBuffer.wrap("12345"), new Character[] { '1', '2', '3', '4', '5' }), // Custom MyCharSequence containing a surrogate pair (two UTF‑16 code units)
//         Arguments.of(new MyCharSequence("\uD83D\uDE00"), new Character[] { '\uD83D', '\uDE00' }), // Large input (1000 'a's) – expected array will be verified differently
//         Arguments.of("a".repeat(1000), null));
//     }

    @Test
    void toCharacterArray_WithString_ReturnsCorrectArray() {
        // given
        String source = "Hello";
        // when
        Character[] result = StringConversions.toCharacterArray(source, mockConverter);
        // then
        Character[] expected = new Character[] { 'H', 'e', 'l', 'l', 'o' };
        assertArrayEquals(expected, result);
    }

    @Test
    void toCharacterArray_WithStringBuilder_ReturnsCorrectArray() {
        // given
        StringBuilder source = new StringBuilder("World");
        // when
        Character[] result = StringConversions.toCharacterArray(source, mockConverter);
        // then
        Character[] expected = new Character[] { 'W', 'o', 'r', 'l', 'd' };
        assertArrayEquals(expected, result);
    }

    @Test
    void toCharacterArray_WithEmptyString_ReturnsEmptyArray() {
        // given
        String source = "";
        // when
        Character[] result = StringConversions.toCharacterArray(source, mockConverter);
        // then
        assertEquals(0, result.length);
    }

    @Test
    void toCharacterArray_WithNull_ThrowsNullPointerException() {
        // given
        Object source = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toCharacterArray(source, mockConverter));
    }

    @ParameterizedTest(name = "{index}: convert {0}")
    @MethodSource("validCharSequenceProvider")
    void toCharacterArray_ValidCharSequences_ReturnsExpectedArray(Object source, Character[] expected) {
        // when
        Character[] result = StringConversions.toCharacterArray(source, mockConverter);
        // then
        if (expected != null) {
            // direct comparison for the small cases
            assertArrayEquals(expected, result);
        } else {
            // large case: verify length and content without allocating a 1000‑element literal
            assertEquals(1000, result.length, "Result length should be 1000");
            for (Character c : result) {
                assertEquals('a', c);
            }
        }
    }

    @Test
    void toCharacterArray_WithNonCharSequence_ThrowsClassCastException() {
        // given: an Integer is not a CharSequence
        Object source = Integer.valueOf(123);
        // when / then
        assertThrows(ClassCastException.class, () -> StringConversions.toCharacterArray(source, mockConverter));
    }

    @Test
    void toCharacterArray_WithFlakyCharSequence_ThrowsIndexOutOfBoundsException() {
        // given
        CharSequence source = new FlakyCharSequence("ab");
        // when / then
        assertThrows(IndexOutOfBoundsException.class, () -> StringConversions.toCharacterArray(source, mockConverter));
    }

    @Test
    void toCharacterArray_WithExceptionCharSequence_PropagatesException() {
        // given
        CharSequence source = new ExceptionCharSequence("xyz");
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> StringConversions.toCharacterArray(source, mockConverter));
        assertEquals("forced exception", ex.getMessage());
    }
}