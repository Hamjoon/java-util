package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.Date;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toDouble_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The library requires a {@link ConverterOptions} instance for construction.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but nulling the reference helps the GC.
        converter = null;
    }

    /**
     * Helper that mirrors the expected behaviour of {@code InstantConversions.toDouble}.
     */
    private static double epochMilliAsDouble(Instant instant) {
        return (double) instant.toEpochMilli();
    }

    /**
     * Helper that mirrors the expected behaviour of {@code InstantConversions.toDouble}.
     */
    private static double epochSecondAsDouble(Instant instant) {
        return (double) instant.getEpochSecond();
    }

    /* --------------------------------------------------------------
     *  Parameterised tests for the "toDouble_fromInstant" group
     * -------------------------------------------------------------- */
    private static Stream<Arguments> provideInstantsForToDouble() {
        return Stream.of(// Instant representing the epoch → 0.0
        Arguments.of(Instant.ofEpochSecond(0), 0.0), // A concrete instant parsed from ISO‑8601 → epoch seconds as double
        Arguments.of(Instant.parse("2021-06-01T00:00:00Z"), 1622505600.0));
    }

    @Test
    void toDouble_givenInstant_returnsEpochMilliAsDouble() {
        Instant instant = Instant.ofEpochMilli(1_234_567_890L);
        double actual = LocalDateTimeConversions.toDouble(instant, converter);
        double expected = epochMilliAsDouble(instant);
        assertEquals(expected, actual, "Conversion from Instant should yield its epoch‑millis as double");
    }

    @Test
    void toDouble_givenDate_returnsEpochMilliAsDouble() {
        Instant instant = Instant.ofEpochMilli(9_876_543_210L);
        Date date = Date.from(instant);
        double actual = LocalDateTimeConversions.toDouble(date, converter);
        double expected = epochMilliAsDouble(instant);
        assertEquals(expected, actual, "Conversion from java.util.Date should yield its epoch‑millis as double");
    }

    @Test
    void toDouble_givenLocalDateTime_returnsEpochMilliAsDouble() {
        // LocalDateTime is zone‑less; we treat it as UTC for the purpose of this test.
        Instant instant = Instant.ofEpochMilli(555_555_555L);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        double actual = LocalDateTimeConversions.toDouble(ldt, converter);
        double expected = epochMilliAsDouble(instant);
        assertEquals(expected, actual, "Conversion from LocalDateTime (UTC) should yield its epoch‑millis as double");
    }

    @Test
    void toDouble_givenLongEpochMilli_returnsEpochMilliAsDouble() {
        Long epochMilli = 42_000L;
        double actual = LocalDateTimeConversions.toDouble(epochMilli, converter);
        double expected = epochMilli.doubleValue();
        assertEquals(expected, actual, "Conversion from Long epoch‑millis should yield the same value as double");
    }

    @Test
    void toDouble_givenNull_returnsZero() {
        double actual = LocalDateTimeConversions.toDouble(null, converter);
        assertEquals(0.0, actual, "Null source should be converted to 0.0 for primitive double");
    }

    @ParameterizedTest(name = "[{index}] toDouble(Instant) should return {1}")
    @MethodSource("provideInstantsForToDouble")
    void toDouble_givenInstant_returnsExpectedDouble(Instant instant, double expected) {
        double actual = LocalDateTimeConversions.toDouble(instant, converter);
        assertEquals(expected, actual, () -> "Instant " + instant + " should be converted to its epoch seconds as double");
    }

    /* --------------------------------------------------------------
     *  Additional explicit tests (not covered by the JSON but useful)
     * -------------------------------------------------------------- */
    @Test
    void toDouble_givenDate_returnsEpochSecondAsDouble() {
        Instant instant = Instant.ofEpochSecond(9_876_543L);
        Date date = Date.from(instant);
        double actual = LocalDateTimeConversions.toDouble(date, converter);
        double expected = epochSecondAsDouble(instant);
        assertEquals(expected, actual, "Conversion from java.util.Date should yield its epoch seconds as double");
    }

    @Test
    void toDouble_givenLocalDateTime_returnsEpochSecondAsDouble() {
        // LocalDateTime is zone‑less; we treat it as UTC for the purpose of this test.
        Instant instant = Instant.ofEpochSecond(555_555L);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        double actual = LocalDateTimeConversions.toDouble(ldt, converter);
        double expected = epochSecondAsDouble(instant);
        assertEquals(expected, actual, "Conversion from LocalDateTime (UTC) should yield its epoch seconds as double");
    }

    @Test
    void toDouble_givenLongEpochMilli_returnsEpochSecondAsDouble() {
        // The method ultimately converts the Long to an Instant, then to epoch seconds.
        // 42 seconds
        Long epochMilli = 42_000L;
        double actual = LocalDateTimeConversions.toDouble(epochMilli, converter);
        // convert milliseconds to seconds
        double expected = epochMilli / 1000.0;
        assertEquals(expected, actual, "Conversion from Long epoch‑millis should yield epoch seconds as double");
    }

    /* --------------------------------------------------------------
     *  Test for the "toDouble_nullFrom" group – expecting NPE
     * -------------------------------------------------------------- */
    @Test
    void toDouble_givenNull_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toDouble(null, converter), "Passing a null source object should cause a NullPointerException");
    }
}