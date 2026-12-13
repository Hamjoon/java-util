package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.util.Date;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import java.time.DateTimeException;
// import java.time.DateTimeParseException;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class BigDecimalConversions_toTimestamp_Test {

    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Use default options – no special configuration required for these tests
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    /**
     * Helper to create a default Converter instance without needing a concrete
     *  ConverterOptions implementation.
     */
    private static Converter createConverter() {
        ConverterOptions options = new ConverterOptions() {
        };
        return new Converter(options);
    }

    /* --------------------------------------------------------------------- */
    private static Stream<Arguments> provideFromTimestampDirectly() {
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56.789");
        return Stream.of(Arguments.of("When the source object is already a java.sql.Timestamp, toTimestamp should return the same instance (value equality).", ts, ts));
    }

    private static Stream<Arguments> provideFromLongEpochMillis() {
        return Stream.of(Arguments.of("Long 0L should map to the epoch Timestamp.", 0L, Timestamp.valueOf("1970-01-01 00:00:00.0")), Arguments.of("Long.MAX_VALUE should be converted without overflow.", Long.MAX_VALUE, Timestamp.from(Instant.ofEpochMilli(Long.MAX_VALUE))));
    }

    private static Stream<Arguments> provideFromIsoString() {
        return Stream.of(Arguments.of("ISO‑8601 UTC string should be parsed correctly.", "2022-12-31T23:59:59.999Z", Timestamp.valueOf("2022-12-31 23:59:59.999")), Arguments.of("Non‑ISO but common datetime string should be parsed.", "2022-12-31 23:59:59", Timestamp.valueOf("2022-12-31 23:59:59.0")));
    }

    @Test
    void toTimestamp_fromDate_returnsEquivalentTimestamp() {
        // 2021‑06‑01T12:00:00Z
        long epochMillis = 1_622_548_800_000L;
        Date date = new Date(epochMillis);
        Timestamp ts = BigDecimalConversions.toTimestamp(date, converter);
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(epochMillis, ts.getTime(), "Timestamp milliseconds should match the original Date milliseconds");
    }

    @Test
    void toTimestamp_fromInstant_returnsEquivalentTimestamp() {
        // 2021‑06‑01T12:00:00Z
        long epochMillis = 1_622_548_800_000L;
        Instant instant = Instant.ofEpochMilli(epochMillis);
        Timestamp ts = BigDecimalConversions.toTimestamp(instant, converter);
        assertNotNull(ts, "Timestamp should not be null");
        assertEquals(epochMillis, ts.getTime(), "Timestamp milliseconds should match the original Instant milliseconds");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideFromTimestampDirectly")
    void toTimestamp_fromTimestampDirectly(String description, Timestamp input, Timestamp expected) {
        Timestamp actual = BigDecimalConversions.toTimestamp(input, createConverter());
        assertEquals(expected, actual, description);
    }

    @Test
    void toTimestamp_fromInstantEpochZero() {
        Instant instant = Instant.EPOCH;
        Timestamp expected = Timestamp.valueOf("1970-01-01 00:00:00.0");
        Timestamp actual = BigDecimalConversions.toTimestamp(instant, createConverter());
        assertEquals(expected, actual, "Instant representing the epoch must be converted to the correct Timestamp.");
    }

    @Test
    void toTimestamp_fromDateWithMillis() {
        // 2021-06-01 12:00:00.123 UTC
        Date date = new Date(1_622_548_800_123L);
        Timestamp expected = Timestamp.valueOf("2021-06-01 12:00:00.123");
        Timestamp actual = BigDecimalConversions.toTimestamp(date, createConverter());
        assertEquals(expected, actual, "Date with milliseconds should be converted preserving the instant.");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideFromLongEpochMillis")
    void toTimestamp_fromLongEpochMillis(String description, Long input, Timestamp expected) {
        Timestamp actual = BigDecimalConversions.toTimestamp(input, createConverter());
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideFromIsoString")
    void toTimestamp_fromIsoString(String description, String input, Timestamp expected) {
        Timestamp actual = BigDecimalConversions.toTimestamp(input, createConverter());
        assertEquals(expected, actual, description);
    }

    @Test
    void toTimestamp_fromLocalDateTime() {
        // Assuming the system default zone is UTC for deterministic results
        LocalDateTime ldt = LocalDateTime.of(2020, 5, 20, 15, 30, 45, 123_000_000);
        Timestamp expected = Timestamp.valueOf("2020-05-20 15:30:45.123");
        Timestamp actual = BigDecimalConversions.toTimestamp(ldt, createConverter());
        assertEquals(expected, actual, "LocalDateTime should be interpreted as UTC and converted correctly.");
    }

    @Test
    void toTimestamp_fromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2020, 5, 20, 15, 30, 45, 123_000_000, ZoneOffset.ofHours(2));
        // UTC = offset -2h
        Timestamp expected = Timestamp.valueOf("2020-05-20 13:30:45.123");
        Timestamp actual = BigDecimalConversions.toTimestamp(odt, createConverter());
        assertEquals(expected, actual, "OffsetDateTime with +02:00 offset should be converted to UTC Timestamp.");
    }

    @Test
    void toTimestamp_fromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 1, 1, 0, 0, 0, 0, ZoneId.of("America/New_York"));
        // New York is UTC‑5 in winter, so the UTC instant is 05:00
        Timestamp expected = Timestamp.valueOf("2021-01-01 05:00:00.0");
        Timestamp actual = BigDecimalConversions.toTimestamp(zdt, createConverter());
        assertEquals(expected, actual, "ZonedDateTime in America/New_York should be converted to equivalent UTC Timestamp.");
    }

    @Test
    void toTimestamp_nullInput_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toTimestamp(null, createConverter()), "Passing a null source object should result in a NullPointerException.");
    }

    @Test
    void toTimestamp_invalidType_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(Boolean.TRUE, createConverter()), "Unsupported source type should cause IllegalArgumentException.");
    }

    @Test
    void toTimestamp_nullConverter_throwsNullPointerException() {
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56.789");
        assertThrows(NullPointerException.class, () -> BigDecimalConversions.toTimestamp(ts, null), "When the Converter argument is null, toTimestamp should throw NullPointerException.");
    }

//     @Test
//     void toTimestamp_unparsableString_throwsDateTimeParseException() {
//         assertThrows(DateTimeParseException.class, () -> BigDecimalConversions.toTimestamp("not-a-valid-date", createConverter()), "An unparsable string must cause DateTimeParseException.");
//     }

    @Test
    void toTimestamp_numericOverflow_throwsDateTimeException() {
        // far beyond Instant range
        BigDecimal huge = new BigDecimal("1E30");
        assertThrows(DateTimeException.class, () -> BigDecimalConversions.toTimestamp(huge, createConverter()), "A numeric value far outside Instant range should trigger DateTimeException.");
    }

    @Test
    void toTimestamp_nanDouble_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(Double.NaN, createConverter()), "Double.NaN cannot be interpreted as an instant and must result in IllegalArgumentException.");
    }

    @Test
    void toTimestamp_unsupportedTemporal_throwsIllegalArgumentException() {
        LocalTime lt = LocalTime.of(12, 34, 56);
        assertThrows(IllegalArgumentException.class, () -> BigDecimalConversions.toTimestamp(lt, createConverter()), "Temporal types lacking a date component should raise IllegalArgumentException.");
    }

//     @Test
//     void toTimestamp_emptyString_throwsDateTimeParseException() {
//         assertThrows(DateTimeParseException.class, () -> BigDecimalConversions.toTimestamp("", createConverter()), "An empty string must cause a parsing exception.");
//     }
}