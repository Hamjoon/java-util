package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_CHAR_ARRAY;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharArray_Test {

    @Mock
    Converter // Converter is not used by the method, but a mock satisfies the signature.
    converter;

    private static Stream<Arguments> emptyStringProvider() {
        // Case 1: literal empty string
        Object case1 = "";
        // Case 2: custom object whose toString() returns empty string
        Object case2 = new Object() {

            @Override
            public String toString() {
                return "";
            }
        };
        char[] empty = new char[0];
        return Stream.of(Arguments.of(case1, empty), Arguments.of(case2, empty));
    }

    private static Stream<Arguments> nonEmptyStringProvider() {
        return Stream.of(Arguments.of("abc", new char[] { 'a', 'b', 'c' }), Arguments.of(" a b ", new char[] { ' ', 'a', ' ', 'b', ' ' }));
    }

    private static Stream<Arguments> nonStringObjectProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(123), new char[] { '1', '2', '3' }), Arguments.of(Boolean.TRUE, new char[] { 't', 'r', 'u', 'e' }), Arguments.of(new StringBuilder("xyz"), new char[] { 'x', 'y', 'z' }));
    }

    @Test
    void toCharArray_nonEmptyString_returnsCorrespondingCharArray() {
        // given
        Object from = "abc";
        // when
        char[] result = StringConversions.toCharArray(from, converter);
        // then
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, result);
    }

    @Test
    void toCharArray_emptyString_returnsEmptyCharArrayConstant() {
        // given
        Object from = "";
        // when
        char[] result = StringConversions.toCharArray(from, converter);
        // then
        // The implementation returns the shared EMPTY_CHAR_ARRAY constant.
        assertSame(EMPTY_CHAR_ARRAY, result);
        assertArrayEquals(new char[0], result);
    }

    @Test
    void toCharArray_whitespaceString_returnsCharArrayContainingWhitespace() {
        // given
        Object from = " ";
        // when
        char[] result = StringConversions.toCharArray(from, converter);
        // then
        assertArrayEquals(new char[] { ' ' }, result);
    }

    @Test
    void toCharArray_nullInput_throwsNullPointerException() {
        // given
        Object from = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toCharArray(from, converter));
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("emptyStringProvider")
    void toCharArray_emptyStringHandling(Object from, char[] expected) {
        // when
        char[] result = StringConversions.toCharArray(from, null);
        // then
        // The implementation returns the shared EMPTY_CHAR_ARRAY constant.
        assertSame(EMPTY_CHAR_ARRAY, result, "Should return the shared EMPTY_CHAR_ARRAY instance");
        assertArrayEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from=\"{0}\"")
    @MethodSource("nonEmptyStringProvider")
    void toCharArray_nonEmptyStringHandling(String from, char[] expected) {
        char[] result = StringConversions.toCharArray(from, null);
        assertArrayEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_nullObject_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toCharArray(null, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_nullToString_returnsEmptyCharArray() {
        Object from = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        char[] result = StringConversions.toCharArray(from, null);
        assertSame(EMPTY_CHAR_ARRAY, result);
        assertArrayEquals(new char[0], result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0}")
    @MethodSource("nonStringObjectProvider")
    void toCharArray_nonStringObjectHandling(Object from, char[] expected) {
        char[] result = StringConversions.toCharArray(from, null);
        assertArrayEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_converterArgumentIgnored() {
        // Use the injected mock (non‑null) to verify the converter argument is ignored.
        Converter nonNullConverter = converter;
        char[] result = StringConversions.toCharArray("abc", nonNullConverter);
        assertArrayEquals(new char[] { 'a', 'b', 'c' }, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_unicodeSurrogatePair_returnsTwoChars() {
        // "\uD83D\uDE00" is the 😀 emoji represented as a surrogate pair.
        String from = "\uD83D\uDE00";
        char[] result = StringConversions.toCharArray(from, null);
        assertArrayEquals(new char[] { '\uD83D', '\uDE00' }, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_whitespaceOnlyString() {
        String from = "   ";
        char[] result = StringConversions.toCharArray(from, null);
        assertArrayEquals(new char[] { ' ', ' ', ' ' }, result);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_largeStringHandling() {
        // 1000 'a' characters.
        String from = "a".repeat(1000);
        char[] result = StringConversions.toCharArray(from, null);
        assertEquals(1000, result.length, "Result length must match input length");
        for (char c : result) {
            assertEquals('a', c);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_resultArrayIndependence() {
        String from = "dup";
        char[] first = StringConversions.toCharArray(from, null);
        char[] second = StringConversions.toCharArray(from, null);
        assertNotSame(first, second, "Each call must return a distinct char[] instance");
        // Mutate one array and verify the other is unchanged.
        first[0] = 'X';
        assertEquals('d', second[0], "Second array should remain unaffected by changes to the first");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_toStringThrowsNullPointerException() {
        Object from = new Object() {

            @Override
            public String toString() {
                throw new NullPointerException("toString NPE");
            }
        };
        NullPointerException ex = assertThrows(NullPointerException.class, () -> StringConversions.toCharArray(from, null));
        assertEquals("toString NPE", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_toStringThrowsIllegalArgumentException() {
        Object from = new Object() {

            @Override
            public String toString() {
                throw new IllegalArgumentException("invalid");
            }
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toCharArray(from, null));
        assertEquals("invalid", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void toCharArray_toStringThrowsCustomRuntimeException() {
        Object from = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toCharArray(from, null));
        assertEquals("boom", ex.getMessage());
    }
}
