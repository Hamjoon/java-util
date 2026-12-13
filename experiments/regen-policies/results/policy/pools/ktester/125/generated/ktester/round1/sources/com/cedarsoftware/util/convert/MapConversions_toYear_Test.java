package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toYear_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter class requires a ConverterOptions instance.
        // Using a default‑constructed ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> successfulMapProvider() {
        return Stream.of(Arguments.of("Map contains an Integer value for the key \"year\"", Map.of("year", 2021), Year.of(2021)), Arguments.of("Map contains a String representation of a year", Map.of("year", "1999"), Year.of(1999)), Arguments.of("Map already holds a Year object", Map.of("year", Year.of(2000)), Year.of(2000)), Arguments.of("Map does not contain the required \"year\" key – should return null", Collections.emptyMap(), null), Arguments.of("Null source map – should return null", null, null), Arguments.of("Map contains the key but the associated value is null – should return null", mapWithNullYear(), null));
    }

    private static Stream<Arguments> nonMapProvider() {
        Calendar cal = Calendar.getInstance();
        int calYear = cal.get(Calendar.YEAR);
        Date date = new Date();
        int dateYear = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault()).getYear();
        return Stream.of(Arguments.of("String representing a valid year", "2022", Year.of(2022)), Arguments.of("Integer source", Integer.valueOf(2023), Year.of(2023)), Arguments.of("Long source", Long.valueOf(2024L), Year.of(2024)), Arguments.of("LocalDate source", LocalDate.of(2025, 7, 15), Year.of(2025)), Arguments.of("YearMonth source", YearMonth.of(2026, 12), Year.of(2026)), Arguments.of("ZonedDateTime source", ZonedDateTime.of(2027, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), Year.of(2027)), Arguments.of("Calendar source – current year", cal, Year.of(calYear)), Arguments.of("java.util.Date source – current year", date, Year.of(dateYear)), Arguments.of("Negative year string (proleptic year)", "-5", Year.of(-5)), Arguments.of("Year instance representing year zero", Year.of(0), Year.of(0)));
    }

    private static Stream<Arguments> invalidMapValueProvider() {
        return Stream.of(Arguments.of("Non‑numeric String for \"year\" – should throw NumberFormatException", Map.of("year", "notANumber"), NumberFormatException.class), Arguments.of("Floating‑point value for \"year\" – should throw IllegalArgumentException", Map.of("year", 2021.5), IllegalArgumentException.class), Arguments.of("Boolean value for \"year\" – should throw ClassCastException", Map.of("year", true), ClassCastException.class), Arguments.of("Numeric value outside Year range – should throw DateTimeException", Map.of("year", Long.MAX_VALUE), DateTimeException.class));
    }

    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("Boolean source – unsupported, should throw IllegalArgumentException", Boolean.TRUE, IllegalArgumentException.class), Arguments.of("Arbitrary Object source – unsupported, should throw IllegalArgumentException", new Object(), IllegalArgumentException.class), Arguments.of("Malformed year String – should throw NumberFormatException", "20A20", NumberFormatException.class));
    }

    private static Stream<Arguments> nullConverterProvider() {
        return Stream.of(Arguments.of("Null converter with Integer source – should throw NullPointerException", Integer.valueOf(2022), NullPointerException.class), Arguments.of("Null converter with valid map source – should throw NullPointerException", Map.of("year", 2021), NullPointerException.class));
    }

    /**
     * Helper to create a map that contains a {@code null} value for the key {@code "year"}
     */
    private static Map<String, Object> mapWithNullYear() {
        Map<String, Object> m = new HashMap<>();
        m.put("year", null);
        return m;
    }

    @Test
    void toYear_fromMapWithInteger_returnsCorrectYear() {
        // given
        Map<String, Object> map = new HashMap<>();
        map.put("year", 2023);
        // when
        Year result = MapConversions.toYear(map, converter);
        // then
        assertNotNull(result);
        assertEquals(Year.of(2023), result);
    }

    @Test
    void toYear_fromMapWithString_returnsCorrectYear() {
        // given
        Map<String, Object> map = new HashMap<>();
        map.put("year", "2024");
        // when
        Year result = MapConversions.toYear(map, converter);
        // then
        assertNotNull(result);
        assertEquals(Year.of(2024), result);
    }

    @Test
    void toYear_fromMapMissingYearKey_returnsNull() {
        // given
        Map<String, Object> map = new HashMap<>();
        map.put("value", 2025);
        // when
        Year result = MapConversions.toYear(map, converter);
        // then
        assertNull(result, "When the map does not contain a 'year' key the conversion should yield null");
    }

    @Test
    void toYear_fromYearInstance_returnsSameInstance() {
        // given
        Year original = Year.of(2022);
        // when
        Year result = MapConversions.toYear(original, converter);
        // then
        assertSame(original, result, "A Year instance should be returned unchanged");
    }

    @Test
    void toYear_fromNull_returnsNull() {
        // when
        Year result = MapConversions.toYear(null, converter);
        // then
        assertNull(result);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("successfulMapProvider")
    void toYear_successfulMapConversions(String description, Map<String, Object> source, Year expected) {
        Year result = MapConversions.toYear(source, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nonMapProvider")
    void toYear_successfulNonMapConversions(String description, Object source, Year expected) {
        Year result = MapConversions.toYear(source, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidMapValueProvider")
    void toYear_invalidMapValues(String description, Map<String, Object> source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toYear(source, converter), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedSourceProvider")
    void toYear_unsupportedSources(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toYear(source, converter), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullConverterProvider")
    void toYear_nullConverter(String description, Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> MapConversions.toYear(source, null), description);
    }
}