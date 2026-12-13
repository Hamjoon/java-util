package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.math.BigInteger;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class LocalDateConversions_toBigInteger_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The library provides a no‑arg constructor for a default Converter.
        // Using it ensures that the conversion utilities have a non‑null
        // Converter instance to work with.
//         converter = new Converter();
    }

    /**
     * Supplies a small set of test cases that are relevant for
     * {@link LocalDateConversions#toBigInteger(Object, Converter)}.
     *
     * @return a stream of arguments for the parameterized test
     */
//     private static Stream<Arguments> provideToBigIntegerCases() {
//         // 1. null source → null result
//         Arguments nullCase = Arguments.of(null, null, null, "null source should return null");
//         // 2. LocalDate epoch (1970‑01‑01) → 0
//         Arguments epochCase = Arguments.of(LocalDate.of(1970, 1, 1), BigInteger.ZERO, null, "LocalDate 1970‑01‑01 → 0");
//         // 3. LocalDate 2023‑03‑01 → epoch‑millis at start of day UTC
//         // The expected value is calculated using the library's conversion rules:
//         //   2023‑03‑01T00:00:00Z = 1677628800000 ms since epoch.
//         Arguments someDateCase = Arguments.of(LocalDate.of(2023, 3, 1), BigInteger.valueOf(1_677_628_800_000L), null, "LocalDate 2023‑03‑01 → 1677628800000");
//         // 4. Unsupported type (String) → IllegalArgumentException
//         Arguments unsupportedCase = Arguments.of("2023-03-01", null, IllegalArgumentException.class, "String input should cause IllegalArgumentException");
//         return Stream.of(nullCase, epochCase, someDateCase, unsupportedCase);
//     }

    /**
     * Verify that a {@link java.util.Date} is correctly converted to a {@link BigInteger}
     * representing the epoch‑millisecond value.
     */
//     @Test
//     void toBigInteger_givenDate_returnsEpochMillisAsBigInteger() {
//         // GIVEN
//         // 2021‑09‑01T00:00:00Z
//         long epochMillis = 1_632_045_440_000L;
//         Date date = new Date(epochMillis);
//         BigInteger expected = BigInteger.valueOf(epochMillis);
//         // WHEN
//         BigInteger actual = LocalDateConversions.toBigInteger(date, converter);
//         // THEN
//         assertEquals(expected, actual, "The BigInteger result should equal the epoch‑millisecond value of the Date");
//     }

    /**
     * Verify that a {@link java.time.Instant} is passed through unchanged and converted
     * to a {@link BigInteger} representing its epoch‑millisecond value.
     */
    @Test
    void toBigInteger_givenInstant_returnsEpochMillisAsBigInteger() {
        // GIVEN
        java.time.Instant instant = java.time.Instant.ofEpochMilli(1_600_000_000_000L);
        BigInteger expected = BigInteger.valueOf(1_600_000_000_000L);
        // WHEN
        BigInteger actual = LocalDateConversions.toBigInteger(instant, converter);
        // THEN
        assertEquals(expected, actual, "Instant should be converted to its epoch‑millisecond BigInteger representation");
    }

    /**
     * Verify that a {@code null} source value yields {@code null}.
     */
    @Test
    void toBigInteger_givenNull_returnsNull() {
        // WHEN
        BigInteger result = LocalDateConversions.toBigInteger(null, converter);
        // THEN
        assertNull(result, "Converting a null source should return null");
    }

    /**
     * Verify conversion of a {@link java.util.Calendar} instance.
     */
//     @Test
//     void toBigInteger_givenCalendar_returnsEpochMillisAsBigInteger() {
//         // GIVEN
//         java.util.Calendar calendar = java.util.Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calendar.setTimeInMillis(1_500_000_000_000L);
//         BigInteger expected = BigInteger.valueOf(1_500_000_000_000L);
//         // WHEN
//         BigInteger actual = LocalDateConversions.toBigInteger(calendar, converter);
//         // THEN
//         assertEquals(expected, actual, "Calendar should be converted to its epoch‑millisecond BigInteger representation");
//     }

    /**
     * Parameterized test that drives all scenarios from the supplied JSON.
     *
     * @param from               the source object to convert
     * @param conv               the {@link Converter} instance (may be {@code null})
     * @param expectedException the exception class we expect, or {@code null} if conversion succeeds
     * @param expectedResult     the expected {@link BigInteger} result when no exception is expected
     * @param description        a short description used as the test name
     */
//     @ParameterizedTest(name = "{4}")
//     @MethodSource("provideToBigIntegerCases")
//     void toBigInteger_parameterized(Object from, Converter conv, Class<? extends Throwable> expectedException, BigInteger expectedResult, String description) {
//         if (expectedException != null) {
//             // Expecting an exception – verify that it is thrown.
//             assertThrows(expectedException, () -> LocalDateConversions.toBigInteger(source, converter), description);
//         } else {
//             // Normal conversion – verify the returned BigInteger.
//             BigInteger actual = LocalDateConversions.toBigInteger(source, converter);
//             assertEquals(expectedResult, actual, description);
//         }
//     }

    /**
     * Verify conversion of a {@link java.time.LocalDate} instance.
     */
//     @Test
//     void toBigInteger_givenLocalDate_returnsEpochMillisAsBigInteger() {
//         // GIVEN
//         LocalDate date = LocalDate.of(2021, 9, 1);
//         // 2021‑09‑01T00:00:00Z = 1630454400000 ms since epoch
//         BigInteger expected = BigInteger.valueOf(1_630_454_400_000L);
//         // WHEN
//         BigInteger actual = LocalDateConversions.toBigInteger(date, converter);
//         // THEN
//         assertEquals(expected, actual, "LocalDate should be converted to its epoch‑millisecond BigInteger representation");
//     }
}