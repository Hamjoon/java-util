package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.text.DateFormatSymbols;
import java.text.FieldPosition;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SafeSimpleDateFormat_equals_Test {

    private static final String PATTERN = "yyyy/MM/dd";
    private static final String OTHER_PATTERN = "dd-MM-yyyy";

    private SafeSimpleDateFormat safeSdf;
    private SimpleDateFormat matchingSdf;
    private SimpleDateFormat differentSdf;

    /**
     * Simple subclass of {@link SimpleDateFormat} that does not add any behaviour.
     * Used to verify that {@code SimpleDateFormat.equals} treats subclasses as equal
     * when all relevant fields match.
     */
    private static class MySimpleDateFormat extends SimpleDateFormat {
        MySimpleDateFormat(String pattern) {
            super(pattern);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instance under test – uses a simple pattern that is valid for all test groups
        safeSdf = new SafeSimpleDateFormat(PATTERN);
        // Helper SimpleDateFormat instances used by the original (non‑parameterized) tests
        matchingSdf = new SimpleDateFormat(PATTERN);
        differentSdf = new SimpleDateFormat(OTHER_PATTERN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required but keeps test isolation clear
        safeSdf = null;
        matchingSdf = null;
        differentSdf = null;
    }

    private static Stream<Arguments> delegationToSimpleDateFormatProvider() {
        return Stream.of(
                Arguments.of("SimpleDateFormat with same pattern", new SimpleDateFormat("yyyy-MM-dd"), true),
                Arguments.of("SimpleDateFormat with different pattern", new SimpleDateFormat("dd/MM/yyyy"), false),
                Arguments.of("Other SafeSimpleDateFormat instance", new SafeSimpleDateFormat("yyyy-MM-dd"), false),
                Arguments.of("null argument", null, false),
                Arguments.of("String argument", "2023-01-01", false),
                Arguments.of("java.util.Date argument", new Date(), false)
        );
    }

    private static Stream<Arguments> additionalDelegationScenariosProvider() {
        return Stream.of(
                Arguments.of("Exact SimpleDateFormat instance returned by getDateFormat",
                        SafeSimpleDateFormat.getDateFormat("yyyy-MM-dd"), true),
                Arguments.of("SimpleDateFormat with same pattern but different locale (French)",
                        new SimpleDateFormat("yyyy-MM-dd", Locale.FRENCH), false),
                Arguments.of("SimpleDateFormat with same pattern but UTC time zone",
                        configureTimeZone(new SimpleDateFormat("yyyy-MM-dd"), TimeZone.getTimeZone("UTC")), false),
                Arguments.of("SimpleDateFormat with custom DateFormatSymbols (different month names)",
                        configureSymbols(new SimpleDateFormat("yyyy-MM-dd")), false),
                Arguments.of("SimpleDateFormat with lenient flag set to true",
                        configureLenient(new SimpleDateFormat("yyyy-MM-dd")), false),
                Arguments.of("Subclass MySimpleDateFormat with same pattern and defaults",
                        new MySimpleDateFormat("yyyy-MM-dd"), true)
        );
    }

    private static SimpleDateFormat configureTimeZone(SimpleDateFormat sdf, TimeZone tz) {
        sdf.setTimeZone(tz);
        return sdf;
    }

    private static SimpleDateFormat configureSymbols(SimpleDateFormat sdf) {
        DateFormatSymbols symbols = new DateFormatSymbols(Locale.US);
        symbols.setMonths(new String[]{
                "JanX", "FebX", "MarX", "AprX", "MayX", "JunX",
                "JulX", "AugX", "SepX", "OctX", "NovX", "DecX"
        });
        sdf.setDateFormatSymbols(symbols);
        return sdf;
    }

    private static SimpleDateFormat configureLenient(SimpleDateFormat sdf) {
        sdf.setLenient(true);
        return sdf;
    }

    @Test
    void equals_returnsTrue_whenOtherIsSimpleDateFormatWithSamePattern() {
        boolean result = safeSdf.equals(matchingSdf);
        assertTrue(result, "SafeSimpleDateFormat should be equal to a SimpleDateFormat with the same pattern");
    }

    @Test
    void equals_returnsFalse_whenOtherIsSimpleDateFormatWithDifferentPattern() {
        boolean result = safeSdf.equals(differentSdf);
        assertFalse(result, "SafeSimpleDateFormat should not be equal to a SimpleDateFormat with a different pattern");
    }

    @Test
    void equals_returnsFalse_whenOtherIsNotADateFormat() {
        Object other = new Date(); // java.util.Date does not implement DateFormat
        boolean result = safeSdf.equals(other);
        assertFalse(result, "SafeSimpleDateFormat should not be equal to an object that is not a DateFormat");
    }

    @Test
    void equals_isReflexive() {
        boolean result = safeSdf.equals(safeSdf);
        assertTrue(result, "equals should be reflexive");
    }

    @Test
    void equals_handlesNullGracefully() {
        boolean result = safeSdf.equals(null);
        assertFalse(result, "equals should return false when compared with null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("delegationToSimpleDateFormatProvider")
    void equals_delegatesToSimpleDateFormat(String description, Object other, boolean expected) {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        boolean actual = sdf.equals(other);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalDelegationScenariosProvider")
    void equals_additionalDelegationScenarios(String description, Object other, boolean expected) {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat("yyyy-MM-dd");
        boolean actual = sdf.equals(other);
        assertEquals(expected, actual, description);
    }

    @Test
    void equals_throwsNullPointerException_whenPatternIsNull() {
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(null);
        assertThrows(NullPointerException.class,
                () -> sdf.equals(new SimpleDateFormat("yyyy-MM-dd")),
                "Calling equals() on a SafeSimpleDateFormat constructed with null should throw NullPointerException");
    }

    @Test
    void equals_throwsIllegalArgumentException_whenPatternIsInvalid() {
        String illegalPattern = "yyyy-MM-??";
        SafeSimpleDateFormat sdf = new SafeSimpleDateFormat(illegalPattern);
        assertThrows(IllegalArgumentException.class,
                () -> sdf.equals(new Object()),
                "Calling equals() on a SafeSimpleDateFormat with an illegal pattern should throw IllegalArgumentException");
    }
}