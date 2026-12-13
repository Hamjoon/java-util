package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_CHAR_ARRAY;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class StringConversions_toCharArray_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    @Test
    void toCharArray_WithEmptyString_ReturnsEmptyCharArray() {
        // GIVEN
        String empty = "";
        // WHEN
        char[] result = StringConversions.toCharArray(empty, mockConverter);
        // THEN
        assertSame(EMPTY_CHAR_ARRAY, result, "An empty input string should return the shared EMPTY_CHAR_ARRAY constant");
    }

    @Test
    void toCharArray_WithNonEmptyString_ReturnsCorrespondingCharArray() {
        // GIVEN
        String source = "Hello";
        // WHEN
        char[] result = StringConversions.toCharArray(source, mockConverter);
        // THEN
        assertArrayEquals(source.toCharArray(), result, "The returned char array must match the characters of the source string");
    }

    @Test
    void toCharArray_WithNonStringObject_UsesToStringResult() {
        // GIVEN
        Integer number = 12345;
        // "12345"
        String expected = number.toString();
        // WHEN
        char[] result = StringConversions.toCharArray(number, mockConverter);
        // THEN
        assertArrayEquals(expected.toCharArray(), result, "The method should convert the object's toString() result to a char array");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - empty string handling
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_EmptyString_ReturnsSharedEmptyArray() {
        // GIVEN
        String empty = "";
        // WHEN
        char[] result = StringConversions.toCharArray(empty, mockConverter);
        // THEN
        assertSame(EMPTY_CHAR_ARRAY, result, "An empty input string should return the shared EMPTY_CHAR_ARRAY constant");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - typical non‑empty string
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_TypicalNonEmptyString_ReturnsCorrespondingArray() {
        // GIVEN
        String source = "Hello";
        // WHEN
        char[] result = StringConversions.toCharArray(source, mockConverter);
        // THEN
        assertArrayEquals(source.toCharArray(), result, "The returned char array must match the characters of the source string");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - whitespace string
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_WhitespaceString_PreservesAllWhitespaceCharacters() {
        // GIVEN
        String whitespace = " \t\n";
        // WHEN
        char[] result = StringConversions.toCharArray(whitespace, mockConverter);
        // THEN
        assertArrayEquals(whitespace.toCharArray(), result, "Whitespace characters must be preserved in the resulting char array");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - Unicode / surrogate pair handling
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_UnicodeEmoji_ReturnsSurrogatePairArray() {
        // GIVEN
        // U+1F600, represented by a surrogate pair in UTF‑16
        String emoji = "😀";
        // WHEN
        char[] result = StringConversions.toCharArray(emoji, mockConverter);
        // THEN
        assertEquals(2, result.length, "Emoji should be represented by two UTF‑16 code units");
        assertArrayEquals(emoji.toCharArray(), result, "The char array must contain the exact surrogate pair characters");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - null source object
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_NullSource_ThrowsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toCharArray(nullObj, mockConverter), "Calling toCharArray with a null source should throw NullPointerException");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - custom object with overridden toString
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_CustomObjectToString_UsesReturnedString() {
        // GIVEN
        Object custom = new Object() {

            @Override
            public String toString() {
                return "Custom123";
            }
        };
        // WHEN
        char[] result = StringConversions.toCharArray(custom, mockConverter);
        // THEN
        assertArrayEquals("Custom123".toCharArray(), result, "The method must use the overridden toString() value, not the default Object string");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - array instance is a copy
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_TwoCallsWithSameSource_ReturnDistinctArrays() {
        // GIVEN
        String source = "copy";
        // WHEN
        char[] first = StringConversions.toCharArray(source, mockConverter);
        char[] second = StringConversions.toCharArray(source, mockConverter);
        // THEN
        assertArrayEquals(source.toCharArray(), first, "First call should produce correct content");
        assertArrayEquals(source.toCharArray(), second, "Second call should produce correct content");
        assertNotSame(first, second, "Each invocation must return a new char[] instance (no shared mutable state)");
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - toString throws RuntimeException
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_ToStringThrowsRuntimeException_PropagatesException() {
        // GIVEN
        Object bad = new Object() {

            @Override
            public String toString() {
                throw new RuntimeException("boom");
            }
        };
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.toCharArray(bad, mockConverter), "Exceptions from the source object's toString() must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------
     * Group: toCharArray - toString returns null
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_ToStringReturnsNull_ThrowsNullPointerException() {
        // GIVEN
        Object nullString = new Object() {

            @Override
            public String toString() {
                return null;
            }
        };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> StringConversions.toCharArray(nullString, mockConverter), "If toString() returns null, a NullPointerException should be thrown");
    }

    /* --------------------------------------------------------------
     * Additional sanity check: non‑String object (already covered in original)
     * -------------------------------------------------------------- */
    @Test
    void toCharArray_NonStringObject_UsesToStringResult() {
        // GIVEN
        Integer number = 12345;
        // "12345"
        String expected = number.toString();
        // WHEN
        char[] result = StringConversions.toCharArray(number, mockConverter);
        // THEN
        assertArrayEquals(expected.toCharArray(), result, "The method should convert the object's toString() result to a char array");
    }
}
