package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.sql.Timestamp;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
// added for mocking abstract ConverterOptions
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class MapConversions_toYear_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; use a Mockito mock as a concrete instance.
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        converter = new Converter(options);
    }

    /**
     * Helper that creates a map with a single entry.
     */
    private static Map<String, Object> map(String key, Object value) {
        Map<String, Object> m = new HashMap<>();
        m.put(key, value);
        return m;
    }

    private static Stream<Arguments> modernTemporalProvider() {
        return Stream.of(Arguments.of(LocalDate.of(2025, 5, 10), Year.of(2025)), Arguments.of(LocalDateTime.of(2024, 12, 31, 23, 59), Year.of(2024)), Arguments.of(YearMonth.of(2023, 7), Year.of(2023)), Arguments.of(ZonedDateTime.of(2022, 1, 1, 0, 0, 0, 0, ZoneId.of("UTC")), Year.of(2022)), Arguments.of(OffsetDateTime.of(2021, 6, 15, 12, 30, 0, 0, ZoneOffset.UTC), Year.of(2021)));
    }

    private static Stream<Arguments> invalidSourceProvider() {
        return Stream.of(Arguments.of(true), Arguments.of(new Object()));
    }

    @Test
    void shouldConvertMapWithYearKeyToYear() {
        // given
        Map<String, Object> source = map("year", 2022);
        // when
        Year result = MapConversions.toYear(source, converter);
        // then
        assertNotNull(result);
        assertEquals(2022, result.getValue());
    }

    @Test
    void shouldConvertMapWithValueKeyToYear() {
        // given
        Map<String, Object> source = map("value", "1999");
        // when
        Year result = MapConversions.toYear(source, converter);
        // then
        assertNotNull(result);
        assertEquals(1999, result.getValue());
    }

    @Test
    void shouldConvertMapWithVKeyToYear() {
        // given
        // long works as well
        Map<String, Object> source = map("_v", 2005L);
        // when
        Year result = MapConversions.toYear(source, converter);
        // then
        assertNotNull(result);
        assertEquals(2005, result.getValue());
    }

    @Test
    void shouldConvertStringDirectlyToYear() {
        // given
        String source = "2015";
        // when
        Year result = MapConversions.toYear(source, converter);
        // then
        assertNotNull(result);
        assertEquals(2015, result.getValue());
    }

    @Test
    void shouldConvertIntegerDirectlyToYear() {
        // given
        Integer source = 2020;
        // when
        Year result = MapConversions.toYear(source, converter);
        // then
        assertNotNull(result);
        assertEquals(2020, result.getValue());
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        Year result = MapConversions.toYear(source, converter);
        // then
        assertNull(result);
    }

    @Test
    void shouldReturnSameYearWhenSourceIsAlreadyYear() {
        Year source = Year.of(1995);
        Year result = MapConversions.toYear(source, converter);
        assertSame(source, result, "When the source is already a Year it must be returned unchanged");
    }

    @Test
    void shouldConvertLongDirectlyToYear() {
        Long source = 2005L;
        Year result = MapConversions.toYear(source, converter);
        assertEquals(2005, result.getValue());
    }

    @Test
    void shouldFailWhenMapMissingYearKeys() {
        Map<String, Object> source = Map.of("foo", 2020);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Map without any of the recognised keys must cause IllegalArgumentException");
    }

    @Test
    void shouldFailWhenMapContainsNullValue() {
        Map<String, Object> source = map(MapConversions.YEAR, null);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Map with a recognised key but null value must cause IllegalArgumentException");
    }

    @Test
    void shouldFailWhenMapContainsUnsupportedValueType() {
        Map<String, Object> source = map(MapConversions.VALUE, true);
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Map with a Boolean value cannot be interpreted as a year");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("modernTemporalProvider")
    void shouldConvertModernTemporalTypes(Object temporal, Year expected) {
        Year result = MapConversions.toYear(temporal, converter);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertUtilDateToYear() {
        // Date constructor: year = year - 1900, month is 0‑based
        // 2021‑03‑04
        Date date = new Date(121, Calendar.MARCH, 4);
        Year result = MapConversions.toYear(date, converter);
        assertEquals(2021, result.getValue());
    }

    @Test
    void shouldConvertCalendarToYear() {
        Calendar cal = new GregorianCalendar(2020, Calendar.MAY, 15);
        Year result = MapConversions.toYear(cal, converter);
        assertEquals(2020, result.getValue());
    }

    @Test
    void shouldConvertTimestampToYear() {
        // 1609459200000L = 2021‑01‑01T00:00:00Z
        Timestamp ts = new Timestamp(1609459200000L);
        Year result = MapConversions.toYear(ts, converter);
        assertEquals(2021, result.getValue());
    }

    @ParameterizedTest(name = "{index}: year {0}")
    @CsvSource({ "0,   0", "-1, -1", "9999, 9999" })
    void shouldHandleBoundaryYears(int input, int expected) {
        Year result = MapConversions.toYear(input, converter);
        assertEquals(expected, result.getValue());
    }

    @ParameterizedTest(name = "{index}: source {0}")
    @MethodSource("invalidSourceProvider")
    void shouldThrowIllegalArgumentExceptionForUnsupportedTypes(Object source) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Unsupported source type must raise IllegalArgumentException");
    }

    @ParameterizedTest(name = "{index}: unparsable string \"{0}\"")
    @ValueSource(strings = { "not-a-year", "2021ABC" })
    void shouldThrowNumberFormatExceptionForUnparsableString(String source) {
        assertThrows(NumberFormatException.class, () -> MapConversions.toYear(source, converter), "Non‑numeric strings must cause NumberFormatException");
    }

    @ParameterizedTest(name = "{index}: empty/blank string \"{0}\"")
    @ValueSource(strings = { "", "   " })
    void shouldThrowIllegalArgumentExceptionForEmptyOrBlankString(String source) {
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Empty or whitespace‑only strings must cause IllegalArgumentException");
    }

    @Test
    void shouldThrowDateTimeExceptionWhenYearOutOfRange() {
        // Integer.MAX_VALUE is far beyond the range supported by Year.of()
        int outOfRange = Integer.MAX_VALUE;
        assertThrows(DateTimeException.class, () -> MapConversions.toYear(outOfRange, converter), "Year.of with an out‑of‑range value must raise DateTimeException");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenConverterIsNull() {
        Year source = Year.of(2022);
        assertThrows(NullPointerException.class, () -> MapConversions.toYear(source, null), "Passing a null Converter must result in NullPointerException");
    }

    @Test
    void original_shouldConvertMapWithYearKeyToYear() {
        Map<String, Object> source = map("year", 2022);
        Year result = MapConversions.toYear(source, converter);
        assertNotNull(result);
        assertEquals(2022, result.getValue());
    }

    @Test
    void original_shouldConvertMapWithValueKeyToYear() {
        Map<String, Object> source = map("value", "1999");
        Year result = MapConversions.toYear(source, converter);
        assertNotNull(result);
        assertEquals(1999, result.getValue());
    }

    @Test
    void original_shouldConvertMapWithVKeyToYear() {
        Map<String, Object> source = map("_v", 2005L);
        Year result = MapConversions.toYear(source, converter);
        assertNotNull(result);
        assertEquals(2005, result.getValue());
    }

    @Test
    void original_shouldConvertStringDirectlyToYear() {
        String source = "2015";
        Year result = MapConversions.toYear(source, converter);
        assertNotNull(result);
        assertEquals(2015, result.getValue());
    }

    @Test
    void original_shouldConvertIntegerDirectlyToYear() {
        Integer source = 2020;
        Year result = MapConversions.toYear(source, converter);
        assertNotNull(result);
        assertEquals(2020, result.getValue());
    }

    @Test
    void original_shouldReturnNullWhenSourceIsNull() {
        Object source = null;
        Year result = MapConversions.toYear(source, converter);
        assertNull(result);
    }

    @Test
    void original_shouldReturnSameYearWhenSourceIsAlreadyYear() {
        Year source = Year.of(1995);
        Year result = MapConversions.toYear(source, converter);
        assertSame(source, result);
    }
}
