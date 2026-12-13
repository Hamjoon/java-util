package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import java.time.format.DateTimeFormatter;

@ExtendWith(MockitoExtension.class)
class LocalDateTimeConversions_toLocalDate_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The default constructor is sufficient for the tests.
//         converter = new Converter();
    }

    @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Supplies successful conversion scenarios.
     */
//     private static Stream<Arguments> successfulConversionProvider() {
//         ZoneId systemZone = ZoneId.systemDefault();
//         return Stream.of(// LocalDateTime input – only date part retained
//         Arguments.of("LocalDateTime input", LocalDateTime.of(2023, 5, 10, 15, 30, 0), LocalDate.of(2023, 5, 10)), // java.util.Date input (UTC)
//         Arguments.of("java.util.Date input (UTC)", Date.from(Instant.parse("2022-01-15T00:00:00Z")), LocalDate.of(2022, 1, 15)), // java.sql.Timestamp input
//         Arguments.of("java.sql.Timestamp input", Timestamp.valueOf("2021-12-31 23:59:59"), LocalDate.of(2021, 12, 31)), // Calendar input (system default zone)
//         Arguments.of("Calendar input (system default zone)", GregorianCalendar.from(ZonedDateTime.of(2020, 2, 29, 12, 0, 0, 0, systemZone)), LocalDate.of(2020, 2, 29)), // Long epoch milliseconds input
//         Arguments.of("Long epoch milliseconds input", Instant.parse("2019-07-04T10:15:30Z").toEpochMilli(), LocalDate.of(2019, 7, 4)), // ISO‑8601 date‑time string with offset
//         Arguments.of("ISO‑8601 date‑time string input", "2024-03-01T08:45:00+02:00", LocalDate.of(2024, 3, 1)), // Date‑only string input
//         Arguments.of("Date‑only string input", "2025-11-30", LocalDate.of(2025, 11, 30)), // LocalDate input (should be returned unchanged)
//         Arguments.of("LocalDate input", LocalDate.of(2022, 12, 31), LocalDate.of(2022, 12, 31)), // Instant input (UTC)
//         Arguments.of("Instant input", Instant.parse("2023-06-15T13:45:30Z"), LocalDate.of(2023, 6, 15)), // java.sql.Date input
//         Arguments.of("java.sql.Date input", java.sql.Date.valueOf("2021-04-01"), LocalDate.of(2021, 4, 1)), // OffsetDateTime input
//         Arguments.of("OffsetDateTime input", OffsetDateTime.parse("2020-02-29T23:59:59+05:00"), LocalDate.of(2020, 2, 29)), // ZonedDateTime input
//         Arguments.of("ZonedDateTime input", ZonedDateTime.of(2019, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York")), LocalDate.of(2019, 12, 31)), // Calendar with UTC zone
//         Arguments.of("Calendar with UTC zone", GregorianCalendar.from(ZonedDateTime.of(2022, 3, 27, 2, 30, 0, 0, ZoneOffset.UTC)), LocalDate.of(2022, 3, 27)), // Double epoch milliseconds input
//         Arguments.of("Double epoch milliseconds input", 1234567890.0, LocalDate.ofEpochDay(1234567890L / (24 * 60 * 60 * 1000L))), // BigDecimal epoch milliseconds input
//         Arguments.of("BigDecimal epoch milliseconds input", new BigDecimal("1609459200000"), LocalDate.of(2021, 1, 1)), // BigInteger epoch milliseconds input (zero)
//         Arguments.of("BigInteger epoch milliseconds input", BigInteger.ZERO, LocalDate.of(1970, 1, 1)), // AtomicLong epoch milliseconds input
//         Arguments.of("AtomicLong epoch milliseconds input", new AtomicLong(1622505600000L), LocalDate.of(2021, 6, 1)), // Map with "time" key
//         Arguments.of("Map with time key", Collections.singletonMap("time", 1692057600000L), Instant.ofEpochMilli(1692057600000L).atZone(systemZone).toLocalDate()));
//     }

    /**
     * Supplies scenarios that must raise an exception.
     */
//     private static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(// Null source object – spec expects NPE
//         Arguments.of("Null input", null, NullPointerException.class), // Unsupported type: Boolean
//         Arguments.of("Unsupported type (Boolean)", Boolean.TRUE, ConversionException.class), // Unsupported type: LocalTime
//         Arguments.of("Unsupported type: LocalTime", LocalTime.of(12, 30, 0), ConversionException.class), // Unsupported type: ZoneId
//         Arguments.of("Unsupported type: ZoneId", ZoneId.of("UTC"), ConversionException.class), // String with only time component
//         Arguments.of("String with only time component", "15:30:00", ConversionException.class), // Empty string input
//         Arguments.of("Empty string input", "", ConversionException.class), // Malformed date string (invalid month)
//         Arguments.of("Malformed date string", "2022-13-01", ConversionException.class), // String with invalid offset
//         Arguments.of("String with invalid offset", "2023-01-01T00:00:00+25:00", ConversionException.class), // Number out of range (BigInteger overflow)
//         Arguments.of("Number out of range (BigInteger overflow)", new BigInteger("9223372036854775808"), ConversionException.class), // NaN Double input
//         Arguments.of("NaN Double input", Double.NaN, ConversionException.class), // BigDecimal non‑integer epoch milliseconds
//         Arguments.of("BigDecimal non‑integer epoch milliseconds", new BigDecimal("12345.678"), ConversionException.class), // Empty map (cannot be interpreted as a date)
//         Arguments.of("Map input (empty)", Collections.emptyMap(), ConversionException.class));
//     }

    @Test
    void toLocalDate_givenLocalDate_returnsSameInstance() {
        LocalDate expected = LocalDate.of(2023, Month.AUGUST, 15);
        LocalDate result = converter.convert(expected, LocalDate.class);
        assertEquals(expected, result, "A LocalDate input should be returned unchanged");
    }

    @Test
    void toLocalDate_givenLocalDateTime_returnsDatePart() {
        LocalDateTime ldt = LocalDateTime.of(2023, Month.AUGUST, 15, 10, 30, 45);
        LocalDate expected = ldt.toLocalDate();
        LocalDate result = converter.convert(ldt, LocalDate.class);
        assertEquals(expected, result, "LocalDateTime should be converted to its date component");
    }

    @Test
    void toLocalDate_givenJavaUtilDate_returnsCorrespondingLocalDate() {
        // 2023‑08‑15T12:00:00Z
        Instant instant = Instant.parse("2023-08-15T12:00:00Z");
        Date date = Date.from(instant);
        ZoneId zone = ZoneId.systemDefault();
        LocalDate expected = instant.atZone(zone).toLocalDate();
        LocalDate result = converter.convert(date, LocalDate.class);
        assertEquals(expected, result, "java.util.Date should be converted to the correct LocalDate");
    }

//     @Test
//     void toLocalDate_givenTimestamp_returnsCorrespondingLocalDate() {
//         // 2023‑08‑15T00:00:00.123
//         Timestamp ts = Timestamp.valueOf("2023-08-15 00:00:00.123");
//         LocalDate expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         LocalDate result = converter.convert(ts, LocalDate.class);
//         assertEquals(expected, result, "Timestamp should be converted to the correct LocalDate");
//     }

    @Test
    void toLocalDate_givenIsoString_returnsParsedLocalDate() {
        String iso = "2023-08-15";
        LocalDate expected = LocalDate.parse(iso, DateTimeFormatter.ISO_LOCAL_DATE);
        LocalDate result = converter.convert(iso, LocalDate.class);
        assertEquals(expected, result, "ISO‑8601 date string should be parsed to LocalDate");
    }

    @Test
    void toLocalDate_givenMapWithTimeKey_returnsDateFromEpochMillis() {
        long epochMillis = 1692057600000L;
        Map<String, Object> map = new HashMap<>();
        map.put("time", epochMillis);
        LocalDate expected = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDate result = converter.convert(map, LocalDate.class);
        assertEquals(expected, result, "Map with 'time' key should be converted to the correct LocalDate");
    }

    @Test
    void toLocalDate_givenNull_returnsNull() {
        assertNull(converter.convert(null, LocalDate.class), "Null source should result in null LocalDate");
    }

    /**
     * Parameterised test covering all inputs that should successfully produce a {@link LocalDate}.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("successfulConversionProvider")
//     void toLocalDate_successfulConversions(String description, Object input, LocalDate expected) {
//         LocalDate result = converter.convert(input, LocalDate.class);
//         assertEquals(expected, result, description);
//     }

    /**
     * Parameterised test covering all inputs that should result in an exception.
     */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionConversionProvider")
//     void toLocalDate_exceptionScenarios(String description, Object input, Class<? extends Throwable> expectedException) {
//         // The null‑converter case is handled separately because the call itself throws NPE before any conversion logic.
//         if (expectedException == NullPointerException.class && input instanceof LocalDate) {
//             assertThrows(NullPointerException.class, () -> LocalDateTimeConversions.toLocalDate(input, null), description);
//         } else {
//             assertThrows(expectedException, () -> converter.convert(input, LocalDate.class), description);
//         }
//     }
}