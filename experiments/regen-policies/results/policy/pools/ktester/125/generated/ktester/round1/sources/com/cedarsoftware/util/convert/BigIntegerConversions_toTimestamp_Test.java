package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toTimestamp_Test {

    /**
     * Shared {@code Converter} used by all test methods.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class provides a no‑arg constructor that uses default options.
//         converter = new Converter();
    }

    /**
     * Supplies successful conversion test data.
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        ZoneId systemZone = ZoneId.systemDefault();
        // 1. Passing a java.sql.Timestamp should return an identical Timestamp instance.
        Timestamp tsInput = Timestamp.valueOf("2023-03-15 12:34:56.123");
        Timestamp tsExpected1 = Timestamp.valueOf("2023-03-15 12:34:56.123");
        // 2. java.util.Date → Timestamp
        Date date2022 = Date.from(Instant.parse("2022-01-01T00:00:00Z"));
        Timestamp tsExpected2 = Timestamp.from(date2022.toInstant());
        // 3. Instant → Timestamp
        Instant instant1999 = Instant.parse("1999-12-31T23:59:59Z");
        Timestamp tsExpected3 = Timestamp.from(instant1999);
        // 4. LocalDateTime → Timestamp (system default zone)
        LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
        Timestamp tsExpected4 = Timestamp.from(ldt.atZone(systemZone).toInstant());
        // 5. LocalDate → Timestamp (midnight, system default zone)
        LocalDate ld = LocalDate.of(2020, 2, 29);
        Timestamp tsExpected5 = Timestamp.from(ld.atStartOfDay(systemZone).toInstant());
        // 6. ZonedDateTime → Timestamp
        ZonedDateTime zdt = ZonedDateTime.of(2019, 7, 4, 9, 15, 0, 0, ZoneId.of("America/New_York"));
        Timestamp tsExpected6 = Timestamp.from(zdt.toInstant());
        // 7. OffsetDateTime → Timestamp
        OffsetDateTime odt = OffsetDateTime.of(2018, 12, 31, 23, 59, 59, 0, ZoneOffset.ofHours(-5));
        Timestamp tsExpected7 = Timestamp.from(odt.toInstant());
        // 8. BigInteger (epoch seconds) → Timestamp
        // 2021‑06‑01T00:00:00Z
        BigInteger bi = new BigInteger("1622505600");
        Timestamp tsExpected8 = Timestamp.from(Instant.ofEpochSecond(bi.longValue()));
        // 9. BigDecimal with fractional seconds → Timestamp (nanosecond precision)
        BigDecimal bd = new BigDecimal("1622505600.123");
        long seconds = bd.longValue();
        int nanos = bd.remainder(BigDecimal.ONE).movePointRight(9).intValue();
        Timestamp tsExpected9 = Timestamp.from(Instant.ofEpochSecond(seconds, nanos));
        // 10. Calendar (UTC) → Timestamp
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Instant.parse("2021-08-01T12:00:00Z").toEpochMilli());
        Timestamp tsExpected10 = Timestamp.from(Instant.parse("2021-08-01T12:00:00Z"));
        // 11. Long (epoch millis) → Timestamp
        Long longMillis = Long.valueOf(Instant.parse("2000-01-01T00:00:00Z").toEpochMilli());
        Timestamp tsExpected11 = Timestamp.from(Instant.ofEpochMilli(longMillis));
        // 12. ISO‑8601 String → Timestamp
        String isoString = "2022-06-30T14:45:30Z";
        Timestamp tsExpected12 = Timestamp.from(Instant.parse(isoString));
        // 13. Very large Instant (upper bound test)
        Instant largeInstant = Instant.ofEpochSecond(Long.MAX_VALUE / 1_000_000_000L);
        Timestamp tsExpected13 = Timestamp.from(largeInstant);
        // 14. Negative epoch second (pre‑epoch test)
        Instant negativeInstant = Instant.ofEpochSecond(-1);
        Timestamp tsExpected14 = Timestamp.from(negativeInstant);
        return Stream.of(Arguments.of("Timestamp input returns identical Timestamp", tsInput, tsExpected1), Arguments.of("Date input returns equivalent Timestamp", date2022, tsExpected2), Arguments.of("Instant input returns equivalent Timestamp", instant1999, tsExpected3), Arguments.of("LocalDateTime input uses system default zone", ldt, tsExpected4), Arguments.of("LocalDate input uses midnight of system default zone", ld, tsExpected5), Arguments.of("ZonedDateTime input converts correctly", zdt, tsExpected6), Arguments.of("OffsetDateTime input converts correctly", odt, tsExpected7), Arguments.of("BigInteger epoch seconds converts correctly", bi, tsExpected8), Arguments.of("BigDecimal with fractional seconds converts correctly", bd, tsExpected9), Arguments.of("Calendar (UTC) input converts correctly", cal, tsExpected10), Arguments.of("Long epoch millis converts correctly", longMillis, tsExpected11), Arguments.of("ISO‑8601 String converts correctly", isoString, tsExpected12), Arguments.of("Very large Instant near upper bound converts correctly", largeInstant, tsExpected13), Arguments.of("Negative epoch second converts correctly", negativeInstant, tsExpected14));
    }

    /**
     * Supplies exception‑expecting test data.
     */
//     private static Stream<Arguments> provideExceptionScenarios() {
//         // 1. Null source object – should throw NullPointerException (as per JSON spec)
//         Object nullSource = null;
//         // 2. Unsupported Boolean type – should throw ConversionException
//         Boolean bool = Boolean.TRUE;
//         // 3. Null Converter – should throw NullPointerException
//         Instant someInstant = Instant.parse("2022-01-01T00:00:00Z");
//         // 4. Unsupported Double type – should throw ConversionException
//         Double dbl = Double.valueOf(123.456);
//         // 5. Malformed ISO‑8601 string – should throw ConversionException (wrapped DateTimeParseException)
//         String malformed = "2022-13-40T25:61:61Z";
//         // 6. Instant far beyond Timestamp range – should throw DateTimeException when Timestamp.from is invoked
//         Instant outOfRange = Instant.ofEpochSecond(Long.MAX_VALUE);
//         return Stream.of(Arguments.of("Null source should cause NullPointerException", nullSource, converter, NullPointerException.class), Arguments.of("Unsupported Boolean type should cause ConversionException", bool, converter, ConversionException.class), Arguments.of("Null Converter should cause NullPointerException", someInstant, null, NullPointerException.class), Arguments.of("Unsupported Double type should cause ConversionException", dbl, converter, ConversionException.class), Arguments.of("Malformed ISO‑8601 string should cause ConversionException", malformed, converter, ConversionException.class), Arguments.of("Instant beyond Timestamp range should cause DateTimeException", outOfRange, converter, DateTimeException.class));
//     }

    @Test
    void toTimestamp_fromInstant_returnsEquivalentTimestamp() {
        // GIVEN
        Instant now = Instant.now();
        // WHEN
        Timestamp ts = BigIntegerConversions.toTimestamp(now, converter);
        // THEN
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(now.toEpochMilli(), ts.getTime(), "Timestamp milliseconds must match the original Instant");
    }

    @Test
    void toTimestamp_fromDate_returnsEquivalentTimestamp() {
        // GIVEN
        Date now = new Date();
        // WHEN
        Timestamp ts = BigIntegerConversions.toTimestamp(now, converter);
        // THEN
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(now.getTime(), ts.getTime(), "Timestamp milliseconds must match the original Date");
    }

    @Test
    void toTimestamp_fromLongTreatsValueAsEpochMilli() {
        // GIVEN
        long epochMilli = 1_632_000_000_000L;
        Long source = Long.valueOf(epochMilli);
        // WHEN
        Timestamp ts = BigIntegerConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(epochMilli, ts.getTime(), "Timestamp should represent the supplied epoch‑millisecond value");
    }

    @Test
    void toTimestamp_fromBigIntegerTreatsValueAsEpochMilli() {
        // GIVEN
        long epochMilli = 1_632_000_000_000L;
        java.math.BigInteger source = java.math.BigInteger.valueOf(epochMilli);
        // WHEN
        Timestamp ts = BigIntegerConversions.toTimestamp(source, converter);
        // THEN
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(epochMilli, ts.getTime(), "Timestamp should represent the supplied epoch‑millisecond value from BigInteger");
    }

    @Test
    void toTimestamp_fromNull_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        Timestamp ts = BigIntegerConversions.toTimestamp(source, converter);
        // THEN
        assertNull(ts, "Converting a null source should yield a null Timestamp");
    }

    /**
     * Parameterised test covering all successful conversion scenarios.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSuccessfulConversions")
    void testToTimestamp_success(String description, Object from, Timestamp expected) {
        // WHEN
        Timestamp actual = BigIntegerConversions.toTimestamp(from, converter);
        // THEN
        assertNotNull(actual, "Resulting Timestamp should not be null");
        assertEquals(expected.getTime(), actual.getTime(), () -> "Timestamp value mismatch for case: " + description);
        // also verify nanos part for sub‑second precision where applicable
        assertEquals(expected.getNanos(), actual.getNanos(), () -> "Timestamp nanos mismatch for case: " + description);
    }

    /**
     * Parameterised test covering all scenarios that should result in an exception.
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideExceptionScenarios")
    void testToTimestamp_exceptions(String description, Object from, Converter conv, Class<? extends Throwable> expectedException) {
        // WHEN / THEN
        assertThrows(expectedException, () -> BigIntegerConversions.toTimestamp(from, conv), () -> "Expected " + expectedException.getSimpleName() + " for case: " + description);
    }
}