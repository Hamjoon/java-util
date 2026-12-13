package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toCharArray_Test {

    @Mock
    private Converter // not used by the method but required by signature
    mockConverter;

    /**
     * Container for a single test case definition.
     */
    private static final class TestCase {

        final char[] from;

        // char[] for normal result, Class<? extends Throwable> for exception
        final Object expected;

        final String description;

        // true when we need to assert that the returned array is a copy
        final boolean expectDifferentReference;

        // true for the “copy‑independence after source mutation” case
        final boolean mutateSourceAfterCall;

        TestCase(char[] from, Object expected, String description, boolean expectDifferentReference, boolean mutateSourceAfterCall) {
            this.from = from;
            this.expected = expected;
            this.description = description;
            this.expectDifferentReference = expectDifferentReference;
            this.mutateSourceAfterCall = mutateSourceAfterCall;
        }
    }

    private static Stream<TestCase> toCharArrayGroupProvider() {
        return Stream.of(// Normal case – non‑null char[]
        new TestCase(new char[] { 'a', 'b', 'c' }, new char[] { 'a', 'b', 'c' }, "Normal case: a non‑null char[] is provided. The method should return a new char[] containing the same characters.", true, false), // Verify that the returned array is a copy (different reference)
        new TestCase(new char[] { 'x', 'y' }, new char[] { 'x', 'y' }, "Verify that the returned array is a copy, not the original reference.", true, false), // Empty array edge case
        new TestCase(new char[] {}, new char[] {}, "Edge case: an empty char[] should be handled correctly and result in an empty array.", true, false), // Null source – should throw NPE
        new TestCase(null, NullPointerException.class, "Null source: casting null to char[] yields null, and accessing length triggers a NullPointerException.", false, false), // Invalid type – should throw CCE
        new TestCase(// Using an int[] disguised as Object; the cast inside the method will fail
        // We cannot store int[] in a char[] field, so we pass via Object directly in the test
        // The helper will treat this as a char[] reference, but we will invoke the method with the raw Object
        // To keep the provider simple, we set `from` to null and handle the cast inside the test body.
        null, ClassCastException.class, "Invalid type: passing an object that is not a char[] should cause a ClassCastException during the cast.", false, false), // Converter argument supplied (mock is used)
        new TestCase(new char[] { 'p', 'q' }, new char[] { 'p', 'q' }, "Converter argument is supplied (even though the method does not use it). The method should still return a correct copy.", true, false));
    }

    private static Stream<TestCase> toCharArrayAdditionalGroupProvider() {
        return Stream.of(// Single‑element array
        new TestCase(new char[] { 'z' }, new char[] { 'z' }, "Single‑element array: verifies that a one‑character char[] is copied correctly and the content matches.", true, false), // Unicode characters (including surrogate halves)
        new TestCase(// ©, €, high surrogate, low surrogate
        new char[] { '©', '€', '\uD83D', '\uDE00' }, new char[] { '©', '€', '\uD83D', '\uDE00' }, "Unicode characters: checks that characters outside the basic ASCII range (including surrogate halves) are preserved in the copy.", true, false), // Array containing the null character and whitespace
        new TestCase(new char[] { '\u0000', 'a', ' ' }, new char[] { '\u0000', 'a', ' ' }, "Array containing the null character (\\u0000) and whitespace: ensures that special control characters are not lost or altered.", true, false), // Large array (1000 'a' characters)
        new TestCase(generateRepeatedCharArray('a', 1000), generateRepeatedCharArray('a', 1000), "Large array (1000 elements) to ensure the method correctly copies a sizable char[] without truncation or memory errors.", true, false), // Copy‑independence after source mutation
        new TestCase(new char[] { 'm', 'n' }, new char[] { 'm', 'n' }, "Copy‑independence after source mutation: after calling toCharArray, the original array is altered (first element changed to 'x'). The returned array must remain ['m','n'], confirming a deep copy.", true, true));
    }

    /**
     * Utility method to generate a char array filled with the same character.
     */
    private static char[] generateRepeatedCharArray(char ch, int count) {
        char[] arr = new char[count];
        for (int i = 0; i < count; i++) {
            arr[i] = ch;
        }
        return arr;
    }

    @Test
    void toCharArray_returnsCopyOfInputArray() {
        char[] source = new char[] { 'a', 'b', 'c' };
        char[] result = CharArrayConversions.toCharArray(source, mockConverter);
        // Verify that a new array instance is returned
        assertNotSame(source, result, "Result should be a different array instance");
        // Verify that contents are equal
        assertArrayEquals(source, result, "Result array should contain the same characters");
        // Mutate source and ensure result does not change
        source[0] = 'z';
        assertEquals('a', result[0], "Result array should not reflect changes to the source");
    }

    @Test
    void toCharArray_handlesEmptyArray() {
        char[] empty = new char[0];
        char[] result = CharArrayConversions.toCharArray(empty, mockConverter);
        assertNotSame(empty, result, "Result should be a different array instance even for empty array");
        assertArrayEquals(empty, result, "Result array should be empty");
    }

    @Test
    void toCharArray_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toCharArray(null, mockConverter), "Passing null should result in NullPointerException");
    }

    @Test
    void toCharArray_invalidType_throwsClassCastException() {
        Object notACharArray = new int[] { 1, 2, 3 };
        assertThrows(ClassCastException.class, () -> CharArrayConversions.toCharArray(notACharArray, mockConverter), "Passing an object that is not a char[] should throw ClassCastException");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the primary “toCharArray” group
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("toCharArrayGroupProvider")
    void toCharArray_group(TestCase tc) {
        // -----------------------------------------------------------------
        // 1️⃣  Cases that expect an exception (null input or wrong type)
        // -----------------------------------------------------------------
        if (tc.expected instanceof Class) {
            Class<? extends Throwable> ex = (Class<? extends Throwable>) tc.expected;
            assertThrows(ex, () -> CharArrayConversions.toCharArray(tc.from, mockConverter), tc.description);
            return;
        }
        // --------------------------------------------------------------
        // 2️⃣  Normal execution – method should return a copy of the array
        // --------------------------------------------------------------
        char[] result = CharArrayConversions.toCharArray(tc.from, mockConverter);
        // Verify content equality
        assertArrayEquals((char[]) tc.expected, result, "Content of the returned array does not match expected value. " + tc.description);
        // Verify that a *different* array instance is returned when required
        if (tc.expectDifferentReference) {
            assertNotSame(tc.from, result, "Returned array should be a different instance (copy). " + tc.description);
        }
        // Verify copy‑independence after source mutation, if the test case asks for it
        if (tc.mutateSourceAfterCall) {
            char originalFirst = tc.from[0];
            // mutate source
            tc.from[0] = 'x';
            assertEquals(originalFirst, result[0], "Result array must remain unchanged after source mutation. " + tc.description);
        }
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for the “toCharArray_additional” group
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("toCharArrayAdditionalGroupProvider")
    void toCharArray_additional_group(TestCase tc) {
        // The logic is identical to the primary group – reuse the same assertions.
        char[] result = CharArrayConversions.toCharArray(tc.from, mockConverter);
        assertArrayEquals((char[]) tc.expected, result, "Content mismatch. " + tc.description);
        if (tc.expectDifferentReference) {
            assertNotSame(tc.from, result, "Returned array should be a different instance. " + tc.description);
        }
        if (tc.mutateSourceAfterCall) {
            char originalFirst = tc.from[0];
            tc.from[0] = 'x';
            assertEquals(originalFirst, result[0], "Result must stay unchanged after source mutation. " + tc.description);
        }
    }
}
