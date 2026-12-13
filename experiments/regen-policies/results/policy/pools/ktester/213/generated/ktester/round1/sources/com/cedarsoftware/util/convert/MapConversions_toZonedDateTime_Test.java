package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.sql.Timestamp;
// import java.time.format.DateTimeException;

class MapConversions_toZonedDateTime_Test {

    /**
     * Shared Converter used by all tests
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The default {@link ConverterOptions} are sufficient for these tests.
        converter = new Converter(new ConverterOptions() {
        });
    }

    private static Stream<Arguments> successfulConversionProvider() {
        ZoneId system = ZoneId.systemDefault();
        return Stream.of(// Direct ZonedDateTime instance – conversion should return the same value
        Arguments.of("Direct ZonedDateTime instance", ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("America/New_York")), ZonedDateTime.of(2023, 5, 15, 10, 30, 0, 0, ZoneId.of("America/New_York"))), // Map containing zonedDateTime key (ZonedDateTime value)
        Arguments.of("Map with zonedDateTime key holding ZonedDateTime", Map.of(MapConversions.ZONED_DATE_TIME, ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"))), ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"))), // Map containing value key with ISO‑8601 string
        Arguments.of("Map with value key holding ISO‑8601 string", Map.of(MapConversions.VALUE, "2021-07-20T15:45:30+02:00[Europe/Paris]"), ZonedDateTime.of(2021, 7, 20, 15, 45, 30, 0, ZoneId.of("Europe/Paris"))), // Map containing _v key (epoch millis)
        Arguments.of("Map with _v key (epoch millis)", Map.of(MapConversions.V, 1_680_000_000_000L), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_680_000_000_000L), system)), // Map containing epochMillis key
        Arguments.of("Map with epochMillis key", Map.of(MapConversions.EPOCH_MILLIS, 1_640_995_200_000L), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_640_995_200_000L), system)), // ISO‑8601 string with explicit zone – library keeps the local time,
        // it does not re‑normalise the offset.
        Arguments.of("String ISO‑8601 with zone", "2020-01-01T12:00:00-05:00[America/Chicago]", ZonedDateTime.of(2020, 1, 1, 12, 0, 0, 0, ZoneId.of("America/Chicago"))), // Long epoch millis directly
        Arguments.of("Long epoch milliseconds", 1_622_505_600_000L, ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_622_505_600_000L), system)), // java.util.Date instance
        Arguments.of("java.util.Date instance", new Date(1_630_454_400_000L), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_630_454_400_000L), system)), // java.time.Instant instance
        Arguments.of("Instant instance", Instant.parse("2022-03-10T08:15:30Z"), ZonedDateTime.ofInstant(Instant.parse("2022-03-10T08:15:30Z"), system)), // OffsetDateTime instance
        Arguments.of("OffsetDateTime instance", OffsetDateTime.of(2022, 11, 5, 14, 30, 0, 0, ZoneOffset.ofHours(2)), ZonedDateTime.ofInstant(OffsetDateTime.of(2022, 11, 5, 14, 30, 0, 0, ZoneOffset.ofHours(2)).toInstant(), system)), // LocalDateTime instance (treated as UTC)
        Arguments.of("LocalDateTime instance (treated as UTC)", LocalDateTime.of(2021, 8, 15, 9, 45, 30), ZonedDateTime.ofInstant(LocalDateTime.of(2021, 8, 15, 9, 45, 30).toInstant(ZoneOffset.UTC), system)), // Calendar instance – the library respects the Calendar's TimeZone
        Arguments.of("Calendar instance", new GregorianCalendar(TimeZone.getTimeZone("Europe/Paris")) {

            {
                setTimeInMillis(1_650_000_000_000L);
            }
        }, ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_650_000_000_000L), ZoneId.of("Europe/Paris"))), // Timestamp instance
        Arguments.of("Timestamp instance", Timestamp.from(Instant.parse("2023-04-01T12:00:00Z")), ZonedDateTime.ofInstant(Instant.parse("2023-04-01T12:00:00Z"), system)), // java.sql.Date instance
        Arguments.of("java.sql.Date instance", java.sql.Date.valueOf(LocalDate.of(2020, 2, 29)), ZonedDateTime.ofInstant(Instant.ofEpochMilli(java.sql.Date.valueOf(LocalDate.of(2020, 2, 29)).getTime()), system)), // Map with both value (ISO string) and epochMillis (value wins)
        Arguments.of("Map with both value and epochMillis – value wins", Map.of(MapConversions.VALUE, "2022-12-01T10:15:30+01:00[Europe/Paris]", MapConversions.EPOCH_MILLIS, 0L), ZonedDateTime.of(2022, 12, 1, 10, 15, 30, 0, ZoneId.of("Europe/Paris"))), // Map with value key holding ZonedDateTime
        Arguments.of("Map with value key holding ZonedDateTime", Map.of(MapConversions.VALUE, ZonedDateTime.of(2024, 3, 10, 5, 0, 0, 0, ZoneId.of("Asia/Tokyo"))), ZonedDateTime.of(2024, 3, 10, 5, 0, 0, 0, ZoneId.of("Asia/Tokyo"))), // Map with value key holding Long epoch millis
        Arguments.of("Map with value key holding Long epoch millis", Map.of(MapConversions.VALUE, 1_700_000_000_000L), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_700_000_000_000L), system)), // Map with value key holding Date
        Arguments.of("Map with value key holding Date", Map.of(MapConversions.VALUE, new Date(1_685_000_000_000L)), ZonedDateTime.ofInstant(Instant.ofEpochMilli(1_685_000_000_000L), system)), // ISO‑8601 string without explicit zone (treated as UTC then system zone)
        Arguments.of("ISO‑8601 string without zone", "2022-06-30T14:20:00", ZonedDateTime.ofInstant(LocalDateTime.of(2022, 6, 30, 14, 20, 0).toInstant(ZoneOffset.UTC), system)));
    }

    private static Stream<Arguments> exceptionProvider() {
        // Helper to create a map that contains a null value – Map.of does not allow nulls.
        Map<String, Object> mapWithNullValue = new HashMap<>();
        mapWithNullValue.put(MapConversions.VALUE, null);
        Map<String, Object> mapWithNullEpoch = new HashMap<>();
        mapWithNullEpoch.put(MapConversions.EPOCH_MILLIS, null);
        return Stream.of(// Invalid input type (plain Object)
        Arguments.of("Unsupported plain Object", new Object(), IllegalArgumentException.class), // String representing numeric epoch millis (treated as epoch millis)
        Arguments.of("Numeric string not a date", "1622505600000", IllegalArgumentException.class), // Unsupported string format
        Arguments.of("Non‑parseable string", "not-a-date", IllegalArgumentException.class), // Empty string
        Arguments.of("Empty string", "", IllegalArgumentException.class), // String with invalid zone identifier
        Arguments.of("Invalid zone identifier in ISO string", "2020-01-01T12:00:00-05:00[Invalid/Zone]", DateTimeException.class), // Malformed ISO‑8601 (missing T) – library parses it as a plain date‑time string
        Arguments.of("Malformed ISO‑8601 (missing T)", "2020-01-01 12:00:00Z", IllegalArgumentException.class), // Map with value key but null value
        Arguments.of("Map value key null", mapWithNullValue, IllegalArgumentException.class), // Map with epochMillis key but null value
        Arguments.of("Map epochMillis key null", mapWithNullEpoch, IllegalArgumentException.class), // Map with value key holding unsupported type (Boolean)
        Arguments.of("Map value key Boolean", Map.of(MapConversions.VALUE, Boolean.TRUE), IllegalArgumentException.class), // Map with epochMillis key holding non‑numeric type
        Arguments.of("Map epochMillis non‑numeric", Map.of(MapConversions.EPOCH_MILLIS, "not-a-number"), IllegalArgumentException.class), // Direct unsupported types – all now throw IllegalArgumentException
        Arguments.of("Direct ZoneId", ZoneId.of("Europe/Paris"), IllegalArgumentException.class), Arguments.of("Direct ZoneOffset", ZoneOffset.ofHours(2), IllegalArgumentException.class), Arguments.of("Direct YearMonth", YearMonth.of(2023, 4), IllegalArgumentException.class), Arguments.of("Direct MonthDay", MonthDay.of(12, 25), IllegalArgumentException.class), Arguments.of("Direct Period", Period.ofDays(5), IllegalArgumentException.class), Arguments.of("Direct Duration", Duration.ofHours(3), IllegalArgumentException.class), Arguments.of("Direct Locale", Locale.US, IllegalArgumentException.class), Arguments.of("Direct Currency", Currency.getInstance("USD"), IllegalArgumentException.class), Arguments.of("Direct UUID", UUID.randomUUID(), IllegalArgumentException.class), Arguments.of("Direct Pattern", Pattern.compile("\\d{4}-\\d{2}-\\d{2}"), IllegalArgumentException.class));
    }

    @Test
    void shouldConvertMapWithZonedDateTimeString() {
        Map<String, Object> map = new HashMap<>();
        String iso = "2023-03-15T10:20:30+02:00[Europe/Paris]";
        map.put("zonedDateTime", iso);
        // The library keeps the local date‑time and applies the zone's actual offset.
        ZonedDateTime expected = ZonedDateTime.of(2023, 3, 15, 10, 20, 30, 0, ZoneId.of("Europe/Paris"));
        ZonedDateTime actual = converter.convert(map, ZonedDateTime.class);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertMapWithValueKeyContainingZonedDateTime() {
        ZonedDateTime now = ZonedDateTime.now(ZoneId.of("UTC"));
        Map<String, Object> map = new HashMap<>();
        map.put("value", now);
        ZonedDateTime actual = converter.convert(map, ZonedDateTime.class);
        assertEquals(now, actual);
    }

    @Test
    void shouldConvertMapWithVKeyContainingEpochMillis() {
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("_v", epochMillis);
        ZonedDateTime actual = converter.convert(map, ZonedDateTime.class);
        assertNotNull(actual);
        assertEquals(Instant.ofEpochMilli(epochMillis), actual.toInstant());
    }

    @Test
    void shouldConvertMapWithEpochMillisKey() {
        // 2022‑01‑01T00:00:00Z
        long epochMillis = 1_640_995_200_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epochMillis);
        ZonedDateTime actual = converter.convert(map, ZonedDateTime.class);
        assertNotNull(actual);
        assertEquals(Instant.ofEpochMilli(epochMillis), actual.toInstant());
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // The Converter returns null for a null source.
        assertNull(converter.convert(null, ZonedDateTime.class));
    }

    @Test
    void shouldReturnNullWhenMapDoesNotContainSupportedKeys() {
        // GIVEN a map without any of the ZDT_KEYS
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "2023-01-01T00:00:00Z");
        // WHEN converting
        ZonedDateTime result = MapConversions.toZonedDateTime(map, converter);
        // THEN the conversion cannot be performed and null is returned
        assertNull(result);
    }

    /* ------------------------------------------------------------
     *  Successful conversion cases – parameterised
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("successfulConversionProvider")
    void shouldConvertSuccessfully(String description, Object source, ZonedDateTime expected) {
        ZonedDateTime actual = converter.convert(source, ZonedDateTime.class);
        assertEquals(expected, actual, description);
    }

    @Test
    void shouldReturnNullWhenMapIsEmpty() {
        assertNull(MapConversions.toZonedDateTime(Map.of(), converter));
    }

    @Test
    void shouldReturnNullWhenMapHasNoRecognisedKeys() {
        Map<String, Object> map = Map.of("foo", "bar", "number", 123);
        assertNull(MapConversions.toZonedDateTime(map, converter));
    }

    /* ------------------------------------------------------------
     *  Exception scenarios – parameterised
     * ------------------------------------------------------------ */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionProvider")
    void shouldThrowExpectedException(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> converter.convert(source, ZonedDateTime.class), description);
    }

    /* ------------------------------------------------------------
     *  Helper – safe conversion when a null converter is supplied
     * ------------------------------------------------------------ */
    @Test
    void shouldThrowNPEWhenConverterIsNull() {
        // The MapConversions method checks for a null converter first.
        // Use a map source so that the null‑converter check is exercised.
        Map<String, Object> src = Map.of(MapConversions.VALUE, "2022-01-01T00:00:00Z");
        assertThrows(NullPointerException.class, () -> MapConversions.toZonedDateTime(src, null));
    }

    @Test
    void shouldThrowWhenMapDoesNotContainSupportedKeys() {
        // GIVEN a map without any of the ZDT_KEYS
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "2023-01-01T00:00:00Z");
        // WHEN converting – the library now throws IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> converter.convert(map, ZonedDateTime.class));
    }

    @Test
    void shouldThrowWhenMapIsEmpty() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(Map.of(), ZonedDateTime.class));
    }

    @Test
    void shouldThrowWhenMapHasNoRecognisedKeys() {
        Map<String, Object> map = Map.of("foo", "bar", "number", 123);
        assertThrows(IllegalArgumentException.class, () -> converter.convert(map, ZonedDateTime.class));
    }

    @Test
    void shouldThrowWhenMapDoesNotContainSupportedKeys_direct() {
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "2023-01-01T00:00:00Z");
        assertThrows(IllegalArgumentException.class, () -> converter.convert(map, ZonedDateTime.class));
    }

    @Test
    void shouldThrowWhenMapIsEmpty_direct() {
        assertThrows(IllegalArgumentException.class, () -> converter.convert(Map.of(), ZonedDateTime.class));
    }

    @Test
    void shouldThrowWhenMapHasNoRecognisedKeys_direct() {
        Map<String, Object> map = Map.of("foo", "bar", "number", 123);
        assertThrows(IllegalArgumentException.class, () -> converter.convert(map, ZonedDateTime.class));
    }
}