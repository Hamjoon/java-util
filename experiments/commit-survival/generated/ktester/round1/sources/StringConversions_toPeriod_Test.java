package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Period;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.time.DateTimeException;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toPeriod_Test {

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> validPeriodProvider() {
        return Stream.of(Arguments.of("Standard ISO‑8601 period with years, months and days", "P2Y3M5D", Period.of(2, 3, 5)), Arguments.of("Zero‑day period", "P0D", Period.ofDays(0)), Arguments.of("Period containing only days", "P5D", Period.ofDays(5)), Arguments.of("Negative period with years, months and days", "-P2Y3M5D", Period.of(-2, -3, -5)), Arguments.of("Negative day‑only period", "-P5D", Period.ofDays(-5)), Arguments.of("Very large year value (within int range)", "P10000Y", Period.of(10000, 0, 0)));
    }

    private static Stream<Arguments> invalidPeriodProvider() {
        return Stream.of(// Null input – Period.parse(null) throws NPE which is wrapped
        Arguments.of("Null source object", null), // Empty string
        Arguments.of("Empty string cannot be parsed", ""), // Missing leading 'P'
        Arguments.of("Missing leading 'P' designator", "2Y3M"), // Negative sign placed after the 'P' (invalid ISO‑8601)
        Arguments.of("Negative sign after 'P'", "P-2Y"), // Leading plus sign (not accepted)
        Arguments.of("Leading plus sign", "+P3D"), // Week designator – not supported by Period.parse
        Arguments.of("Week designator should be rejected", "P2W"), // Combination of weeks and days – not supported
        Arguments.of("Weeks combined with days", "P1W2D"), // Lone 'P' without any amount
        Arguments.of("Lone 'P' only", "P"), // Decimal values are illegal
        Arguments.of("Decimal year value", "P1.5Y"), // Weeks together with years/months – illegal
        Arguments.of("Mixed weeks with years", "P1Y2W"), // Duplicate leading 'P'
        Arguments.of("Duplicate leading 'P'", "PP3D"), // Hour designator – not part of Period
        Arguments.of("Hour designator", "P3H"), // Leading whitespace
        Arguments.of("Leading whitespace", "  P3D"), // Trailing whitespace
        Arguments.of("Trailing whitespace", "P3D  "), // Embedded control characters
        Arguments.of("Embedded control characters", "\tP3D\n"), // Year value exceeds Integer.MAX_VALUE
        Arguments.of("Year overflow", "P2147483648Y"), // Day value below Integer.MIN_VALUE
        Arguments.of("Day underflow", "P-2147483649D"));
    }

    @Test
    void toPeriod_ValidIsoPeriodString_ReturnsExpectedPeriod() {
        // given
        // 2 years, 3 months, 5 days
        String isoPeriod = "P2Y3M5D";
        Period expected = Period.of(2, 3, 5);
        // when
        Period actual = StringConversions.toPeriod(isoPeriod, mockConverter);
        // then
        assertEquals(expected, actual, "The parsed Period should match the expected value.");
    }

    @Test
    void toPeriod_ValidIsoPeriodString_WithOnlyDays_ReturnsExpectedPeriod() {
        // given
        // 10 days
        String isoPeriod = "P10D";
        Period expected = Period.ofDays(10);
        // when
        Period actual = StringConversions.toPeriod(isoPeriod, mockConverter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toPeriod_InvalidPeriodString_ThrowsIllegalArgumentException() {
        // given
        String invalid = "not-a-period";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(invalid, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to parse"), "Exception message should contain the custom error text.");
        assertNotNull(ex.getCause(), "The cause of the IllegalArgumentException should be the parsing exception.");
        assertInstanceOf(java.time.format.DateTimeParseException.class, ex.getCause(), "The cause should be a DateTimeParseException.");
    }

    @Test
    void toPeriod_NullInput_ThrowsNullPointerException() {
        // given
        Object nullInput = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toPeriod(nullInput, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for valid period strings
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validPeriodProvider")
    void toPeriod_ValidInput_ReturnsExpectedPeriod(String description, String input, Period expected) {
        // when
        Period actual = StringConversions.toPeriod(input, mockConverter);
        // then
        assertEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Parameterized tests for inputs that must raise IllegalArgumentException
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidPeriodProvider")
    void toPeriod_InvalidInput_ThrowsIllegalArgumentException(String description, Object input) {
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(input, mockConverter), description);
        // The cause should be a DateTimeParseException or NullPointerException
        assertNotNull(ex.getCause(), "Cause must be present");
        assertTrue(ex.getCause() instanceof DateTimeParseException || ex.getCause() instanceof NullPointerException, "Cause should be DateTimeParseException or NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Tests for non‑String inputs that should cause a ClassCastException
     * -------------------------------------------------------------- */
    @Test
    void toPeriod_NonStringInput_Integer_ThrowsClassCastException() {
        Integer notAString = 12345;
        assertThrows(ClassCastException.class, () -> StringConversions.toPeriod(notAString, mockConverter), "Passing an Integer should result in ClassCastException");
    }

    @Test
    void toPeriod_NonStringInput_Object_ThrowsClassCastException() {
        Object notAString = new Object();
        assertThrows(ClassCastException.class, () -> StringConversions.toPeriod(notAString, mockConverter), "Passing a generic Object should result in ClassCastException");
    }
}
