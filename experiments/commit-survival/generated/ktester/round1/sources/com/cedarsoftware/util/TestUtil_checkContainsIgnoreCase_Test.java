package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// No mocks are used, but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class TestUtil_checkContainsIgnoreCase_Test {

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// All substrings appear in order – true
        Arguments.of("The quick Brown fox jumps over the lazy Dog", new String[] { "quick", "FOX", "dog" }, true), // Second substring missing – false
        Arguments.of("Hello World", new String[] { "hello", "planet" }, false), // Substrings out of order – false
        Arguments.of("abcde", new String[] { "de", "ab" }, false), // Overlapping substrings – true
        Arguments.of("ababc", new String[] { "ab", "abc" }, true));
    }

    private static Stream<Arguments> emptyInputsProvider() {
        return Stream.of(// Both source and contains empty – true
        Arguments.of("", new String[] {}, true), // Empty source with non‑empty fragment – false
        Arguments.of("", new String[] { "a" }, false), // Non‑empty source with empty var‑args – true
        Arguments.of("abc", new String[] {}, true), // Empty fragment inside contains – true
        Arguments.of("abc", new String[] { "" }, true), // Empty fragment first, then 'b' – true
        Arguments.of("abc", new String[] { "", "b" }, true), // 'b' first, then empty fragment – true
        Arguments.of("abc", new String[] { "b", "" }, true));
    }

    private static Stream<Arguments> orderSensitivityProvider() {
        return Stream.of(// First 'c' then 'a' – false
        Arguments.of("abc", new String[] { "c", "a" }, false), // Two identical 'ab' fragments – true
        Arguments.of("ababc", new String[] { "ab", "ab" }, true), // 'ab' then 'bc' – true
        Arguments.of("ababc", new String[] { "ab", "bc" }, true));
    }

    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(// German umlauts – true
        Arguments.of("ÄÖÜß", new String[] { "öü" }, true), // Upper‑case fragment – true
        Arguments.of("abc", new String[] { "ABC" }, true));
    }

    /* --------------------------------------------------------------------- *
     *  Positive / negative basic scenarios
     * --------------------------------------------------------------------- */
    @Test
    void testBasicPositiveAndNegative() {
        // Positive – all fragments appear in order, ignoring case
        assertTrue(TestUtil.checkContainsIgnoreCase("This is the source string to test.", "Source", "string", "Test"));
        // Negative – last fragment does not exist
        assertFalse(TestUtil.checkContainsIgnoreCase("This is the source string to test.", "Source", "string", "Text"));
        // Negative – fragments are out of order
        assertFalse(TestUtil.checkContainsIgnoreCase("This is the source string to test.", "Test", "Source", "string"));
    }

    /* --------------------------------------------------------------------- *
     *  Edge cases – empty arguments
     * --------------------------------------------------------------------- */
    @Test
    void testEmptyContainsArrayReturnsTrue() {
        // When no fragments are supplied the method should return true
        assertTrue(TestUtil.checkContainsIgnoreCase("any source string"));
    }

    @Test
    void testEmptySourceWithEmptyFragment() {
        // Empty source and an empty fragment – indexOf("") == 0, should be true
        assertTrue(TestUtil.checkContainsIgnoreCase("", ""));
    }

    @Test
    void testEmptySourceWithNonEmptyFragmentReturnsFalse() {
        assertFalse(TestUtil.checkContainsIgnoreCase("", "non"));
    }

    @Test
    void testContainsEmptyStringFragmentAlwaysTrue() {
        // An empty fragment is always found at position 0, regardless of source
        assertTrue(TestUtil.checkContainsIgnoreCase("some text", ""));
        assertTrue(TestUtil.checkContainsIgnoreCase("some text", "", "some"));
    }

    /* --------------------------------------------------------------------- *
     *  Null handling – the method does not guard against nulls, so NPE is expected
     * --------------------------------------------------------------------- */
    @Test
    void testNullSourceThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase(null, "anything"));
    }

    @Test
    void testNullFragmentArrayIsTreatedAsEmpty() {
        // Passing a null var‑args array is equivalent to no fragments; the method
        // will treat it as an empty array and return true.
        assertTrue(TestUtil.checkContainsIgnoreCase("anything", (String[]) null));
    }

    /* --------------------------------------------------------------------- *
     *  Order sensitivity – verify that the method respects the order of fragments
     * --------------------------------------------------------------------- */
    @Test
    void testOrderIsRespected() {
        String source = "abcDEFghiJKL";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "ABC", "def", "GHI"));
        // Same words but different order – should fail
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "GHI", "ABC"));
    }

    // --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[Basic] {index}: source=''{0}'', contains={1} => {2}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String source, String[] contains, boolean expected) {
        assertEquals(expected, TestUtil.checkContainsIgnoreCase(source, contains), () -> "Unexpected result for source='" + source + "' and contains=" + java.util.Arrays.toString(contains));
    }

    // --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[Empty] {index}: source=''{0}'', contains={1} => {2}")
    @MethodSource("emptyInputsProvider")
    void testEmptyInputs(String source, String[] contains, boolean expected) {
        assertEquals(expected, TestUtil.checkContainsIgnoreCase(source, contains));
    }

    // --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[Order] {index}: source=''{0}'', contains={1} => {2}")
    @MethodSource("orderSensitivityProvider")
    void testOrderSensitivity(String source, String[] contains, boolean expected) {
        assertEquals(expected, TestUtil.checkContainsIgnoreCase(source, contains));
    }

    // --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[Unicode] {index}: source=''{0}'', contains={1} => {2}")
    @MethodSource("unicodeProvider")
    void testUnicodeHandling(String source, String[] contains, boolean expected) {
        assertEquals(expected, TestUtil.checkContainsIgnoreCase(source, contains));
    }

    // --------------------------------------------------------------------- */
    @Test
    void testNullSourceThrowsException() {
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase(null, "a"));
    }

    @Test
    void testNullContainsArrayThrowsException() {
        // The for‑each loop will attempt to iterate over a null var‑args array,
        // causing a NullPointerException.
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase("abc", (String[]) null));
    }

    @Test
    void testNullElementInsideContainsArrayThrowsException() {
        assertThrows(NullPointerException.class, () -> TestUtil.checkContainsIgnoreCase("abc", new String[] { "a", null, "c" }));
    }
}
