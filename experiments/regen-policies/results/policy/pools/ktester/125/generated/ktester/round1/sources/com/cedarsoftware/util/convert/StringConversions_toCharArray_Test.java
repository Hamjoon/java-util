package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_CHAR_ARRAY;

class StringConversions_toCharArray_Test {

    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
    }

    /**
     * Supplies objects whose {@code toString()} method throws an exception.
     */
    private static Stream<Arguments> exceptionThrowingSources() {
        Object illegalArgObj = new Object() {

            @Override
            public String toString() {
                throw new IllegalArgumentException("bad toString");
            }
        };
        Object nullPointerObj = new Object() {

            @Override
            public String toString() {
                throw new NullPointerException("null inside toString");
            }
        };
        return Stream.of(Arguments.of("toString throws IllegalArgumentException", illegalArgObj, IllegalArgumentException.class), Arguments.of("toString throws NullPointerException", nullPointerObj, NullPointerException.class));
    }

    @Test
    void toCharArray_withEmptyString_returnsEmptyArray() {
        Object input = "";
        char[] result = StringConversions.toCharArray(input, converter);
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Empty string should produce an empty char array");
    }

    @Test
    void toCharArray_withNonEmptyString_returnsCorrectCharArray() {
        Object input = "hello";
        char[] expected = new char[] { 'h', 'e', 'l', 'l', 'o' };
        char[] result = StringConversions.toCharArray(input, converter);
        assertArrayEquals(expected, result, "Char array should match the characters of the input string");
    }

    @Test
    void toCharArray_withObjectHavingEmptyToString_returnsEmptyArray() {
        Object input = new Object() {

            @Override
            public String toString() {
                return "";
            }
        };
        char[] result = StringConversions.toCharArray(input, converter);
        assertNotNull(result);
        assertEquals(0, result.length);
    }

    @Test
    void toCharArray_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toCharArray(null, converter), "Passing null as the source object should throw NPE");
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - empty string handling
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_emptyString_returnsSharedEmptyArray() {
        // Input string is empty, converter is null (method does not use it)
        Object input = "";
        char[] result = StringConversions.toCharArray(input, null);
        assertNotNull(result, "Result should never be null");
        assertSame(EMPTY_CHAR_ARRAY, result, "Method should return the shared EMPTY_CHAR_ARRAY instance for empty input");
        assertEquals(0, result.length, "Empty string should produce an empty char array");
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - typical string
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_typicalString_returnsCorrectCharArray() {
        Object input = "Hello, World!";
        char[] expected = "Hello, World!".toCharArray();
        char[] result = StringConversions.toCharArray(input, null);
        assertArrayEquals(expected, result, "Char array should contain each character of the input string in order");
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - whitespace string
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_whitespaceString_preservesAllWhitespace() {
        // The string contains spaces, a tab and a newline – none of these are considered empty.
        Object input = "   \t\n";
        char[] expected = "   \t\n".toCharArray();
        char[] result = StringConversions.toCharArray(input, null);
        assertArrayEquals(expected, result, "Whitespace characters must be preserved in the resulting char array");
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - numeric object
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_numericObject_usesToStringRepresentation() {
        Object input = Integer.valueOf(12345);
        char[] expected = "12345".toCharArray();
        char[] result = StringConversions.toCharArray(input, null);
        assertArrayEquals(expected, result, "Numeric object's toString() representation should be converted to a char array");
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - custom object with null toString
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_customObjectNullToString_returnsEmptyArray() {
        Object input = new Object() {

            @Override
            public String toString() {
                // simulate a badly implemented toString()
                return null;
            }
        };
        char[] result = StringConversions.toCharArray(input, null);
        assertNotNull(result, "Result should never be null even when toString() returns null");
        assertSame(EMPTY_CHAR_ARRAY, result, "When toString() returns null, method should treat it as empty and return EMPTY_CHAR_ARRAY");
        assertEquals(0, result.length);
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - null source object
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> StringConversions.toCharArray(null, null), "Passing null as the source object should throw NPE when invoking toString()");
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - non-null converter ignored
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_nonNullConverter_isIgnored() {
        // Create a mock Converter – the method does not use it.
        Converter mockConverter = Mockito.mock(Converter.class);
        Object input = "ConverterTest";
        char[] expected = "ConverterTest".toCharArray();
        char[] result = StringConversions.toCharArray(input, mockConverter);
        assertArrayEquals(expected, result, "The provided Converter should have no effect on the conversion result");
        // Verify that the mock was never interacted with.
        Mockito.verifyNoInteractions(mockConverter);
    }

    /* --------------------------------------------------------------
     *  Group: toCharArray - toString throws exception
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exceptionThrowingSources")
    void toCharArray_toStringThrowsException(String description, Object input, Class<? extends Throwable> expectedException) {
        // The converter argument is irrelevant for these cases.
        assertThrows(expectedException, () -> StringConversions.toCharArray(input, null), description);
    }
}