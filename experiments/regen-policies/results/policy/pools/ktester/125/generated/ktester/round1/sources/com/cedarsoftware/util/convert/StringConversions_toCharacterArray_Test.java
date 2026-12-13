package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.CharBuffer;
import java.util.stream.Stream;

class StringConversions_toCharacterArray_Test {

    private Converter converter;

    /**
     * Minimal dummy Converter – used only to verify that the method truly ignores it.
     */
//     private static class DummyConverter extends Converter {

        DummyConverter() {
//             super(new ConverterOptions());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // The method under test does not use the Converter, so we can safely use null.
        converter = null;
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> normalConversionsProvider() {
        return Stream.of(// plain String
        Arguments.of("Plain java.lang.String", "hello", null, toCharArray("hello")), // StringBuilder
        Arguments.of("StringBuilder implementation", new StringBuilder("abc"), null, toCharArray("abc")), // CharBuffer
        Arguments.of("CharBuffer implementation", CharBuffer.wrap("XYZ"), null, toCharArray("XYZ")), // Emoji (single surrogate pair)
        Arguments.of("Single emoji surrogate pair", "😀", null, new Character[] { '\uD83D', '\uDE00' }), // Combining diacritic (e + acute)
        Arguments.of("Base character + combining diacritic", "e\u0301", null, toCharArray("e\u0301")), // Null character
        Arguments.of("String containing a single null character", "\u0000", null, new Character[] { '\u0000' }), // Non‑null Converter (method ignores it) – we pass null because the implementation does not depend on the instance.
        Arguments.of("Non‑null Converter supplied", new StringBuilder("test"), null, toCharArray("test")), // Sub‑sequence of a String
        Arguments.of("Sub‑sequence of a String", "hello".subSequence(1, 4), null, toCharArray("ell")), // StringBuffer
        Arguments.of("StringBuffer implementation", new StringBuffer("buf"), null, toCharArray("buf")), // CharBuffer with embedded null character
        Arguments.of("CharBuffer with embedded null character", CharBuffer.wrap("a\u0000b"), null, toCharArray("a\u0000b")), // Two consecutive emojis (four surrogate chars)
        Arguments.of("Two consecutive emojis", "😀😁", null, new Character[] { '\uD83D', '\uDE00', '\uD83D', '\uDE01' }));
    }

    private static Stream<Arguments> exceptionCasesProvider() {
        return Stream.of(// ClassCastException – not a CharSequence
        Arguments.of("Non‑CharSequence input (Integer)", 12345, ClassCastException.class), // NegativeArraySizeException – length < 0
        Arguments.of("CharSequence reporting negative length", new CharSequence() {

            @Override
            public int length() {
                return -1;
            }

            @Override
            public char charAt(int i) {
                return 0;
            }

            @Override
            public CharSequence subSequence(int s, int e) {
                return null;
            }

            @Override
            public String toString() {
                return "";
            }
        }, NegativeArraySizeException.class), // IndexOutOfBoundsException – charAt throws for valid index
        Arguments.of("CharSequence throws IndexOutOfBoundsException from charAt", new CharSequence() {

            @Override
            public int length() {
                return 5;
            }

            @Override
            public char charAt(int i) {
                if (i >= 3)
                    throw new IndexOutOfBoundsException();
                return (char) ('a' + i);
            }

            @Override
            public CharSequence subSequence(int s, int e) {
                return null;
            }

            @Override
            public String toString() {
                return "abc";
            }
        }, IndexOutOfBoundsException.class), // IllegalArgumentException – charAt throws for valid index
        Arguments.of("CharSequence throws IllegalArgumentException from charAt", new CharSequence() {

            @Override
            public int length() {
                return 2;
            }

            @Override
            public char charAt(int i) {
                if (i == 1)
                    throw new IllegalArgumentException("bad index");
                return (char) ('a' + i);
            }

            @Override
            public CharSequence subSequence(int s, int e) {
                return null;
            }

            @Override
            public String toString() {
                return "ab";
            }
        }, IllegalArgumentException.class));
    }

    /**
     * Convenience method to turn a {@code String} into a {@code Character[]}
     */
    private static Character[] toCharArray(String s) {
        Character[] arr = new Character[s.length()];
        for (int i = 0; i < s.length(); i++) {
            arr[i] = s.charAt(i);
        }
        return arr;
    }

    @Test
    void toCharacterArray_fromString_returnsCorrectArray() {
        String source = "Hello";
        Character[] result = StringConversions.toCharacterArray(source, converter);
        assertNotNull(result, "Result should not be null");
        assertEquals(source.length(), result.length, "Array length must match source length");
        for (int i = 0; i < source.length(); i++) {
            assertEquals(source.charAt(i), result[i].charValue(), "Character at index " + i + " should match");
        }
    }

    @Test
    void toCharacterArray_fromStringBuilder_returnsCorrectArray() {
        StringBuilder sb = new StringBuilder("World");
        Character[] result = StringConversions.toCharacterArray(sb, converter);
        assertNotNull(result);
        assertEquals(sb.length(), result.length);
        for (int i = 0; i < sb.length(); i++) {
            assertEquals(sb.charAt(i), result[i].charValue(), "Character at index " + i + " should match");
        }
    }

    @Test
    void toCharacterArray_fromEmptyString_returnsEmptyArray() {
        String empty = "";
        Character[] result = StringConversions.toCharacterArray(empty, converter);
        assertNotNull(result);
        assertEquals(0, result.length, "Empty source should produce an empty array");
    }

    @Test
    void toCharacterArray_nullSource_throwsNullPointerException() {
        Object nullSource = null;
        assertThrows(NullPointerException.class, () -> StringConversions.toCharacterArray(nullSource, converter), "Passing null should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("normalConversionsProvider")
    void toCharacterArray_normalConversions(String description, Object from, Converter conv, Character[] expected) {
        Character[] actual = StringConversions.toCharacterArray(from, conv);
        assertArrayEquals(expected, actual, () -> "Failed for case: " + description);
    }

    @Test
    void toCharacterArray_customAnonymousCharSequence_returnsCorrectArray() {
        CharSequence cs = new CharSequence() {

            @Override
            public int length() {
                return 3;
            }

            @Override
            public char charAt(int i) {
                return (char) ('a' + i);
            }

            @Override
            public CharSequence subSequence(int start, int end) {
                return null;
            }

            @Override
            public String toString() {
                return "abc";
            }
        };
        Character[] expected = toCharArray("abc");
        Character[] actual = StringConversions.toCharacterArray(cs, null);
        assertArrayEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionCasesProvider")
    void toCharacterArray_exceptions(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> StringConversions.toCharacterArray(from, null), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }

    @Disabled("Running this test would allocate ~2 GB of memory and likely OOM the JVM.")
    @Test
    void toCharacterArray_veryLargeLength_throwsOutOfMemoryError() {
        CharSequence cs = new CharSequence() {

            @Override
            public int length() {
                return Integer.MAX_VALUE;
            }

            @Override
            public char charAt(int i) {
                return 'a';
            }

            @Override
            public CharSequence subSequence(int s, int e) {
                return null;
            }

            @Override
            public String toString() {
                return "";
            }
        };
        assertThrows(OutOfMemoryError.class, () -> StringConversions.toCharacterArray(cs, null));
    }
}