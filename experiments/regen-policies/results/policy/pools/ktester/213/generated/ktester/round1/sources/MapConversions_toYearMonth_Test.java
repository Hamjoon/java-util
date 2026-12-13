package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.net.URI;
import java.net.URL;
import java.sql.Timestamp;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toYearMonth_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options for each test.
        // The Converter constructor requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        converter = null;
    }

    private static Stream<Arguments> stringParsingProvider() {
        return Stream.of(// valid ISO‑8601 string
        Arguments.of("2022-12", null, YearMonth.of(2022, 12)), // malformed string – expect parsing exception
        Arguments.of("2022/12", DateTimeParseException.class, null), // empty string – also parsing exception
        Arguments.of("", DateTimeParseException.class, null));
    }

    private static Stream<Arguments> mapKeyProvider() {
        return Stream.of(// recognised keys with parsable string values
        Arguments.of("yearMonth", "2021-07", null, YearMonth.of(2021, 7)), Arguments.of("value", "2020-03", null, YearMonth.of(2020, 3)), Arguments.of("_v", "2019-11", null, YearMonth.of(2019, 11)), // map without any recognised key – IllegalArgumentException
        Arguments.of("someOtherKey", "2022-01", IllegalArgumentException.class, null), // recognised key but null value – IllegalArgumentException
        Arguments.of("yearMonth", null, IllegalArgumentException.class, null), // recognised key with unsupported value type – UnsupportedOperationException
        Arguments.of("yearMonth", 12345, UnsupportedOperationException.class, null));
    }

    private static Stream<Arguments> javaTimeProvider() {
        return Stream.of(Arguments.of(LocalDate.of(2024, 2, 15), YearMonth.of(2024, 2)), Arguments.of(LocalDateTime.of(2023, 8, 10, 14, 30), YearMonth.of(2023, 8)));
    }

    private static Stream<Arguments> legacyDateProvider() {
        return Stream.of(// java.util.Date interpreted as UTC instant
        Arguments.of(Date.from(Instant.parse("2021-04-01T00:00:00Z")), YearMonth.of(2021, 4)), // java.sql.Timestamp treated like an instant
        Arguments.of(Timestamp.valueOf("2022-09-30 12:45:00"), YearMonth.of(2022, 9)));
    }

    private static Stream<Arguments> epochMillisProvider() {
        return Stream.of(// 2023‑01‑01T00:00Z
        Arguments.of(Long.valueOf(1672531200000L), YearMonth.of(2023, 1)), // epoch start
        Arguments.of(Integer.valueOf(0), YearMonth.of(1970, 1)));
    }

    private static Stream<Arguments> unsupportedNumberProvider() {
        return Stream.of(Arguments.of(Double.valueOf(1672531200000.0)));
    }

    private static Stream<Arguments> unsupportedTemporalProvider() {
        return Stream.of(Arguments.of(Year.of(2023)), Arguments.of(MonthDay.of(2, 29)), Arguments.of(Period.of(1, 2, 3)), Arguments.of(Duration.ofDays(10)), Arguments.of(ZoneId.of("America/New_York")), Arguments.of(ZonedDateTime.of(2023, 4, 15, 10, 30, 0, 0, ZoneId.of("UTC"))));
    }

    @Test
    void toYearMonth_fromYearMonthInstance_returnsSameInstance() {
        YearMonth source = YearMonth.of(2023, 7);
        YearMonth result = MapConversions.toYearMonth(source, converter);
        assertSame(source, result, "When the source is already a YearMonth, the same instance should be returned");
    }

    @Test
    void toYearMonth_fromMapWithYearMonthKey_returnsConvertedValue() {
        YearMonth expected = YearMonth.of(2022, 12);
        Map<String, Object> map = new HashMap<>();
        map.put("yearMonth", expected);
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(expected, result, "Map with key 'yearMonth' should be converted to the corresponding YearMonth");
    }

    @Test
    void toYearMonth_fromMapWithValueKey_returnsConvertedValue() {
        YearMonth expected = YearMonth.of(2021, 1);
        Map<String, Object> map = new HashMap<>();
        map.put("value", expected);
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(expected, result, "Map with key 'value' should be converted to the corresponding YearMonth");
    }

    @Test
    void toYearMonth_fromMapWithVKey_returnsConvertedValue() {
        YearMonth expected = YearMonth.of(2020, 6);
        Map<String, Object> map = new HashMap<>();
        map.put("_v", expected);
        YearMonth result = MapConversions.toYearMonth(map, converter);
        assertEquals(expected, result, "Map with key '_v' should be converted to the corresponding YearMonth");
    }

    @Test
    void toYearMonth_fromNull_returnsNull() {
        YearMonth result = MapConversions.toYearMonth(null, converter);
        assertNull(result, "Converting a null source should return null");
    }

//     @ParameterizedTest(name = "[{index}] parse \"{0}\"")
//     @MethodSource("stringParsingProvider")
//     void toYearMonth_stringParsing(Object input, Class<?> expectedException, YearMonth expected) {
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> MapConversions.toYearMonth(input, converter), () -> "Parsing should fail with " + expectedException.getSimpleName());
//         } else {
//             YearMonth result = MapConversions.toYearMonth(input, converter);
//             assertEquals(expected, result, "String should be parsed into the expected YearMonth");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] map key \"{0}\" with value \"{1}\"")
//     @MethodSource("mapKeyProvider")
//     void toYearMonth_mapKeyParsing(String key, Object mapValue, Class<?> expectedException, YearMonth expected) {
//         Map<String, Object> map = new HashMap<>();
//         map.put(key, mapValue);
//         if (expectedException != null) {
//             assertThrows(expectedException, () -> MapConversions.toYearMonth(map, converter), () -> "Map conversion should fail with " + expectedException.getSimpleName());
//         } else {
//             YearMonth result = MapConversions.toYearMonth(map, converter);
//             assertEquals(expected, result, "Map with key '" + key + "' should be converted correctly");
//         }
//     }

    @ParameterizedTest(name = "[{index}] convert {0}")
    @MethodSource("javaTimeProvider")
    void toYearMonth_javaTimeTypes(Object input, YearMonth expected) {
        YearMonth result = MapConversions.toYearMonth(input, converter);
        assertEquals(expected, result, "Java Time type should be converted to its YearMonth component");
    }

    @ParameterizedTest(name = "[{index}] convert {0}")
    @MethodSource("legacyDateProvider")
    void toYearMonth_legacyDateTypes(Object input, YearMonth expected) {
        YearMonth result = MapConversions.toYearMonth(input, converter);
        assertEquals(expected, result, "Legacy date/time type should be converted to YearMonth");
    }

    @ParameterizedTest(name = "[{index}] epoch millis {0}")
    @MethodSource("epochMillisProvider")
    void toYearMonth_numericEpochMillis(Object input, YearMonth expected) {
        YearMonth result = MapConversions.toYearMonth(input, converter);
        assertEquals(expected, result, "Epoch‑millis numeric value should be converted to YearMonth");
    }

    @Test
    void toYearMonth_unsupportedObject_throwsUnsupportedOperationException() {
        Object unsupported = new Object();
        assertThrows(UnsupportedOperationException.class, () -> MapConversions.toYearMonth(unsupported, converter), () -> "Unsupported source type should raise UnsupportedOperationException");
    }

    @Test
    void toYearMonth_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toYearMonth("2022-12", null), () -> "Passing a null Converter should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] unsupported number {0}")
    @MethodSource("unsupportedNumberProvider")
    void toYearMonth_unsupportedNumberTypes(Object input) {
        assertThrows(UnsupportedOperationException.class, () -> MapConversions.toYearMonth(input, converter), () -> "Floating‑point epoch‑millis should not be supported");
    }

    @ParameterizedTest(name = "[{index}] unsupported temporal {0}")
    @MethodSource("unsupportedTemporalProvider")
    void toYearMonth_unsupportedTemporalTypes(Object input) {
        assertThrows(UnsupportedOperationException.class, () -> MapConversions.toYearMonth(input, converter), () -> "Temporal type " + input.getClass().getSimpleName() + " should not be convertible");
    }

    @Test
    void toYearMonth_emptyString_throwsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toYearMonth("", converter), () -> "Empty string should cause DateTimeParseException");
    }

    @Test
    void toYearMonth_mapWithUnsupportedKeyButValidValue_throwsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "2022-01");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter), () -> "Map without any recognised key should raise IllegalArgumentException");
    }
}