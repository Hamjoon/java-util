package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DateConversions_toDouble_Test {

    /**
     * Mocked Converter – not used by the method under test but required by the signature.
     */
    @Mock
    private Converter mockConverter;

    private static Stream<Arguments> normalConversionProvider() {
        return Stream.of(// Epoch start (1970‑01‑01T00:00:00Z)
        Arguments.of(new Date(0L), 0.0, "Epoch start should be converted to 0 seconds."), // Positive milliseconds (1,500,000 ms → 1500.0 s)
        Arguments.of(new Date(1_500_000L), 1500.0, "Positive milliseconds must be divided by 1000."), // Negative timestamp (-2,500 ms → -2.5 s)
        Arguments.of(new Date(-2_500L), -2.5, "Negative timestamps are allowed and must be converted correctly."), // Long.MAX_VALUE milliseconds (may lose precision but must not overflow)
        Arguments.of(new Date(Long.MAX_VALUE), Long.MAX_VALUE / 1000.0, "Maximum long value for milliseconds should be correctly converted to a double."));
    }

    private static Stream<Arguments> invalidTypeProvider() {
        return Stream.of(Arguments.of("some string", ClassCastException.class, "A String should cause a ClassCastException."), Arguments.of(new Object(), ClassCastException.class, "An arbitrary non‑Date Object should cause a ClassCastException."));
    }

    @Test
    void toDouble_givenDate_returnsEpochSeconds() {
        // GIVEN
        // 2020‑09‑13T12:26:40Z
        long epochMillis = 1_600_000_000_000L;
        Date date = new Date(epochMillis);
        double expected = epochMillis / 1000.0;
        // WHEN
        double result = DateConversions.toDouble(date, mockConverter);
        // THEN
        assertEquals(expected, result, 0.000001, "toDouble should return the epoch time in seconds");
    }

    @Test
    void toDouble_givenDateWithZeroMillis_returnsZero() {
        // GIVEN
        Date date = new Date(0L);
        double expected = 0.0;
        // WHEN
        double result = DateConversions.toDouble(date, mockConverter);
        // THEN
        assertEquals(expected, result, "Epoch zero should be converted to 0.0");
    }

    @Test
    void toDouble_givenNegativeEpochMillis_returnsNegativeSeconds() {
        // GIVEN
        long epochMillis = -123_456_789L;
        Date date = new Date(epochMillis);
        double expected = epochMillis / 1000.0;
        // WHEN
        double result = DateConversions.toDouble(date, mockConverter);
        // THEN
        assertEquals(expected, result, 0.000001, "Negative epoch milliseconds should be correctly converted to seconds");
    }

    @Test
    void toDouble_givenNonDateObject_throwsClassCastException() {
        // GIVEN
        Object notADate = "2020-01-01";
        // WHEN / THEN
        assertThrows(ClassCastException.class, () -> DateConversions.toDouble(notADate, mockConverter), "Passing a non‑Date object should result in a ClassCastException");
    }

    @Test
    void toDouble_givenNull_throwsNullPointerException() {
        // GIVEN
        Object nullObj = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toDouble(nullObj, mockConverter), "Passing null should result in a NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Normal conversion test cases (group: "toDouble - normal conversions")
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalConversionProvider")
    void toDouble_normalConversions(Date from, double expected, String description) {
        // WHEN
        double result = DateConversions.toDouble(from, mockConverter);
        // THEN
        assertEquals(expected, result, 0.000001, description);
    }

    /* --------------------------------------------------------------
     *  Null input test cases (group: "toDouble - null input")
     * -------------------------------------------------------------- */
    @Test
    void toDouble_nullFrom_throwsNullPointerException() {
        // GIVEN a null 'from' argument
        Object nullFrom = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> DateConversions.toDouble(nullFrom, mockConverter), "Passing null should result in a NullPointerException");
    }

    /* --------------------------------------------------------------
     *  Invalid type test cases (group: "toDouble - invalid type")
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("invalidTypeProvider")
    void toDouble_invalidType(Object from, Class<? extends Throwable> expectedException, String description) {
        // WHEN / THEN
        assertThrows(expectedException, () -> DateConversions.toDouble(from, mockConverter), description);
    }
}
