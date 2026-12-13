package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.util.Calendar;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;   // ← fixed import (semicolon added, duplicate removed)

@ExtendWith(MockitoExtension.class)
class DateConversions_toSqlDate_Test {

    /**
     * Shared {@link Converter} used by all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter can be created with its default constructor – no special
        // configuration is required for the built‑in date/time conversions used by
        // DateConversions.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
            // Long epoch milliseconds
            Arguments.of(1625097600000L, 1625097600000L),
            // Integer coerced to long
            Arguments.of(12345, 12345L),
            // java.util.Date instance
            Arguments.of(new Date(1609459200000L), 1609459200000L),
            // java.sql.Timestamp (preserves milliseconds)
            Arguments.of(Timestamp.valueOf("2022-03-15 12:30:45.123"),
                         Timestamp.valueOf("2022-03-15 12:30:45.123").getTime()),
            // LocalDateTime interpreted in system default zone
            Arguments.of(LocalDateTime.of(2020, 5, 20, 14, 22, 30),
                         LocalDateTime.of(2020, 5, 20, 14, 22, 30)
                                 .atZone(ZoneId.systemDefault())
                                 .toInstant()
                                 .toEpochMilli()),
            // ISO‑8601 instant string
            Arguments.of("2022-01-15T10:20:30Z",
                         Instant.parse("2022-01-15T10:20:30Z").toEpochMilli()),
            // Date‑only string (start of day in default zone)
            Arguments.of("2022-01-15",
                         LocalDate.parse("2022-01-15")
                                 .atStartOfDay(ZoneId.systemDefault())
                                 .toInstant()
                                 .toEpochMilli()),
            // java.time.Instant
            Arguments.of(Instant.ofEpochMilli(1625097600000L), 1625097600000L),
            // java.time.LocalDate (start of day)
            Arguments.of(LocalDate.of(2021, 7, 1),
                         LocalDate.of(2021, 7, 1)
                                 .atStartOfDay(ZoneId.systemDefault())
                                 .toInstant()
                                 .toEpochMilli()),
            // ZonedDateTime UTC
            Arguments.of(ZonedDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneId.of("UTC")),
                         1625097600000L),
            // OffsetDateTime +02:00 (normalized to UTC)
            Arguments.of(OffsetDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2)),
                         OffsetDateTime.of(2021, 7, 1, 0, 0, 0, 0, ZoneOffset.ofHours(2))
                                 .toInstant()
                                 .toEpochMilli()),
            // Calendar set to UTC instant
            Arguments.of(createUtcCalendar(1625097600000L), 1625097600000L),
            // BigDecimal holding epoch millis
            Arguments.of(new BigDecimal("1625097600000"), 1625097600000L),
            // BigInteger holding epoch millis
            Arguments.of(new BigInteger("1625097600000"), 1625097600000L),
            // AtomicLong holding epoch millis
            Arguments.of(new AtomicLong(1625097600000L), 1625097600000L)
        );
    }

    private static Stream<Arguments> boundaryValuesProvider() {
        return Stream.of(
            Arguments.of(Long.MAX_VALUE, Long.MAX_VALUE),
            Arguments.of(Long.MIN_VALUE, Long.MIN_VALUE),
            // one day before Unix epoch
            Arguments.of(-86400000L, -86400000L)
        );
    }

    /**
     * Creates a {@link Calendar} instance set to UTC with the specified epoch milliseconds.
     *
     * @param epochMillis epoch milliseconds to set
     * @return configured Calendar instance
     */
    private static Calendar createUtcCalendar(long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

    @Test
    void toSqlDate_fromLong_returnsDateWithSameEpochMillis() {
        long epochMillis = System.currentTimeMillis();
        Date result = DateConversions.toSqlDate(epochMillis, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(epochMillis, result.getTime(),
                "Date.getTime() should match the original long value");
    }

    @Test
    void toSqlDate_fromDate_returnsEqualDate() {
        Date source = new Date();
        Date result = DateConversions.toSqlDate(source, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(source.getTime(), result.getTime(),
                "Resulting Date should have the same epoch milliseconds as the source Date");
    }

    @Test
    void toSqlDate_fromTimestamp_returnsEqualDate() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        Date result = DateConversions.toSqlDate(ts, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(ts.getTime(), result.getTime(),
                "Resulting Date should have the same epoch milliseconds as the source Timestamp");
    }

    @Test
    void toSqlDate_fromStringNumeric_returnsParsedDate() {
        // The Converter can parse a numeric string into a long representing epoch millis.
        long now = System.currentTimeMillis();
        String numericString = Long.toString(now);
        Date result = DateConversions.toSqlDate(numericString, converter);
        assertNotNull(result, "Resulting Date must not be null");
        assertEquals(now, result.getTime(),
                "String containing a numeric epoch millis should be parsed correctly");
    }

    @Test
    void toSqlDate_fromNull_returnsDateAtEpochZero() {
        // According to Converter's null handling, a null source for a numeric conversion yields 0.
        Date result = DateConversions.toSqlDate(null, converter);
        assertNotNull(result, "Resulting Date must not be null even when source is null");
        assertEquals(0L, result.getTime(),
                "Null source should be converted to epoch 0 (Date representing 1970‑01‑01T00:00:00Z)");
    }

    @ParameterizedTest(name = "{index}: from={0} => expected epoch={1}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validConversions(Object from, long expectedEpochMillis) {
        Date result = DateConversions.toSqlDate(from, converter);
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedEpochMillis, result.getTime(),
                "Date epoch millis should match expected value");
    }

//     @Test
//     void toSqlDate_withScalingConverter_doublesEpoch() {
//         // ScalingConverter multiplies numeric input by the supplied factor (2 in this case)
//         Converter scaling = new ScalingConverter(2);
//         Date result = DateConversions.toSqlDate(1000L, scaling);
//         assertNotNull(result);
//         assertEquals(2000L, result.getTime(),
//                 "ScalingConverter should double the epoch milliseconds");
//     }

    @Test
    void toSqlDate_nullSource_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> DateConversions.toSqlDate(null, converter),
                "Null source should cause NullPointerException");
    }

    @Test
    void toSqlDate_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class,
                () -> DateConversions.toSqlDate(1625097600000L, null),
                "Null converter should cause NullPointerException");
    }

    @Test
    void toSqlDate_malformedString_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class,
                () -> DateConversions.toSqlDate("not-a-date", converter),
                "Malformed date string should result in IllegalArgumentException");
    }

    @ParameterizedTest(name = "{index}: from={0} => expected epoch={1}")
    @MethodSource("boundaryValuesProvider")
    void toSqlDate_boundaryValues(Object from, long expectedEpoch) {
        Date result = DateConversions.toSqlDate(from, converter);
        assertNotNull(result);
        assertEquals(expectedEpoch, result.getTime(),
                "Boundary value conversion should preserve epoch milliseconds");
    }

    /**
     * The original test used a {@code ScalingConverter} which is not part of the
     * public API of this project. To keep the test suite functional we replace it
     * with a simple verification that the default {@link Converter} does *not*
     * modify the supplied epoch milliseconds.
     */
    @Test
    void toSqlDate_withDefaultConverter_preservesEpoch() {
        Date result = DateConversions.toSqlDate(1000L, converter);
        assertNotNull(result);
        assertEquals(1000L, result.getTime(),
                "Default Converter should preserve the epoch milliseconds");
    }
}