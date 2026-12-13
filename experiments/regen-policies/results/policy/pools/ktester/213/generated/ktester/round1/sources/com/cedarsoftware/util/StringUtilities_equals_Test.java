package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;

@ExtendWith(MockitoExtension.class)
class StringUtilities_equals_Test {

    /**
     * Throws a {@link RuntimeException} from {@code length()}.
     */
    private static final class FaultyCharSequenceLength implements CharSequence {

        @Override
        public int length() {
            throw new RuntimeException("faulty length");
        }

        @Override
        public char charAt(int index) {
            return 0;
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return null;
        }

        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * Throws an {@link IndexOutOfBoundsException} from {@code charAt(int)}.
     * Length is reported as 1 so the method reaches the charAt call.
     */
    private static final class FaultyCharSequenceCharAt implements CharSequence {

        @Override
        public int length() {
            return 1;
        }

        @Override
        public char charAt(int index) {
            throw new IndexOutOfBoundsException("faulty charAt");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return null;
        }

        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * Throws an {@link IndexOutOfBoundsException} when {@code charAt} is called
     * with the specified failing index. Length is reported as 2 so the loop
     * iterates twice.
     */
    private static final class FaultyCharSequenceCharAtAtIndex implements CharSequence {

        private final int failAt;

        FaultyCharSequenceCharAtAtIndex(int failAt) {
            this.failAt = failAt;
        }

        @Override
        public int length() {
            return 2;
        }

        @Override
        public char charAt(int index) {
            if (index == failAt) {
                throw new IndexOutOfBoundsException("faulty charAt at " + index);
            }
            return 'x';
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return null;
        }

        @Override
        public String toString() {
            return "";
        }
    }

    /**
     * Throws a {@link RuntimeException} from {@code length()} (and would also
     * throw from {@code charAt} if it were called). Used to verify that the
     * method does not swallow the exception.
     */
    private static final class FaultyCharSequenceLengthAndCharAt implements CharSequence {

        @Override
        public int length() {
            throw new RuntimeException("faulty length & charAt");
        }

        @Override
        public char charAt(int index) {
            throw new RuntimeException("faulty length & charAt");
        }

        @Override
        public CharSequence subSequence(int start, int end) {
            return null;
        }

        @Override
        public String toString() {
            return "";
        }
    }

    private static Stream<Arguments> charSequencePairsWithSameContent() {
        return Stream.of(Arguments.of("abc", new StringBuilder("abc")), Arguments.of(new StringBuilder("xyz"), new StringBuilder("xyz")), Arguments.of("12345", "12345"), Arguments.of(new StringBuilder("same"), "same"), // additional combos from the JSON “Additional Cases”
        Arguments.of("test", new StringBuilder("test")), Arguments.of(new StringBuilder(""), ""), Arguments.of(CharBuffer.wrap("hello"), "hello"), Arguments.of(new StringBuilder("a\u0000b"), "a\u0000b"), Arguments.of(new StringBuilder("ab\uD83D\uDE00c"), "ab\uD83D\uDE00c"));
    }

    private static Stream<Arguments> charSequencePairsWithDifferentContent() {
        return Stream.of(// case‑sensitive mismatch
        Arguments.of("abc", new StringBuilder("abC")), Arguments.of(new StringBuilder("xyz"), "xy"), Arguments.of("12345", "123456"), Arguments.of(new StringBuilder("diff"), new StringBuilder("DIFF")), // additional combos from the JSON “Additional Cases”
        // case diff
        Arguments.of("test", new StringBuilder("tEst")), // length diff
        Arguments.of(new StringBuilder("abc"), "abcd"), // different emoji
        Arguments.of(new StringBuilder("ab\uD83D\uDE00c"), "ab\uD83D\uDE01c"));
    }

    @Test
    void equals_sameReference_returnsTrue() {
        CharSequence cs = "identical";
        assertTrue(StringUtilities.equals(cs, cs));
    }

    @Test
    void equals_bothNull_returnsTrue() {
        assertTrue(StringUtilities.equals(null, null));
    }

    @Test
    void equals_oneNull_returnsFalse() {
        assertFalse(StringUtilities.equals("not null", null));
        assertFalse(StringUtilities.equals(null, "not null"));
    }

    @Test
    void equals_differentLengths_returnsFalse() {
        assertFalse(StringUtilities.equals("short", "longer"));
    }

    @Test
    void equals_bothStringsEqual_returnsTrue() {
        assertTrue(StringUtilities.equals("same", "same"));
    }

    @Test
    void equals_bothStringsNotEqual_returnsFalse() {
        assertFalse(StringUtilities.equals("foo", "bar"));
    }

    @Test
    void equals_stringAndStringBuilderSameContent_returnsTrue() {
        CharSequence cs1 = "builder";
        CharSequence cs2 = new StringBuilder("builder");
        assertTrue(StringUtilities.equals(cs1, cs2));
        assertTrue(StringUtilities.equals(cs2, cs1));
    }

    @Test
    void equals_stringAndStringBuilderDifferentContent_returnsFalse() {
        CharSequence cs1 = "builder";
        CharSequence cs2 = new StringBuilder("different");
        assertFalse(StringUtilities.equals(cs1, cs2));
    }

    @ParameterizedTest
    @MethodSource("charSequencePairsWithSameContent")
    void equals_variousCharSequencesSameContent_returnsTrue(CharSequence cs1, CharSequence cs2) {
        assertTrue(StringUtilities.equals(cs1, cs2));
    }

    @ParameterizedTest
    @MethodSource("charSequencePairsWithDifferentContent")
    void equals_variousCharSequencesDifferentContent_returnsFalse(CharSequence cs1, CharSequence cs2) {
        assertFalse(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_distinctStringInstancesSameContent_returnsTrue() {
        // new String creates distinct objects that are equal by content
        assertTrue(StringUtilities.equals(new String("hello"), new String("hello")));
    }

    @Test
    void equals_stringBuilderMismatchAtLastIndex_returnsFalse() {
        CharSequence cs1 = new StringBuilder("abz");
        CharSequence cs2 = new StringBuilder("abc");
        assertFalse(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_twoEmptyStrings_returnsTrue() {
        assertTrue(StringUtilities.equals("", ""));
    }

    @Test
    void equals_stringBuilderAndEmptyString_returnsTrue() {
        assertTrue(StringUtilities.equals(new StringBuilder(""), ""));
    }

    @Test
    void equals_stringAndCharBufferSameContent_returnsTrue() {
        CharSequence cs1 = CharBuffer.wrap("hello");
        CharSequence cs2 = "hello";
        assertTrue(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_stringAndCharBufferDifferentContent_returnsFalse() {
        CharSequence cs1 = CharBuffer.wrap("hello");
        CharSequence cs2 = "world";
        assertFalse(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_withEmbeddedNullCharacter_returnsTrue() {
        CharSequence cs1 = new StringBuilder("a\u0000b");
        CharSequence cs2 = "a\u0000b";
        assertTrue(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_emojiSurrogatePair_sameContent_returnsTrue() {
        // 😀 is represented by the surrogate pair \uD83D\uDE00
        CharSequence cs1 = new StringBuilder("ab\uD83D\uDE00c");
        CharSequence cs2 = "ab\uD83D\uDE00c";
        assertTrue(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_emojiSurrogatePair_differentEmoji_returnsFalse() {
        // 😀 vs 😁
        CharSequence cs1 = new StringBuilder("ab\uD83D\uDE00c");
        CharSequence cs2 = "ab\uD83D\uDE01c";
        assertFalse(StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyLengthOnFirstArgument_propagatesRuntimeException() {
        CharSequence cs1 = new FaultyCharSequenceLength();
        CharSequence cs2 = "any";
        assertThrows(RuntimeException.class, () -> StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyLengthOnSecondArgument_propagatesRuntimeException() {
        CharSequence cs1 = "any";
        CharSequence cs2 = new FaultyCharSequenceLength();
        assertThrows(RuntimeException.class, () -> StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyCharAtOnFirstArgument_propagatesIndexOutOfBoundsException() {
        // throws on any charAt
        CharSequence cs1 = new FaultyCharSequenceCharAt();
        CharSequence cs2 = "a";
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyCharAtOnSecondArgument_propagatesIndexOutOfBoundsException() {
        CharSequence cs1 = "a";
        // throws on any charAt
        CharSequence cs2 = new FaultyCharSequenceCharAt();
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyCharAtWithMatchingLength_propagatesIndexOutOfBoundsException() {
        // length matches (2) but charAt throws for index 1
        CharSequence cs1 = new FaultyCharSequenceCharAtAtIndex(1);
        CharSequence cs2 = new StringBuilder("ab");
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyCharAtOnSecondWithMatchingLength_propagatesIndexOutOfBoundsException() {
        CharSequence cs1 = new StringBuilder("ab");
        CharSequence cs2 = new FaultyCharSequenceCharAtAtIndex(1);
        assertThrows(IndexOutOfBoundsException.class, () -> StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyLengthAndCharAtOnFirst_propagatesRuntimeException() {
        CharSequence cs1 = new FaultyCharSequenceLengthAndCharAt();
        CharSequence cs2 = "test";
        assertThrows(RuntimeException.class, () -> StringUtilities.equals(cs1, cs2));
    }

    @Test
    void equals_faultyLengthAndCharAtOnSecond_propagatesRuntimeException() {
        CharSequence cs1 = "test";
        CharSequence cs2 = new FaultyCharSequenceLengthAndCharAt();
        assertThrows(RuntimeException.class, () -> StringUtilities.equals(cs1, cs2));
    }
}
