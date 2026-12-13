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
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class StringConversions_toPeriod_Test {

    @Mock
    private Converter // Converter is not used by toPeriod, but required by signature
    mockConverter;

    private static Stream<Arguments> validPeriodProvider() {
        return Stream.of(// basic composite period
        Arguments.of("P2Y3M5D", Period.of(2, 3, 5)), // minimal period
        Arguments.of("P0D", Period.of(0, 0, 0)), // single‑component periods
        Arguments.of("P1Y", Period.of(1, 0, 0)), Arguments.of("P2M", Period.of(0, 2, 0)), Arguments.of("P10D", Period.of(0, 0, 10)), // weeks are converted to days (3 weeks = 21 days)
        Arguments.of("P3W", Period.ofDays(21)), // negative period with leading minus sign
        Arguments.of("-P1Y2M3D", Period.of(-1, -2, -3)), // maximum int value for years (no overflow)
        Arguments.of("P2147483647Y", Period.of(2147483647, 0, 0)));
    }

    private static Stream<Arguments> invalidPeriodProvider() {
        return Stream.of(// null input – Period.parse throws NullPointerException which is wrapped
        Arguments.of((Object) null), // non‑String input – ClassCastException is wrapped
        Arguments.of((Object) 123), // empty string
        Arguments.of(""), // missing leading 'P'
        Arguments.of("2Y3M"), // leading whitespace (Period.parse does not trim)
        Arguments.of(" P1Y"), // negative sign after 'P' (invalid ISO‑8601)
        Arguments.of("P-1Y"), // year value exceeds Integer.MAX_VALUE
        Arguments.of("P2147483648Y"), // time component not supported by Period.parse
        Arguments.of("P1Y2M3DT4H"), // only the leading 'P' without any component
        Arguments.of("P"), // decimal year value
        Arguments.of("P1.5Y"), // extra trailing characters after a valid period
        Arguments.of("P1YXYZ"), // negative week designator (not allowed)
        Arguments.of("P-3W"), // whitespace‑only string
        Arguments.of("   "));
    }

    @Test
    void toPeriod_parsesValidIso8601String() {
        // given
        // 2 years, 3 months, 5 days
        String isoPeriod = "P2Y3M5D";
        Period expected = Period.of(2, 3, 5);
        // when
        Period actual = StringConversions.toPeriod(isoPeriod, mockConverter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toPeriod_throwsIllegalArgumentExceptionOnInvalidString() {
        // given
        String invalid = "not-a-period";
        // when / then
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(invalid, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to parse"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof java.time.format.DateTimeParseException);
    }

    @Test
    void toPeriod_throwsNullPointerExceptionWhenSourceIsNull() {
        // given
        Object nullSource = null;
        // when / then
        assertThrows(NullPointerException.class, () -> StringConversions.toPeriod(nullSource, mockConverter));
    }

    /* --------------------------------------------------------------
     *  Valid period parsing – parameterised test
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] parse \"{0}\" → {1}")
    @MethodSource("validPeriodProvider")
    void toPeriod_parsesValidPeriods(String source, Period expected) {
        // when
        Period actual = StringConversions.toPeriod(source, mockConverter);
        // then
        assertEquals(expected, actual, () -> "Period parsed from \"" + source + "\" does not match expected value");
    }

    /* --------------------------------------------------------------
     *  Invalid period parsing – parameterised test
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] invalid input \"{0}\" throws IllegalArgumentException")
    @MethodSource("invalidPeriodProvider")
    void toPeriod_invalidInputs(Object source) {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(source, mockConverter), () -> "Expected IllegalArgumentException for input: " + source);
        // The wrapper message should always contain the constant prefix.
        assertTrue(ex.getMessage().contains("Unable to parse"), "Exception message should contain 'Unable to parse'");
        // The cause must be non‑null and reflect the underlying parsing problem.
        assertNotNull(ex.getCause(), "Cause of IllegalArgumentException should not be null");
    }

    /* --------------------------------------------------------------
     *  Additional explicit tests for documentation purposes
     * -------------------------------------------------------------- */
    @Test
    void toPeriod_throwsIllegalArgumentExceptionWhenSourceIsNull() {
        // The method wraps the NullPointerException thrown by Period.parse(null)
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(null, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to parse"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NullPointerException);
    }

    @Test
    void toPeriod_throwsIllegalArgumentExceptionWhenSourceIsNotString() {
        // Passing an Integer triggers a ClassCastException which is wrapped.
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> StringConversions.toPeriod(123, mockConverter));
        assertTrue(ex.getMessage().contains("Unable to parse"));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof ClassCastException);
    }
}
