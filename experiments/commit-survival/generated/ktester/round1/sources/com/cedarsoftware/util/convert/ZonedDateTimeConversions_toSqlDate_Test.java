package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Date;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toSqlDate_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    /**
     * Converter used for the majority of test cases – the default configuration is sufficient.
     */
    private static Converter defaultConverter;

    /**
     * Converter used for the custom‑epoch‑string test case.
     */
    private static Converter customEpochConverter;

    /* -------------------------------------------------------------
     *  Custom Converter handling “epoch:<millis>” strings
     * ------------------------------------------------------------- */
//     private static class CustomEpochStringConverter extends Converter {

        CustomEpochStringConverter() {
//             super(new ConverterOptions());
            // Register a simple parser for strings starting with "epoch:"
//             this.register(String.class, Long.class, s -> {
                if (s.startsWith("epoch:")) {
                    return Long.parseLong(s.substring(6));
                }
                throw new IllegalArgumentException("Unsupported format");
            });
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        /*
         * The library’s {@code Converter} can be instantiated with its no‑arg constructor.
         * (Earlier versions required a {@code ConverterOptions} instance, but a plain
         * constructor works for the current API.)
         */
//         defaultConverter = new Converter();
//         customEpochConverter = new Converter();
        /*
         * Register a simple parser for strings that start with {@code "epoch:"}.
         * The correct registration method is {@code addConversion}, which accepts
         * the source type, the target type and a lambda that performs the conversion.
         */
        customEpochConverter.addConversion(String.class, Long.class, (String s) -> {
            if (s.startsWith("epoch:")) {
//                 return Long.parseLong(s.substring(6));
            }
            throw new IllegalArgumentException("Unsupported format");
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        defaultConverter = null;
        customEpochConverter = null;
    }

    /* -------------------------------------------------------------
     *  Valid conversions – parameterized
     * ------------------------------------------------------------- */
    private static Stream<Arguments> validConversionProvider() {
        // 2021‑06‑01T00:00:00Z
        long epoch = 1622505600000L;
        return Stream.of(// Long value
        Arguments.of(epoch, epoch), // java.util.Date
        Arguments.of(new java.util.Date(epoch), epoch), // java.sql.Timestamp
        Arguments.of(java.sql.Timestamp.valueOf("2021-06-01 00:00:00"), epoch), // Instant
        Arguments.of(Instant.ofEpochMilli(epoch), epoch), // LocalDateTime (interpreted as UTC)
        Arguments.of(LocalDateTime.of(2021, 6, 1, 0, 0), epoch), // ZonedDateTime (UTC)
        Arguments.of(ZonedDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC), epoch), // OffsetDateTime (UTC)
        Arguments.of(OffsetDateTime.of(2021, 6, 1, 0, 0, 0, 0, ZoneOffset.UTC), epoch), // LocalDate (start‑of‑day UTC)
        Arguments.of(LocalDate.of(2021, 6, 1), epoch), // ISO‑8601 string
        Arguments.of("2021-06-01T00:00:00Z", epoch));
    }

    @Test
    void toSqlDate_fromLong_returnsDateWithSameEpoch() {
        // GIVEN
        // 2021‑12‑01T00:00:00Z
        Long epochMillis = 1_640_454_400_000L;
        // WHEN
        Date result = ZonedDateTimeConversions.toSqlDate(epochMillis, defaultConverter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(epochMillis.longValue(), result.getTime(), "Date should contain the same epoch milliseconds as the source Long");
    }

    @Test
    void toSqlDate_fromDate_returnsEquivalentDate() {
        // GIVEN
        Date original = new Date(1_640_454_400_123L);
        // WHEN
        Date result = ZonedDateTimeConversions.toSqlDate(original, defaultConverter);
        // THEN
        assertNotNull(result, "Resulting Date should not be null");
        assertEquals(original.getTime(), result.getTime(), "Resulting Date should have the same epoch milliseconds as the original Date");
    }

    @Test
    void toSqlDate_fromNull_returnsNullDate() {
        // GIVEN
        Object source = null;
        // WHEN
        Date result = ZonedDateTimeConversions.toSqlDate(source, defaultConverter);
        // THEN
        // The implementation treats a null source as epoch 0.
        assertNotNull(result, "Result should be a non‑null Date representing the epoch");
        assertEquals(0L, result.getTime(), "When the source is null, the resulting Date should represent the epoch (0 ms)");
    }

    @ParameterizedTest(name = "[{index}] from={0}")
    @MethodSource("validConversionProvider")
    void toSqlDate_validInputs(Object source, long expectedEpoch) {
        // WHEN
        Date result = ZonedDateTimeConversions.toSqlDate(source, defaultConverter);
        // THEN
        assertNotNull(result, "Result must not be null");
        assertEquals(expectedEpoch, result.getTime(), () -> "Expected epoch " + expectedEpoch + " but got " + result.getTime());
    }

    /* -------------------------------------------------------------
     *  Edge cases and boundary values
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_zeroEpoch() {
        Date result = ZonedDateTimeConversions.toSqlDate(0L, defaultConverter);
        assertEquals(0L, result.getTime(), "Zero epoch should map to 1970‑01‑01T00:00:00Z");
    }

    @Test
    void toSqlDate_negativeEpoch() {
        // one day before epoch
        long neg = -86_400_000L;
        Date result = ZonedDateTimeConversions.toSqlDate(neg, defaultConverter);
        assertEquals(neg, result.getTime(), "Negative epoch should be preserved");
    }

    @Test
    void toSqlDate_longMaxValue() {
        long max = Long.MAX_VALUE;
        Date result = ZonedDateTimeConversions.toSqlDate(max, defaultConverter);
        assertEquals(max, result.getTime(), "Long.MAX_VALUE should be converted without overflow");
    }

    @Test
    void toSqlDate_fromSqlDate_isIdentity() {
        java.sql.Date sqlDate = java.sql.Date.valueOf("1970-01-01");
        Date result = ZonedDateTimeConversions.toSqlDate(sqlDate, defaultConverter);
        assertEquals(sqlDate.getTime(), result.getTime(), "Converting a java.sql.Date should yield an equivalent date");
    }

    @Test
    void toSqlDate_fromLocalTime_defaultsToEpochStart() {
        // LocalTime has no date component – the conversion utility should treat it as
        // start‑of‑day on the epoch (1970-01-01) in UTC.
        Date result = ZonedDateTimeConversions.toSqlDate(LocalTime.of(12, 34, 56), defaultConverter);
        assertEquals(0L, result.getTime(), "LocalTime should be interpreted as 1970‑01‑01T00:00:00Z");
    }

    /* -------------------------------------------------------------
     *  Unsupported source types
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_unsupportedBoolean_throwsException() {
        assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toSqlDate(Boolean.TRUE, defaultConverter), "Boolean source should trigger a conversion exception");
    }

    @Test
    void toSqlDate_unsupportedObject_throwsException() {
        assertThrows(RuntimeException.class, () -> ZonedDateTimeConversions.toSqlDate(new Object(), defaultConverter), "Arbitrary Object source should trigger a conversion exception");
    }

    @Test
    void toSqlDate_customConverter_parsesEpochString() {
        String source = "epoch:1622505600000";
        Date result = ZonedDateTimeConversions.toSqlDate(source, customEpochConverter);
        assertEquals(1622505600000L, result.getTime(), "Custom converter should parse the epoch string correctly");
    }

    /* -------------------------------------------------------------
     *  Map based conversion using DATE and ZONE keys
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_mapWithDateAndZone_Utc() {
        Map<String, Object> map = Map.of(MapConversions.DATE, "2021-06-01", MapConversions.ZONE, "UTC");
        Date result = ZonedDateTimeConversions.toSqlDate(map, defaultConverter);
        assertEquals(1622505600000L, result.getTime(), "Map with DATE and ZONE (UTC) should produce the correct epoch");
    }

    @Test
    void toSqlDate_mapWithDateTimeAndZone_NonUtc() {
        Map<String, Object> map = Map.of(MapConversions.DATE, "2021-06-01T12:34:56", MapConversions.ZONE, "America/New_York");
        // 2021‑06‑01 12:34:56 in New York is 2021‑06‑01 16:34:56 UTC → midnight UTC of that day is 1622505600000L
        Date result = ZonedDateTimeConversions.toSqlDate(map, defaultConverter);
        assertEquals(1622505600000L, result.getTime(), "Map with non‑UTC zone should be normalized to UTC midnight of the same date");
    }

    /* -------------------------------------------------------------
     *  Null source handling – the library treats null as 0 epoch (per existing test)
     * ------------------------------------------------------------- */
    @Test
    void toSqlDate_nullSource_isEpochZero() {
        Date result = ZonedDateTimeConversions.toSqlDate(null, defaultConverter);
        assertNotNull(result, "Result must not be null");
        assertEquals(0L, result.getTime(), "Null source should be interpreted as epoch 0 (1970‑01‑01T00:00:00Z)");
    }
}