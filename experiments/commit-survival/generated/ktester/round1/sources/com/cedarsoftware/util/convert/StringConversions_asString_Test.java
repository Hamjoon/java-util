package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class StringConversions_asString_Test {

    /**
     * Simple class with a custom {@code toString()} implementation.
     */
    private static final class CustomToString {

        private final String value;

        CustomToString(String value) {
            this.value = value;
        }

        @Override
        public String toString() {
            return value;
        }
    }

    /**
     * {@code toString()} deliberately returns {@code null}.
     */
    private static final class CustomToStringNull {

        @Override
        public String toString() {
            return null;
        }
    }

    /**
     * Helper that throws a supplied exception when {@code toString()} is invoked.
     */
    private static final class ThrowingToString {

        private final RuntimeException toThrow;

        ThrowingToString(RuntimeException toThrow) {
            this.toThrow = toThrow;
        }

        @Override
        public String toString() {
            throw toThrow;
        }
    }

    /**
     * Data provider for the basic {@code asString} cases.
     */
    private static Stream<Arguments> basicAsStringProvider() {
        return Stream.of(// null input
        Arguments.of(null, null, "When the input is null the method should return null (null‑branch)."), // Integer
        Arguments.of(123, "123", "Non‑null Integer – the method should return the result of Integer.toString()."), // String (should return the same instance)
        Arguments.of("Hello, World!", "Hello, World!", "Non‑null String – the method should return the original string unchanged."), // Custom object with overridden toString()
        Arguments.of(new CustomToString("custom-object"), "custom-object", "Object with an overridden toString() – the method should return the custom string."), // int[] array – we compare with Arrays.toString() (the default array toString() is not useful)
        Arguments.of(new int[] { 1, 2, 3 }, java.util.Arrays.toString(new int[] { 1, 2, 3 }), "Array object – compare with the actual array's toString() at runtime."));
    }

    /**
     * Data provider for the additional cases.
     */
    private static Stream<Arguments> additionalAsStringProvider() {
        return Stream.of(// Double
        Arguments.of(45.67, "45.67", "Non‑null Double – the method should return the result of Double.toString()."), // Boolean
        Arguments.of(Boolean.TRUE, "true", "Non‑null Boolean – the method should return the result of Boolean.toString()."), // StringBuilder
        Arguments.of(new StringBuilder("builder"), "builder", "StringBuilder – toString() returns the built string, which should be returned unchanged."), // List (ArrayList via factory method)
        Arguments.of(List.of(1, 2, 3), "[1, 2, 3]", "A List implementation – its toString() produces a comma‑separated representation inside brackets."), // Plain Object – default toString() format validation via regex
        Arguments.of(new Object(), "regex:^java\\.lang\\.Object@([0-9a-fA-F]+)$", "Object with no overridden toString – validates the default format with a regex."), // Object whose toString() returns null
        Arguments.of(new CustomToStringNull(), null, "Object whose toString() returns null – asString should propagate the null result."), // Multi‑dimensional int array – regex validation
        Arguments.of(new int[][] { { 1, 2 }, { 3, 4 } }, "regex:^\\[\\[I@([0-9a-fA-F]+)$", "Multi‑dimensional int array – default toString() yields \"[[I@hexHash\"; verified with a regex."), // char[] array – regex validation
        Arguments.of(new char[] { 'a', 'b', 'c' }, "regex:^\\[C@([0-9a-fA-F]+)$", "char array – default toString() yields \"[C@hexHash\"; verified with a regex."));
    }

    @Test
    void asStringReturnsNullWhenInputIsNull() {
        // Given
        Object input = null;
        // When
        String result = StringConversions.asString(input);
        // Then
        assertNull(result, "asString(null) should return null");
    }

    @Test
    void asStringReturnsResultOfToStringForNonNullObject() {
        // Given
        Object input = Integer.valueOf(42);
        // When
        String result = StringConversions.asString(input);
        // Then
        assertEquals("42", result, "asString should delegate to Object.toString()");
    }

    @Test
    void asStringUsesCustomToStringImplementation() {
        // Given
        Object input = new CustomToString("custom value");
        // When
        String result = StringConversions.asString(input);
        // Then
        assertEquals("custom value", result);
    }

    @Test
    void asStringWorksWithStringInput() {
        // Given
        String input = "already a string";
        // When
        String result = StringConversions.asString(input);
        // Then
        assertSame(input, result, "If the argument is a String, the same instance should be returned");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicAsStringProvider")
    void asString_basic_cases(Object input, String expected, String description) {
        // When
        String result = StringConversions.asString(input);
        // Then
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("additionalAsStringProvider")
    void asString_additional_cases(Object input, String expected, String description) {
        // When
        String result = StringConversions.asString(input);
        // Then – handle three possible expectations:
        // 1. Exact string match
        // 2. Expected null
        // 3. Expected regex (prefixed with "regex:")
        if (expected == null) {
            assertNull(result, description);
        } else if (expected.startsWith("regex:")) {
            String regex = expected.substring("regex:".length());
            assertTrue(Pattern.compile(regex).matcher(result).matches(), () -> "Result \"" + result + "\" does not match regex " + regex + " – " + description);
        } else {
            assertEquals(expected, result, description);
        }
    }

    @Test
    void asString_propagates_NullPointerException_fromToString() {
        // Given
        ThrowingToString input = new ThrowingToString(new NullPointerException("toString NPE"));
        // When / Then
        NullPointerException ex = assertThrows(NullPointerException.class, () -> StringConversions.asString(input), "asString should propagate NullPointerException thrown from toString()");
        assertEquals("toString NPE", ex.getMessage());
    }

    @Test
    void asString_propagates_IllegalArgumentException_fromToString() {
        // Given
        ThrowingToString input = new ThrowingToString(new IllegalArgumentException("bad arg"));
        // When / Then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.asString(input), "asString should propagate IllegalArgumentException thrown from toString()");
        assertEquals("bad arg", ex.getMessage());
    }

    @Test
    void asString_propagates_RuntimeException_fromToString() {
        // Given
        ThrowingToString input = new ThrowingToString(new RuntimeException("generic"));
        // When / Then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> StringConversions.asString(input), "asString should propagate RuntimeException thrown from toString()");
        assertEquals("generic", ex.getMessage());
    }

    @Test
    void asString_propagates_SecurityException_fromToString() {
        // Given
        ThrowingToString input = new ThrowingToString(new SecurityException("security"));
        // When / Then
        SecurityException ex = assertThrows(SecurityException.class, () -> StringConversions.asString(input), "asString should propagate SecurityException thrown from toString()");
        assertEquals("security", ex.getMessage());
    }
}