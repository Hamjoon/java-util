package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Calendar;
import java.util.TimeZone;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class DoubleConversions_toCalendar_Test {

    /**
     * The mock Converter used for all test cases.
     */
    @Mock(answer = Answers.RETURNS_DEEP_STUBS)
    private Converter mockConverter;

    /**
     * A constant TimeZone used to make the test deterministic.
     */
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    @BeforeEach
    void setupBeforeEach() {
        // Configure the mock so that converter.getOptions().getTimeZone() returns UTC.
        when(mockConverter.getOptions().getTimeZone()).thenReturn(UTC);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference.
        clearInvocations(mockConverter);
    }

    /* -------------------------------------------------------------
     * Helper to configure the mock Converter according to a name.
     * ------------------------------------------------------------- */
    private void configureMock(String converterName) {
        // Reset previous stubbing for a clean slate.
        reset(mockConverter);
        switch(converterName) {
            case "converterUTC":
                when(mockConverter.getOptions().getTimeZone()).thenReturn(UTC);
                break;
            case "converterNewYork":
                when(mockConverter.getOptions().getTimeZone()).thenReturn(TimeZone.getTimeZone("America/New_York"));
                break;
            case "converterTokyo":
                when(mockConverter.getOptions().getTimeZone()).thenReturn(TimeZone.getTimeZone("Asia/Tokyo"));
                break;
            case "converterOffset":
                when(mockConverter.getOptions().getTimeZone()).thenReturn(TimeZone.getTimeZone("GMT+02:00"));
                break;
            case "converterWithNullOptions":
                when(mockConverter.getOptions()).thenReturn(null);
                break;
            case "converterWithNullTimeZone":
                when(mockConverter.getOptions().getTimeZone()).thenReturn(null);
                break;
            case "converterThrowingOnGetOptions":
                when(mockConverter.getOptions()).thenThrow(new IllegalStateException("boom"));
                break;
            case // special marker – the test will pass a literal null
            "null":
                // nothing to configure
                break;
            default:
                throw new IllegalArgumentException("Unknown converter name: " + converterName);
        }
    }

    static Stream<Arguments> validBasicConversions() {
        return Stream.of(Arguments.of("Zero seconds should produce a Calendar at the epoch (0 ms) using UTC time zone.", Double.valueOf(0.0), "converterUTC", 0L, "UTC"), Arguments.of("1.5 seconds → 1500 ms since epoch; Calendar must reflect that value.", Double.valueOf(1.5), "converterUTC", 1500L, "UTC"), Arguments.of("Negative seconds should result in a Calendar before the epoch (‑2000 ms).", Double.valueOf(-2.0), "converterUTC", -2000L, "UTC"));
    }

    static Stream<Arguments> edgeCaseDoubleValues() {
        return Stream.of(// NaN → cast to long yields 0
        Arguments.of("Casting Double.NaN to long yields 0, so Calendar is at epoch.", Double.NaN, "converterUTC", 0L, "UTC"), // POSITIVE_INFINITY → Long.MAX_VALUE
        Arguments.of("Casting Double.POSITIVE_INFINITY to long yields Long.MAX_VALUE.", Double.POSITIVE_INFINITY, "converterUTC", Long.MAX_VALUE, "UTC"), // NEGATIVE_INFINITY → Long.MIN_VALUE
        Arguments.of("Casting Double.NEGATIVE_INFINITY to long yields Long.MIN_VALUE.", Double.NEGATIVE_INFINITY, "converterUTC", Long.MIN_VALUE, "UTC"), // Double.MAX_VALUE seconds overflow → Long.MAX_VALUE
        Arguments.of("Casting Double.MAX_VALUE to long saturates at Long.MAX_VALUE.", Double.MAX_VALUE, "converterUTC", Long.MAX_VALUE, "UTC"), // Double.MIN_VALUE (smallest positive) → 0 ms
        Arguments.of("The smallest positive double multiplied by 1000 is still < 1, so long cast gives 0.", Double.MIN_VALUE, "converterUTC", 0L, "UTC"), // -0.0 behaves like 0 after casting
        Arguments.of("Negative zero behaves like zero after casting to long.", -0.0d, "converterUTC", 0L, "UTC"));
    }

    static Stream<Arguments> subMillisecondRounding() {
        return Stream.of(Arguments.of("0.0009 s = 0.9 ms → long cast truncates to 0 ms.", 0.0009d, "converterUTC", 0L, "UTC"), Arguments.of("0.0011 s = 1.1 ms → long cast truncates to 1 ms.", 0.0011d, "converterUTC", 1L, "UTC"));
    }

    static Stream<Arguments> timeZoneHandling() {
        return Stream.of(Arguments.of("Calendar must be created with the TimeZone supplied by the Converter (America/New_York).", 10.0, "converterNewYork", 10_000L, "America/New_York"), Arguments.of("Calendar must be created with the Tokyo time‑zone supplied by the Converter.", 5.0, "converterTokyo", 5_000L, "Asia/Tokyo"), Arguments.of("Converter provides a GMT offset; Calendar should reflect that offset.", 5.0, "converterOffset", 5_000L, "GMT+02:00"));
    }

    static Stream<Arguments> invalidInputTypes() {
        return Stream.of(// non‑Double objects
        Arguments.of("Passing a non‑Double object (String) should cause a ClassCastException.", "123", "converterUTC", ClassCastException.class), Arguments.of("Passing an Integer (auto‑boxed) is not a Double; casting to double fails.", Integer.valueOf(42), "converterUTC", ClassCastException.class), Arguments.of("Passing a Float object cannot be cast to primitive double, causing ClassCastException.", Float.valueOf(3.14f), "converterUTC", ClassCastException.class), Arguments.of("Passing a Boolean object cannot be cast to primitive double, causing ClassCastException.", Boolean.TRUE, "converterUTC", ClassCastException.class), // null arguments
        Arguments.of("A null 'from' object causes NPE when unboxed to double.", null, "converterUTC", NullPointerException.class), Arguments.of("Both arguments null – NPE occurs before any conversion.", null, "null", NullPointerException.class), // converter related nulls
        Arguments.of("Converter returns null from getOptions(); invoking getTimeZone() on null triggers NPE.", 1.0, "converterWithNullOptions", NullPointerException.class), Arguments.of("Converter's Options return a null TimeZone; Calendar.getInstance(null) throws NPE.", 1.0, "converterWithNullTimeZone", NullPointerException.class), Arguments.of("A null Converter leads to NPE when getOptions() is invoked.", 5.0, "null", NullPointerException.class), // exception propagation from converter
        Arguments.of("Converter's getOptions() method deliberately throws IllegalStateException; method should propagate the exception.", 1.0, "converterThrowingOnGetOptions", IllegalStateException.class));
    }

    @Test
    void toCalendar_convertsSecondsToCorrectEpochMillis_andUsesConverterTimeZone() {
        // GIVEN
        // an arbitrary epoch value (seconds since 1970‑01‑01)
        double seconds = 1_620_000_000.123;
        Object from = Double.valueOf(seconds);
        long expectedEpochMillis = (long) (seconds * 1000L);
        // WHEN
        Calendar result = DoubleConversions.toCalendar(from, mockConverter);
        // THEN
        assertNotNull(result, "The returned Calendar should not be null");
        assertEquals(UTC, result.getTimeZone(), "Calendar must use the TimeZone supplied by Converter");
        assertEquals(expectedEpochMillis, result.getTimeInMillis(), "Calendar time (millis) must match the converted epoch milliseconds");
    }

    @Test
    void toCalendar_handlesNegativeSeconds() {
        // GIVEN
        // a time before the epoch
        double seconds = -12345.678;
        Object from = Double.valueOf(seconds);
        long expectedEpochMillis = (long) (seconds * 1000L);
        // WHEN
        Calendar result = DoubleConversions.toCalendar(from, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedEpochMillis, result.getTimeInMillis(), "Negative seconds should be converted correctly to epoch milliseconds");
    }

    @Test
    void toCalendar_usesZeroWhenFromIsZero() {
        // GIVEN
        double seconds = 0.0;
        Object from = Double.valueOf(seconds);
        long expectedEpochMillis = 0L;
        // WHEN
        Calendar result = DoubleConversions.toCalendar(from, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(UTC, result.getTimeZone());
        assertEquals(expectedEpochMillis, result.getTimeInMillis(), "Zero seconds must result in epoch time 0");
    }

    /* -------------------------------------------------------------
     * Parameterised tests – VALID CONVERSIONS (basic seconds)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validBasicConversions")
    void toCalendar_validBasicConversions(String description, Object from, String converterName, long expectedMillis, String expectedTimeZoneId) {
        configureMock(converterName);
        Calendar cal = DoubleConversions.toCalendar(from, mockConverter);
        assertNotNull(cal, "Calendar must not be null");
        assertEquals(TimeZone.getTimeZone(expectedTimeZoneId), cal.getTimeZone(), "Time‑zone must match the one supplied by the converter");
        assertEquals(expectedMillis, cal.getTimeInMillis(), "Epoch milliseconds must be calculated correctly");
    }

    /* -------------------------------------------------------------
     * Parameterised tests – EDGE CASE DOUBLE VALUES
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("edgeCaseDoubleValues")
    void toCalendar_edgeCaseDoubleValues(String description, Object from, String converterName, long expectedMillis, String expectedTimeZoneId) {
        configureMock(converterName);
        Calendar cal = DoubleConversions.toCalendar(from, mockConverter);
        assertNotNull(cal);
        assertEquals(TimeZone.getTimeZone(expectedTimeZoneId), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    /* -------------------------------------------------------------
     * Parameterised tests – SUB‑MILLISECOND ROUNDING
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("subMillisecondRounding")
    void toCalendar_subMillisecondRounding(String description, Object from, String converterName, long expectedMillis, String expectedTimeZoneId) {
        configureMock(converterName);
        Calendar cal = DoubleConversions.toCalendar(from, mockConverter);
        assertNotNull(cal);
        assertEquals(TimeZone.getTimeZone(expectedTimeZoneId), cal.getTimeZone());
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    /* -------------------------------------------------------------
     * Parameterised tests – TIME‑ZONE HANDLING
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("timeZoneHandling")
    void toCalendar_timeZoneHandling(String description, Object from, String converterName, long expectedMillis, String expectedTimeZoneId) {
        configureMock(converterName);
        Calendar cal = DoubleConversions.toCalendar(from, mockConverter);
        assertNotNull(cal);
        assertEquals(TimeZone.getTimeZone(expectedTimeZoneId), cal.getTimeZone(), "Calendar must be created with the TimeZone supplied by the Converter");
        assertEquals(expectedMillis, cal.getTimeInMillis());
    }

    /* -------------------------------------------------------------
     * Parameterised tests – INVALID INPUT TYPES (expect exceptions)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidInputTypes")
    void toCalendar_invalidInputTypes(String description, Object from, String converterName, Class<? extends Throwable> expectedException) {
        // For the "null" converter case we pass a literal null; otherwise configure the mock.
        if (!"null".equals(converterName)) {
            configureMock(converterName);
        }
        Converter usedConverter = "null".equals(converterName) ? null : mockConverter;
        Throwable thrown = assertThrows(expectedException, () -> DoubleConversions.toCalendar(from, usedConverter), "Expected " + expectedException.getSimpleName());
        // No further assertions – the type of exception is sufficient.
    }
}
