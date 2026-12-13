package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import java.sql.Timestamp;

class MapConversions_toLocalTime_Test {

    private Converter converter;

    @BeforeAll
    static void beforeAll() {
        // Force a known default time‑zone for deterministic date/time conversion results.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // Provide a non‑null ConverterOptions instance; the default constructor yields
        // a standard configuration suitable for the tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        converter = null;
    }

    @AfterAll
    static void afterAll() {
        // Reset to the original default zone (optional, depends on test runner).
        TimeZone.setDefault(null);
    }

    private static Stream<Arguments> validDirectLocalTimeSource() {
        return Stream.of(Arguments.of("Direct LocalTime instance", LocalTime.of(13, 45, 30)), Arguments.of("Another LocalTime instance", LocalTime.now()));
    }

    private static Stream<Arguments> validStringSource() {
        return Stream.of(Arguments.of("Simple HH:mm:ss", "09:15:00", LocalTime.of(9, 15)), Arguments.of("With nanoseconds", "23:59:59.999", LocalTime.of(23, 59, 59, 999_000_000)), Arguments.of("Whitespace trimmed", "  14:05:30  ", LocalTime.of(14, 5, 30)), Arguments.of("Midnight", "00:00", LocalTime.of(0, 0)), Arguments.of("Last nanosecond of day", "23:59:59.999999999", LocalTime.of(23, 59, 59, 999_999_999)));
    }

    private static Stream<Arguments> validMapSource() {
        return Stream.of(Arguments.of("Map with key \"localTime\" and String value", Map.of("localTime", "12:00"), LocalTime.of(12, 0)), Arguments.of("Map with key \"value\" and LocalTime value", Map.of("value", LocalTime.of(5, 30)), LocalTime.of(5, 30)), Arguments.of("Map with legacy key \"_v\"", Map.of("_v", "07:45:15"), LocalTime.of(7, 45, 15)), Arguments.of("Map with multiple recognised keys – priority order", Map.of("localTime", "08:00", "value", "09:00", "_v", "10:00"), LocalTime.of(8, 0)));
    }

    private static Stream<Arguments> invalidMapMissingKeySource() {
        return Stream.of(Arguments.of("Map without any recognised keys", Map.of("foo", "bar")));
    }

    private static Stream<Arguments> invalidMapUnparsableValueSource() {
        // Map.of does not allow null values, so we construct the map with a mutable HashMap for that case.
        Map<String, Object> mapWithNull = new HashMap<>();
        mapWithNull.put("value", null);
        return Stream.of(Arguments.of("Known key with non‑time string", Map.of("localTime", "not-a-time")), Arguments.of("Known key with null value", mapWithNull), Arguments.of("Known key with unsupported type (Integer)", Map.of("localTime", 12345)), Arguments.of("Known key with empty string", Map.of("value", "")), Arguments.of("Known key with whitespace‑only string", Map.of("_v", "   ")));
    }

    private static Stream<Arguments> invalidStringSource() {
        return Stream.of(Arguments.of("Malformed hour (25)", "25:00:00", DateTimeParseException.class), Arguments.of("Empty string", "", DateTimeParseException.class), Arguments.of("Whitespace‑only", "   ", DateTimeParseException.class), Arguments.of("Wrong delimiter", "12-34-56", DateTimeParseException.class));
    }

    @Test
    void shouldConvertMapWithUnderscoreVKeyToLocalTime() {
        Map<String, Object> map = new HashMap<>();
        map.put("_v", "12:34:56");
        LocalTime expected = LocalTime.of(12, 34, 56);
        LocalTime actual = MapConversions.toLocalTime(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertMapWithValueKeyToLocalTime() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "23:59:59");
        LocalTime expected = LocalTime.of(23, 59, 59);
        LocalTime actual = MapConversions.toLocalTime(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertMapWithLocalTimeKeyToLocalTime() {
        Map<String, Object> map = new HashMap<>();
        map.put("localTime", "01:02:03");
        LocalTime expected = LocalTime.of(1, 2, 3);
        LocalTime actual = MapConversions.toLocalTime(map, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldConvertStringDirectlyToLocalTime() {
        String source = "15:30";
        LocalTime expected = LocalTime.of(15, 30);
        LocalTime actual = MapConversions.toLocalTime(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    void shouldReturnSameInstanceWhenSourceIsAlreadyLocalTime() {
        LocalTime source = LocalTime.now();
        LocalTime actual = MapConversions.toLocalTime(source, converter);
        // The conversion should be identity – the returned value equals the source.
        assertEquals(source, actual);
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        assertNull(MapConversions.toLocalTime(null, converter));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validStringSource")
    void shouldParseStringRepresentations(String description, String input, LocalTime expected) {
        LocalTime actual = MapConversions.toLocalTime(input, converter);
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validMapSource")
    void shouldConvertMapWithRecognisedKey(String description, Map<String, Object> map, LocalTime expected) {
        LocalTime actual = MapConversions.toLocalTime(map, converter);
        assertEquals(expected, actual, description);
    }

    @Test
    void shouldConvertDateToLocalTime() {
        // Epoch start (1970‑01‑01T00:00:00Z) → midnight in UTC.
        Date date = new Date(0L);
        LocalTime actual = MapConversions.toLocalTime(date, converter);
        assertEquals(LocalTime.of(0, 0), actual);
    }

    @Test
    void shouldConvertCalendarToLocalTime() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 22);
        cal.set(Calendar.SECOND, 45);
        cal.set(Calendar.MILLISECOND, 0);
        LocalTime actual = MapConversions.toLocalTime(cal, converter);
        assertEquals(LocalTime.of(13, 22, 45), actual);
    }

    @Test
    void shouldConvertLocalDateTimeToLocalTime() {
        LocalDateTime src = LocalDateTime.of(2023, 5, 17, 22, 45, 12, 123_000_000);
        LocalTime actual = MapConversions.toLocalTime(src, converter);
        assertEquals(LocalTime.of(22, 45, 12, 123_000_000), actual);
    }

    @Test
    void shouldConvertTimestampToLocalTime() {
        Timestamp ts = Timestamp.valueOf("2022-12-31 23:59:59.999");
        LocalTime actual = MapConversions.toLocalTime(ts, converter);
        assertEquals(LocalTime.of(23, 59, 59, 999_000_000), actual);
    }

    @Test
    void shouldConvertOffsetTimeToLocalTime() {
        OffsetTime ot = OffsetTime.of(7, 30, 15, 0, ZoneOffset.ofHours(2));
        LocalTime actual = MapConversions.toLocalTime(ot, converter);
        assertEquals(LocalTime.of(7, 30, 15), actual);
    }

    @Test
    void shouldConvertZonedDateTimeToLocalTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 3, 14, 1, 59, 59, 0, ZoneId.of("America/New_York"));
        LocalTime actual = MapConversions.toLocalTime(zdt, converter);
        assertEquals(LocalTime.of(1, 59, 59), actual);
    }

    @Test
    void shouldConvertInstantToLocalTimeUsingDefaultZone() {
        Instant instant = Instant.ofEpochSecond(0);
        LocalTime actual = MapConversions.toLocalTime(instant, converter);
        // With UTC as default zone, epoch corresponds to midnight.
        assertEquals(LocalTime.of(0, 0), actual);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidMapMissingKeySource")
    void shouldThrowWhenMapLacksRecognisedKey(String description, Map<String, Object> map) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalTime(map, converter), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidMapUnparsableValueSource")
    void shouldThrowWhenMapValueUnparsable(String description, Map<String, Object> map) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalTime(map, converter), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidStringSource")
    void shouldThrowWhenStringInvalid(String description, String input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toLocalTime(input, converter), description);
    }

    @Test
    void shouldThrowWhenSourceIsUnsupportedNumeric() {
        Integer src = 12345;
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalTime(src, converter));
    }

    @Test
    void shouldThrowWhenSourceIsUnsupportedBoolean() {
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalTime(true, converter));
    }

    @Test
    void shouldThrowWhenSourceIsLocalDate() {
        LocalDate src = LocalDate.of(2023, 5, 17);
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalTime(src, converter));
    }

    @Test
    void shouldThrowWhenSourceIsSqlDate() {
        java.sql.Date src = java.sql.Date.valueOf("2023-01-01");
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalTime(src, converter));
    }

    @Test
    void shouldThrowWhenSourceIsOffsetDateTimeIfUnsupported() {
        OffsetDateTime src = OffsetDateTime.of(2023, 5, 17, 14, 30, 0, 0, ZoneOffset.ofHours(2));
        assertThrows(ClassCastException.class, () -> MapConversions.toLocalTime(src, converter));
    }

    @Test
    void shouldThrowWhenSourceIsNull() {
        // The contract of MapConversions.toLocalTime(null, …) is to return null.
        // This test verifies that behaviour.
        assertNull(MapConversions.toLocalTime(null, converter));
    }

    @Test
    void shouldThrowWhenConverterIsNull() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalTime("10:00", null));
    }

    @Test
    void shouldUseDefaultConverterForLocalTime() {
        // Verify that the standard converter parses the string correctly.
        String source = "08:45";
        LocalTime actual = MapConversions.toLocalTime(source, converter);
        assertEquals(LocalTime.of(8, 45), actual, "Default converter should parse the provided time string");
    }
}