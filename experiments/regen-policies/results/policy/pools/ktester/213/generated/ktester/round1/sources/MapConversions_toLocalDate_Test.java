package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocalDate_Test {

    private Converter converter;

    private TimeZone originalDefaultZone;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance; use the default options.
//         converter = new Converter(new ConverterOptions());
        // Force the JVM default zone to UTC for deterministic Instant/ZonedDateTime tests.
        originalDefaultZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original default zone.
        TimeZone.setDefault(originalDefaultZone);
        converter = null;
    }

    private static Stream<Arguments> directConversionProvider() {
        return Stream.of(Arguments.of("ISO‑8601 String should be parsed", "2023-08-15", LocalDate.of(2023, 8, 15)), Arguments.of("java.util.Date (epoch millis) → LocalDate", Date.from(Instant.parse("2022-12-01T00:00:00Z")), LocalDate.of(2022, 12, 1)), Arguments.of("java.sql.Date → LocalDate", java.sql.Date.valueOf("2021-06-30"), LocalDate.of(2021, 6, 30)), Arguments.of("Calendar instance → LocalDate", calendarOf(2021, Calendar.JUNE, 30), LocalDate.of(2021, 6, 30)));
    }

    private static Calendar calendarOf(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month, day);
        return cal;
    }

    private static Stream<Arguments> mapConversionProvider() {
        return Stream.of(Arguments.of("Map with key \"localDate\" containing a LocalDate", Map.of("localDate", LocalDate.of(2025, 12, 31)), LocalDate.of(2025, 12, 31)), Arguments.of("Map with key \"value\" containing an ISO‑8601 string", Map.of("value", "2040-02-29"), LocalDate.of(2040, 2, 29)), Arguments.of("Map with legacy key \"_v\" containing java.sql.Date", Map.of("_v", java.sql.Date.valueOf("2001-09-09")), LocalDate.of(2001, 9, 9)));
    }

    private static Stream<Arguments> temporalConversionProvider() {
        return Stream.of(Arguments.of("LocalDateTime (including leap day) → LocalDate", LocalDateTime.of(2024, 2, 29, 15, 45, 30), LocalDate.of(2024, 2, 29)), Arguments.of("OffsetDateTime crossing midnight in UTC → LocalDate", OffsetDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneOffset.ofHours(-5)), LocalDate.of(2024, 1, 1)), Arguments.of("ZonedDateTime in its own zone → LocalDate", ZonedDateTime.of(2022, 3, 14, 5, 0, 0, 0, ZoneId.of("Europe/Paris")), LocalDate.of(2022, 3, 14)), Arguments.of("Instant interpreted in system default zone (UTC) → LocalDate", Instant.parse("2021-07-04T12:00:00Z"), LocalDate.of(2021, 7, 4)), Arguments.of("YearMonth → first day of month", YearMonth.of(1999, 12), LocalDate.of(1999, 12, 1)), Arguments.of("Year → first day of year", Year.of(2010), LocalDate.of(2010, 1, 1)));
    }

    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(Arguments.of("Epoch instant (0 ms) → 1970‑01‑01", Date.from(Instant.EPOCH), LocalDate.of(1970, 1, 1)), Arguments.of("Date one day before epoch → 1969‑12‑31", new Date(-86_400_000L), LocalDate.of(1969, 12, 31)), Arguments.of("ISO‑8601 year zero → 0000‑01‑01", "0000-01-01", LocalDate.of(0, 1, 1)));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("Boolean cannot be converted", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("Arbitrary Object cannot be converted", new Object(), IllegalArgumentException.class), Arguments.of("Malformed date string (non‑ISO) → parsing exception", "2023/01/01", DateTimeParseException.class));
    }

    @Test
    void toLocalDate_givenLocalDate_returnsSameInstance() {
        LocalDate now = LocalDate.now();
        LocalDate result = MapConversions.toLocalDate(now, converter);
        assertSame(now, result, "When the source is already a LocalDate the same instance should be returned");
    }

    @Test
    void toLocalDate_givenMapWithLocalDateKey_returnsValue() {
        LocalDate expected = LocalDate.of(2023, 5, 17);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.LOCAL_DATE, expected);
        LocalDate result = MapConversions.toLocalDate(map, converter);
        assertEquals(expected, result, "Map with key \"localDate\" should be converted to that LocalDate");
    }

    @Test
    void toLocalDate_givenMapWithValueKey_returnsValue() {
        LocalDate expected = LocalDate.of(1999, 12, 31);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.VALUE, expected);
        LocalDate result = MapConversions.toLocalDate(map, converter);
        assertEquals(expected, result, "Map with key \"value\" should be converted to that LocalDate");
    }

    @Test
    void toLocalDate_givenMapWithVKey_returnsValue() {
        LocalDate expected = LocalDate.of(2000, 1, 1);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.V, expected);
        LocalDate result = MapConversions.toLocalDate(map, converter);
        assertEquals(expected, result, "Map with key \"_v\" should be converted to that LocalDate");
    }

    @Test
    void toLocalDate_givenNull_returnsNull() {
        LocalDate result = MapConversions.toLocalDate(null, converter);
        assertNull(result, "Converting a null source should return null");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("directConversionProvider")
    void toLocalDate_directConversions(String description, Object source, LocalDate expected) {
        LocalDate result = MapConversions.toLocalDate(source, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapConversionProvider")
    void toLocalDate_mapConversions(String description, Map<String, Object> map, LocalDate expected) {
        LocalDate result = MapConversions.toLocalDate(map, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("temporalConversionProvider")
    void toLocalDate_otherTemporalTypes(String description, Object source, LocalDate expected) {
        LocalDate result = MapConversions.toLocalDate(source, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseProvider")
    void toLocalDate_edgeCases(String description, Object source, LocalDate expected) {
        LocalDate result = MapConversions.toLocalDate(source, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedSourceProvider")
    void toLocalDate_unsupportedSources(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toLocalDate(source, converter), description);
    }

    @Test
    void toLocalDate_nullConverter_throwsNPE() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDate("2023-01-01", null), "Passing a null Converter should cause a NullPointerException");
    }

    @Test
    void toLocalDate_mapWithoutRecognisedKeys_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of("foo", "2023-01-01");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDate(map, converter), "Map without recognised keys should trigger IllegalArgumentException");
    }

    @Test
    void toLocalDate_mapWithUnsupportedValue_throwsIllegalArgumentException() {
        Map<String, Object> map = Map.of("localDate", Boolean.TRUE);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toLocalDate(map, converter), "Recognised key with unsupported value type should result in IllegalArgumentException");
    }

    @Test
    void toLocalDate_mapWithMalformedDateString_throwsDateTimeParseException() {
        Map<String, Object> map = Map.of("value", "2023-02-30");
        assertThrows(DateTimeParseException.class, () -> MapConversions.toLocalDate(map, converter), "Map containing an ISO‑8601 string that does not represent a real date should throw DateTimeParseException");
    }

    @Test
    void toLocalDate_invalidDateStringFormat_throwsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toLocalDate("2023-13-01", converter), "Date string with out‑of‑range month should cause DateTimeParseException");
    }

    @Test
    void toLocalDate_epochMillisOutOfRange_throwsDateTimeException() {
        // Long.MAX_VALUE milliseconds is far beyond the range of Instant/LocalDate.
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalDate(Long.MAX_VALUE, converter), "Epoch millis out of range should raise DateTimeException");
    }

    @Test
    void toLocalDate_instantBeyondLocalDateRange_throwsDateTimeException() {
        // Instant.ofEpochSecond(Long.MAX_VALUE) is beyond the supported temporal range.
        Instant farFuture = Instant.ofEpochSecond(Long.MAX_VALUE);
        assertThrows(DateTimeException.class, () -> MapConversions.toLocalDate(farFuture, converter), "Instant far beyond supported range should raise DateTimeException");
    }
}