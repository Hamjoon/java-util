package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TestUtil_checkContainsIgnoreCase_Test {

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(arguments("HelloWorld", new String[] { "hello" }, true, "Single substring present in different case should return true."), arguments("HelloWorld", new String[] { "world" }, true, "Single substring at the end, case‑insensitive match."), arguments("HelloWorld", new String[] { "hello", "world" }, true, "Multiple substrings in order; each is found sequentially."), arguments("HelloWorld", new String[] { "world", "hello" }, false, "Second substring cannot be found after the first match, should return false."), arguments("HelloWorld", new String[] { "test" }, false, "Substring not present at all, immediate false."));
    }

    private static Stream<Arguments> edgeCasesProvider() {
        return Stream.of(arguments("abc", new String[] {}, true, "Empty var‑args array should skip loop and return true."), arguments("abc", new String[] { "" }, true, "Empty string is always found (index 0), method returns true."), arguments("", new String[] { "" }, true, "Both source and search string empty – indexOf returns 0."), arguments("", new String[] { "a" }, false, "Non‑empty substring cannot be found in empty source."), arguments("abc", new String[] { "a", "" }, true, "Empty string after a valid match does not affect result."));
    }

    private static Stream<Arguments> errorHandlingProvider() {
        return Stream.of(arguments(null, new String[] { "any" }, NullPointerException.class, "Null source should cause NPE when calling toLowerCase()."), arguments("abc", new String[] { null }, NullPointerException.class, "Null element inside var‑args leads to NPE on contain.toLowerCase()."));
    }

    private static Stream<Arguments> orderSensitivityProvider() {
        return Stream.of(arguments("ababa", new String[] { "aba", "ba" }, true, "First substring 'aba' is found at index 0; remaining string is 'aba' where 'ba' is found, so method returns true."), arguments("ababa", new String[] { "ba", "aba" }, false, "First substring 'ba' is found at index 1; remaining string is 'ba' where 'aba' cannot be found, resulting in false."));
    }

    private static Stream<Arguments> nullVarargsProvider() {
        return Stream.of(arguments("abc", null, NullPointerException.class, "Passing null as the var‑args array should cause a NullPointerException when the method attempts to iterate over it."), arguments(null, null, NullPointerException.class, "Both source and var‑args array are null; the method throws NullPointerException on source.toLowerCase() before attempting to iterate the array."));
    }

    @Test
    void testContainsAllFragmentsInOrder_IgnoringCase() {
        String source = "This is the source string to test.";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "Source", "string", "Test"));
    }

    @Test
    void testMissingFragmentReturnsFalse() {
        String source = "This is the source string to test.";
        // "Text" does not appear in the source
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "Source", "string", "Text"));
    }

    @Test
    void testWrongOrderReturnsFalse() {
        String source = "This is the source string to test.";
        // The fragments appear but not in the requested order
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "Test", "Source", "string"));
    }

    @Test
    void testEmptyContainsArrayReturnsTrue() {
        String source = "Anything at all";
        // No fragments to look for – should be true by definition
        assertTrue(TestUtil.checkContainsIgnoreCase(source));
    }

    @Test
    void testEmptySourceWithNonEmptyContainsReturnsFalse() {
        String source = "";
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "anything"));
    }

    @Test
    void testEmptySourceAndEmptyContainsReturnsTrue() {
        String source = "";
        assertTrue(TestUtil.checkContainsIgnoreCase(source));
    }

    @Test
    void testCaseInsensitivity() {
        String source = "MixedCASE String With VARIOUS Cases";
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "mixedcase", "STRING", "various"));
    }

    @Test
    void testFragmentAppearsMultipleTimesButOrderIsRespected() {
        String source = "abc abc abc";
        // Even though "abc" appears many times, the method should still succeed
        assertTrue(TestUtil.checkContainsIgnoreCase(source, "abc", "abc", "abc"));
    }

    @Test
    void testFragmentPartialMatchDoesNotSucceed() {
        String source = "abcdefg";
        // Looking for "bcde" then "fg" works, but looking for "bc" then "cde" should fail because after
        // the first match the substring starts at "bcde...", and "cde" is not at the beginning.
        assertFalse(TestUtil.checkContainsIgnoreCase(source, "bc", "cde"));
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String source, String[] contains, boolean expected, String description) {
        boolean result = TestUtil.checkContainsIgnoreCase(source, contains);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("edgeCasesProvider")
    void testEdgeCases(String source, String[] contains, boolean expected, String description) {
        boolean result = TestUtil.checkContainsIgnoreCase(source, contains);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("errorHandlingProvider")
    void testErrorHandling(String source, String[] contains, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> TestUtil.checkContainsIgnoreCase(source, contains), description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("orderSensitivityProvider")
    void testOrderSensitivity(String source, String[] contains, boolean expected, String description) {
        boolean result = TestUtil.checkContainsIgnoreCase(source, contains);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("nullVarargsProvider")
    void testNullVarargsArray(String source, String[] contains, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> TestUtil.checkContainsIgnoreCase(source, contains), description);
    }
}