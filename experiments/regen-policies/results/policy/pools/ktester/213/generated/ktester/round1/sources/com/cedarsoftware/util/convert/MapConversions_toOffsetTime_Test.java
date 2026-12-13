package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class MapConversions_toOffsetTime_Test {

    private static Converter converter;

    /**
     * The converter used for all tests – the default, no‑special‑options instance.
     */
//     private static final Converter DEFAULT_CONVERTER = DefaultConverter.INSTANCE;

    /**
     * Simple holder for an expected outcome.
     */
    private static final class Expected {

        // non‑null when a successful conversion is expected
        final OffsetTime offsetTime;

        // non‑null when an exception is expected
        final Class<? extends Throwable> ex;

        // true when a null result is expected
        final boolean isNull;

        private Expected(OffsetTime offsetTime) {
            this.offsetTime = offsetTime;
            this.ex = null;
            this.isNull = false;
        }

        private Expected(Class<? extends Throwable> ex) {
            this.offsetTime = null;
            this.ex = ex;
            this.isNull = false;
        }

        private Expected(boolean isNull) {
            this.offsetTime = null;
            this.ex = null;
            this.isNull = isNull;
        }

        static Expected of(OffsetTime ot) {
            return new Expected(ot);
        }

        static Expected exception(Class<? extends Throwable> ex) {
            return new Expected(ex);
        }

        static Expected nullResult() {
            return new Expected(true);
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Use the default constructor which supplies sensible defaults.
//         converter = new Converter();
    }

    /**
     * Provides all test cases from the JSON specification.
     */
    private static Stream<Arguments> provideTestCases() {
        return Stream.of(// -----------------------------------------------------------------
        // Direct OffsetTime instance
        // -----------------------------------------------------------------
        Arguments.of("Direct OffsetTime instance", OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC), Expected.of(OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // String representation of OffsetTime
        // -----------------------------------------------------------------
        Arguments.of("String with explicit offset", "12:34:56+02:00", Expected.of(OffsetTime.of(12, 34, 56, 0, ZoneOffset.ofHours(2)))), Arguments.of("String without offset (treated as UTC)", "12:34:56", Expected.of(OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // Map with OFFSET_TIME_KEYS
        // -----------------------------------------------------------------
        Arguments.of("Map key \"offsetTime\" with string value", Map.of("offsetTime", "08:15:30+01:00"), Expected.of(OffsetTime.of(8, 15, 30, 0, ZoneOffset.ofHours(1)))), Arguments.of("Map key \"value\" with OffsetTime instance", Map.of("value", OffsetTime.of(9, 0, 0, 0, ZoneOffset.ofHours(3))), Expected.of(OffsetTime.of(9, 0, 0, 0, ZoneOffset.ofHours(3)))), Arguments.of("Map key \"_v\" with LocalTime (UTC default)", Map.of("_v", LocalTime.of(14, 45, 0)), Expected.of(OffsetTime.of(14, 45, 0, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // Other supported source types
        // -----------------------------------------------------------------
        Arguments.of("LocalTime source (UTC default)", LocalTime.of(22, 10, 5), Expected.of(OffsetTime.of(22, 10, 5, 0, ZoneOffset.UTC))), Arguments.of("Instant source (UTC)", Instant.parse("2023-01-01T12:00:00Z"), Expected.of(OffsetTime.of(12, 0, 0, 0, ZoneOffset.UTC))), Arguments.of("java.util.Date source (UTC)", Date.from(Instant.parse("2023-01-01T15:30:00Z")), Expected.of(OffsetTime.of(15, 30, 0, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // Invalid or unsupported inputs
        // -----------------------------------------------------------------
        Arguments.of("null source", null, Expected.nullResult()), Arguments.of("Unsupported Integer source", 12345, Expected.exception(IllegalArgumentException.class)), Arguments.of("Map with unparsable string", Map.of("offsetTime", "invalid-time"), Expected.exception(DateTimeParseException.class)), Arguments.of("Map without any OFFSET_TIME_KEYS", Map.of("unknown", "12:00+00:00"), Expected.exception(IllegalArgumentException.class)), // -----------------------------------------------------------------
        // OffsetDateTime source
        // -----------------------------------------------------------------
        Arguments.of("OffsetDateTime source", OffsetDateTime.of(2023, 5, 10, 14, 30, 15, 0, ZoneOffset.ofHours(5)), Expected.of(OffsetTime.of(14, 30, 15, 0, ZoneOffset.ofHours(5)))), // -----------------------------------------------------------------
        // ZonedDateTime source
        // -----------------------------------------------------------------
        Arguments.of("ZonedDateTime source (Europe/Paris winter)", ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris")), Expected.of(OffsetTime.of(23, 59, 59, 0, ZoneOffset.ofHours(1)))), // -----------------------------------------------------------------
        // LocalDateTime source
        // -----------------------------------------------------------------
        Arguments.of("LocalDateTime source (UTC default)", LocalDateTime.of(2021, 7, 15, 9, 45, 30), Expected.of(OffsetTime.of(9, 45, 30, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // Calendar source
        // -----------------------------------------------------------------
        Arguments.of("Calendar source (America/New_York, pre‑DST)", createCalendar(TimeZone.getTimeZone("America/New_York"), 2023, Calendar.MARCH, 10, 16, 20, 0, 0), Expected.of(OffsetTime.of(16, 20, 0, 0, ZoneOffset.ofHours(-5)))), // -----------------------------------------------------------------
        // Timestamp source
        // -----------------------------------------------------------------
        Arguments.of("Timestamp source (UTC)", Timestamp.valueOf("2023-08-01 12:34:56"), Expected.of(OffsetTime.of(12, 34, 56, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // Map with null value for supported key
        // -----------------------------------------------------------------
        Arguments.of("Map with null value for offsetTime key", Map.of("offsetTime", null), Expected.nullResult()), // -----------------------------------------------------------------
        // Empty map (no supported keys)
        // -----------------------------------------------------------------
        Arguments.of("Empty map", Map.of(), Expected.exception(IllegalArgumentException.class)), // -----------------------------------------------------------------
        // String with nanoseconds and UTC 'Z' designator
        // -----------------------------------------------------------------
        Arguments.of("String with nanoseconds and Z", "13:45:30.123456789Z", Expected.of(OffsetTime.of(13, 45, 30, 123456789, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // String with negative offset containing minutes
        // -----------------------------------------------------------------
        Arguments.of("String with negative offset -04:30", "07:15:00-04:30", Expected.of(OffsetTime.of(7, 15, 0, 0, ZoneOffset.ofHoursMinutes(-4, -30)))), // -----------------------------------------------------------------
        // Map with key \"_v\" holding java.sql.Time
        // -----------------------------------------------------------------
        Arguments.of("Map _v key with java.sql.Time", Map.of("_v", Time.valueOf("11:22:33")), Expected.of(OffsetTime.of(11, 22, 33, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // Map with key \"value\" holding a String representation
        // -----------------------------------------------------------------
        Arguments.of("Map value key with parsable string", Map.of("value", "22:10:05+03:00"), Expected.of(OffsetTime.of(22, 10, 5, 0, ZoneOffset.ofHours(3)))), // -----------------------------------------------------------------
        // Map with key \"offsetTime\" holding a LocalTime instance
        // -----------------------------------------------------------------
        Arguments.of("Map offsetTime key with LocalTime", Map.of("offsetTime", LocalTime.of(16, 40, 20)), Expected.of(OffsetTime.of(16, 40, 20, 0, ZoneOffset.UTC))), // -----------------------------------------------------------------
        // Invalid string formats
        // -----------------------------------------------------------------
        Arguments.of("Malformed string", "not-a-time", Expected.exception(DateTimeParseException.class)), Arguments.of("String with out‑of‑range offset", "12:34:56+25:00", Expected.exception(DateTimeParseException.class)), // -----------------------------------------------------------------
        // Unsupported source types
        // -----------------------------------------------------------------
        Arguments.of("LocalDate source (no time component)", LocalDate.of(2023, 5, 10), Expected.exception(IllegalArgumentException.class)), Arguments.of("Boolean source", Boolean.TRUE, Expected.exception(IllegalArgumentException.class)), // -----------------------------------------------------------------
        // Map with unsupported value type
        // -----------------------------------------------------------------
        Arguments.of("Map offsetTime key with Integer value", Map.of("offsetTime", 12345), Expected.exception(IllegalArgumentException.class)), Arguments.of("Map value key with List value", Map.of("value", Arrays.asList("12:00+01:00")), Expected.exception(IllegalArgumentException.class)), // -----------------------------------------------------------------
        // Null converter argument
        // -----------------------------------------------------------------
        Arguments.of("Null converter argument", "12:00+00:00", Expected.exception(NullPointerException.class), true));
    }

    /**
     * Helper to create a {@link Calendar} with the given fields.
     */
    private static Calendar createCalendar(TimeZone tz, int year, int month, int day, int hour, int minute, int second, int milli) {
        Calendar cal = new GregorianCalendar(tz);
        cal.setLenient(false);
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, milli);
        return cal;
    }

    @Test
    void toOffsetTime_nullInput_returnsNull() {
        OffsetTime result = MapConversions.toOffsetTime(null, converter);
        assertNull(result, "Converting a null source should yield null");
    }

    @Test
    void toOffsetTime_alreadyOffsetTime_returnsSameInstance() {
        OffsetTime now = OffsetTime.now();
        OffsetTime result = MapConversions.toOffsetTime(now, converter);
        assertSame(now, result, "If the source is already an OffsetTime, the same instance should be returned");
    }

    @Test
    void toOffsetTime_stringInput_parsesCorrectly() {
        String src = "12:34:56+03:00";
        OffsetTime expected = OffsetTime.parse(src);
        OffsetTime result = MapConversions.toOffsetTime(src, converter);
        assertEquals(expected, result, "String representation of an OffsetTime should be parsed correctly");
    }

    @Test
    void toOffsetTime_mapWithOffsetTimeKey_parsesCorrectly() {
        Map<String, Object> map = new HashMap<>();
        map.put("offsetTime", "08:15:30-05:00");
        OffsetTime expected = OffsetTime.parse("08:15:30-05:00");
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, result);
    }

    @Test
    void toOffsetTime_mapWithValueKey_parsesCorrectly() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "23:59:59+00:00");
        OffsetTime expected = OffsetTime.parse("23:59:59+00:00");
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, result);
    }

    @Test
    void toOffsetTime_mapWithVKey_parsesCorrectly() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "01:02:03+01:00");
        OffsetTime expected = OffsetTime.parse("01:02:03+01:00");
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertEquals(expected, result);
    }

    @Test
    void toOffsetTime_mapWithMixedCaseKey_isHandled() {
        // The conversion logic is case‑sensitive for the keys defined in OFFSET_TIME_KEYS.
        // This test confirms that only the exact keys work; an unknown key should yield null.
        Map<String, Object> map = new HashMap<>();
        // wrong case
        map.put("OffsetTime", "10:00:00+02:00");
        OffsetTime result = MapConversions.toOffsetTime(map, converter);
        assertNull(result, "Incorrect key casing should result in a null conversion");
    }

    @Test
    void toOffsetTime_mapWithZoneOffsetAndLocalTime_combinesCorrectly() {
        // Separate localTime and zoneOffset entries should be combined.
        Map<String, Object> map = new HashMap<>();
        map.put("localTime", "14:30:00");
        map.put("zoneOffset", "+02:00");
        OffsetTime expected = OffsetTime.of(14, 30, 0, 0, ZoneOffset.ofHours(2));
        OffsetTime result = MapConversions.toOffsetTime(map, DEFAULT_CONVERTER);
        assertEquals(expected, result);
    }

    /**
     * Parameterized test that iterates over all cases supplied by {@link #provideTestCases()}.
     *
     * @param description human‑readable description of the scenario
     * @param from        the source object passed to {@code toOffsetTime}
     * @param expected    wrapper describing the expected outcome
     * @param nullConv    when {@code true} the converter argument is {@code null}
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestCases")
    void test_toOffsetTime(String description, Object from, Expected expected, boolean... nullConv) {
        boolean useNullConverter = nullConv.length > 0 && nullConv[0];
        Converter conv = useNullConverter ? null : DEFAULT_CONVERTER;
        if (expected.ex != null) {
            // Expecting an exception
            assertThrows(expected.ex, () -> MapConversions.toOffsetTime(from, conv), () -> "Expected exception " + expected.ex.getSimpleName() + " for case: " + description);
        } else if (expected.isNull) {
            // Expecting a null result
            OffsetTime result = MapConversions.toOffsetTime(from, conv);
            assertNull(result, () -> "Expected null result for case: " + description);
        } else {
            // Expecting a successful conversion
            OffsetTime result = MapConversions.toOffsetTime(from, conv);
            assertNotNull(result, () -> "Result should not be null for case: " + description);
            assertEquals(expected.offsetTime, result, () -> "Converted OffsetTime does not match expected for case: " + description);
        }
    }
}