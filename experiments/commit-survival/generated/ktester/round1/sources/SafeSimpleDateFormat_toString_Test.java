package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_toString_Test {

    /**
     * Instance under test, created before each test case.
     */
    private SafeSimpleDateFormat safeSimpleDateFormat;

    /**
     * A sample date‑format pattern used for the tests.
     */
    private static final String SAMPLE_PATTERN = "yyyy/MM/dd";

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with a known format string.
        safeSimpleDateFormat = new SafeSimpleDateFormat(SAMPLE_PATTERN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test accidentally re‑uses the instance.
        safeSimpleDateFormat = null;
    }

    /**
     * Provides a stream of format strings together with the expected result of {@code toString()}.
     * The expected result is always the same string that was supplied to the constructor.
     */
    private static Stream<Arguments> formatProvider() {
        // 2000‑character pattern for the “very long” test
        String longPattern = "a".repeat(2000);
        return Stream.of(// Standard ISO date pattern
        arguments("yyyy-MM-dd", "yyyy-MM-dd"), // Complex pattern with spaces and separators
        arguments("yyyy/MM/dd HH:mm:ss", "yyyy/MM/dd HH:mm:ss"), // Literal 'T' escaped with single quotes
        arguments("yyyy-MM-dd'T'HH:mm:ss", "yyyy-MM-dd'T'HH:mm:ss"), // Two consecutive single quotes represent a literal quote
        arguments("yyyy-MM-dd''", "yyyy-MM-dd''"), // Unicode literals (Chinese characters)
        arguments("yyyy年MM月dd日", "yyyy年MM月dd日"), // Leading and trailing whitespace must be preserved
        arguments("  yyyy-MM-dd  ", "  yyyy-MM-dd  "), // Unrecognized pattern letters – should be returned unchanged
        arguments("XYZ-123", "XYZ-123"), // Control characters (newline and tab)
        arguments("yyyy\nMM\tdd", "yyyy\nMM\tdd"), // Very long pattern (2000 characters)
        arguments(longPattern, longPattern));
    }

    @Test
    @DisplayName("toString() should return the format string supplied to the constructor")
    void toStringReturnsSuppliedFormat() {
        // given – the instance is already created in @BeforeEach with SAMPLE_PATTERN
        // when
        String result = safeSimpleDateFormat.toString();
        // then
        assertEquals(SAMPLE_PATTERN, result, "SafeSimpleDateFormat.toString() must return the exact format string used at construction");
    }

    @Test
    @DisplayName("toString() should handle an empty format string")
    void toStringHandlesEmptyFormat() {
        // given
        SafeSimpleDateFormat emptyFormatInstance = new SafeSimpleDateFormat("");
        // when
        String result = emptyFormatInstance.toString();
        // then
        assertEquals("", result, "SafeSimpleDateFormat.toString() must correctly return an empty format string");
    }

    @ParameterizedTest(name = "[{index}] format=\"{0}\"")
    @MethodSource("formatProvider")
    @DisplayName("toString() should return exactly the format string supplied to the constructor")
    void toStringReturnsExactPattern(String format, String expected) {
        // given – create a new instance with the supplied format
        SafeSimpleDateFormat instance = new SafeSimpleDateFormat(format);
        // when
        String actual = instance.toString();
        // then
        assertEquals(expected, actual, () -> "Expected toString() to return the original format string, but it differed.");
    }

    @Test
    @DisplayName("toString() should throw NullPointerException when internal _format is null")
    void toStringThrowsWhenInternalFormatIsNull() throws Exception {
        // given – create a normal instance, then force its private _format field to null
        SafeSimpleDateFormat instance = new SafeSimpleDateFormat("any-format");
        Field formatField = SafeSimpleDateFormat.class.getDeclaredField("_format");
        formatField.setAccessible(true);
        // simulate a corrupted internal state
        formatField.set(instance, null);
        // when / then
        assertThrows(NullPointerException.class, instance::toString, "Calling toString() with a null internal _format should raise NullPointerException");
    }
}
