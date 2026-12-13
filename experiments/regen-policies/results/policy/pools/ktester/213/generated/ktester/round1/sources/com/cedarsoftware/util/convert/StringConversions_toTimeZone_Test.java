package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toTimeZone_Test {

    @Mock
    private static Converter mockConverter;

    @BeforeEach
    void setupBeforeEach() {
        // Reset the mock before each test to avoid cross‑test interference
        reset(mockConverter);
    }

    /**
     * Supplies the test data for {@link #testToTimeZone(Object, String, Class)}.
     *
     * @return a stream of arguments: source object, expected ID (or {@code null}), expected exception (or {@code null})
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// Null and blank inputs – should return null
        Arguments.of(null, null, null), Arguments.of("", null, null), Arguments.of("   ", null, null), // Valid IDs (including surrounding whitespace)
        Arguments.of("UTC", "UTC", null), Arguments.of("  America/New_York  ", "America/New_York", null), // Unknown ID – falls back to GMT
        Arguments.of("Invalid/Zone", "GMT", null), // Non‑String source – ClassCastException
        Arguments.of(12345, null, ClassCastException.class), // Lower‑case ID – not recognised, defaults to GMT
        Arguments.of("utc", "GMT", null), // Numeric GMT offsets
        Arguments.of("GMT+02:00", "GMT+02:00", null), Arguments.of("GMT-05:00", "GMT-05:00", null), // Legacy three‑letter ID
        Arguments.of("EST", "EST", null), // New‑line characters are trimmed
        Arguments.of("\nUTC\n", "UTC", null), // Whitespace around GMT offset
        Arguments.of("   GMT+00:00   ", "GMT+00:00", null), // Offset with minutes
        Arguments.of("GMT+02:30", "GMT+02:30", null), // Explicit GMT identifier
        Arguments.of("GMT", "GMT", null), // Another valid zone identifier
        Arguments.of("America/Los_Angeles", "America/Los_Angeles", null));
    }

    @Test
    @DisplayName("toTimeZone returns null when source is null")
    void testNullInputReturnsNull() {
        assertNull(StringConversions.toTimeZone(null, mockConverter));
    }

    @Test
    @DisplayName("toTimeZone returns null when source is blank/empty string")
    void testBlankStringReturnsNull() {
        assertNull(StringConversions.toTimeZone("   ", mockConverter));
        assertNull(StringConversions.toTimeZone("", mockConverter));
    }

    @Test
    @DisplayName("toTimeZone correctly converts a valid time‑zone ID")
    void testValidTimeZone() {
        TimeZone tz = StringConversions.toTimeZone("UTC", mockConverter);
        assertNotNull(tz);
        assertEquals("UTC", tz.getID());
    }

    @Test
    @DisplayName("toTimeZone falls back to GMT for an unknown time‑zone ID")
    void testInvalidTimeZoneDefaultsToGMT() {
        TimeZone tz = StringConversions.toTimeZone("Invalid/Zone", mockConverter);
        assertNotNull(tz);
        // TimeZone.getTimeZone returns a GMT zone when the ID is not recognized
        assertEquals("GMT", tz.getID());
    }

    @Test
    @DisplayName("toTimeZone throws ClassCastException when source is not a String")
    void testNonStringThrowsClassCastException() {
        assertThrows(ClassCastException.class, () -> StringConversions.toTimeZone(12345, mockConverter));
    }

    /**
     * Parameterized test that executes all scenarios described in the JSON test matrix.
     *
     * @param from               the source object passed to {@code toTimeZone}
     * @param expectedIdOrNull   the expected {@code TimeZone} ID, or {@code null} if the method should return {@code null}
     * @param expectedException  the exception type that should be thrown, or {@code null} if no exception is expected
     */
    @ParameterizedTest(name = "[{index}] from={0} ⇒ expectedId={1} exception={2}")
    @MethodSource("provideTestCases")
    void testToTimeZone(Object from, String expectedIdOrNull, Class<? extends Throwable> expectedException) {
        if (expectedException != null) {
            // Verify that the expected exception is thrown.
            assertThrows(expectedException, () -> StringConversions.toTimeZone(from, mockConverter), "Expected exception was not thrown");
        } else {
            // Normal execution – verify the returned TimeZone (or null).
            TimeZone tz = StringConversions.toTimeZone(from, mockConverter);
            if (expectedIdOrNull == null) {
                assertNull(tz, "Expected null TimeZone for input: " + from);
            } else {
                assertNotNull(tz, "Expected non‑null TimeZone for input: " + from);
                assertEquals(expectedIdOrNull, tz.getID(), "TimeZone ID mismatch for input: " + from);
            }
        }
    }
}
