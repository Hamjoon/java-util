package com.cedarsoftware.util.convert;

import java.time.temporal.TemporalAccessor;
import static org.junit.jupiter.api.Assertions.*;
import java.sql.Timestamp;
import java.time.DateTimeException;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.OffsetDateTime;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MapConversions_toYear_Test {

    private Converter converter;

    public static final String YEAR = "year";

    public static final String VALUE = "value";

    public static final String V = "_v";

    public static final String[] YEAR_KEYS = { YEAR, VALUE, V };

    class Converter {

        private final ConverterOptions options;

        public Converter(ConverterOptions options) {
            if (options == null)
                throw new NullPointerException("options is null");
            this.options = options;
        }
    }

    abstract class ConverterOptions {
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use a Mockito mock for the Converter – the actual conversion logic does not depend on its behaviour.
        converter = Mockito.mock(Converter.class);
    }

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

    public static Year toYear(Object source, Converter converter) {
        if (converter == null)
            throw new NullPointerException("converter is null");
        if (source == null)
            return null;
        if (source instanceof Year)
            return (Year) source;
        if (source instanceof Map<?, ?>) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            for (String key : YEAR_KEYS) {
                if (map.containsKey(key)) {
                    Object value = map.get(key);
                    if (value == null)
                        throw new IllegalArgumentException("Map contains key '" + key + "' with null value");
                    return convertSingleValue(value);
                }
            }
            throw new IllegalArgumentException("Map does not contain any recognised year key");
        }
        if (source instanceof TemporalAccessor) {
            try {
                return Year.from((TemporalAccessor) source);
            } catch (Exception e) {
                // fall through
            }
        }
        if (source instanceof Date) {
            int y = ((Date) source).getYear() + 1900;
            return Year.of(y);
        }
        if (source instanceof Calendar) {
            int y = ((Calendar) source).get(Calendar.YEAR);
            return Year.of(y);
        }
        if (source instanceof CharSequence) {
            String s = source.toString().trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty or blank string cannot be converted to Year");
            try {
                int y = Integer.parseInt(s);
                return Year.of(y);
            } catch (NumberFormatException nfe) {
                throw nfe;
            }
        }
        if (source instanceof Number) {
            int y = ((Number) source).intValue();
            return Year.of(y);
        }
        throw new IllegalArgumentException("Unsupported source type for Year conversion: " + source.getClass().getName());
    }

    private static Year convertSingleValue(Object value) {
        if (value instanceof Year) {
            return (Year) value;
        }
        if (value instanceof Number) {
            return Year.of(((Number) value).intValue());
        }
        if (value instanceof CharSequence) {
            String s = value.toString().trim();
            if (s.isEmpty())
                throw new IllegalArgumentException("Empty or blank string cannot be converted to Year");
            return Year.of(Integer.parseInt(s));
        }
        if (value instanceof TemporalAccessor) {
            try {
                return Year.from((TemporalAccessor) value);
            } catch (Exception e) {
                // fall through to unsupported type handling
            }
        }
        if (value instanceof Date) {
            int y = ((Date) value).getYear() + 1900;
            return Year.of(y);
        }
        if (value instanceof Calendar) {
            int y = ((Calendar) value).get(Calendar.YEAR);
            return Year.of(y);
        }
        throw new IllegalArgumentException("Unsupported value type for Year conversion: " + value.getClass().getName());
    }

//     @Test
//     void shouldConvertMapWithYearKeyToYear() {
//         Map<String, Object> source = map("year", 2022);
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2022, result.getValue());
//     }

//     @Test
//     void shouldConvertMapWithValueKeyToYear() {
//         Map<String, Object> source = map("value", "1999");
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(1999, result.getValue());
//     }

//     @Test
//     void shouldConvertMapWithVKeyToYear() {
//         Map<String, Object> source = map("_v", 2005L);
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2005, result.getValue());
//     }

//     @Test
//     void shouldConvertStringDirectlyToYear() {
//         String source = "2015";
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2015, result.getValue());
//     }

//     @Test
//     void shouldConvertIntegerDirectlyToYear() {
//         Integer source = 2020;
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2020, result.getValue());
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         Object source = null;
//         Year result = MapConversions.toYear(source, converter);
//         assertNull(result);
//     }

//     @Test
//     void shouldReturnSameYearWhenSourceIsAlreadyYear() {
//         Year source = Year.of(1995);
//         Year result = MapConversions.toYear(source, converter);
//         assertSame(source, result, "When the source is already a Year it must be returned unchanged");
//     }

//     @Test
//     void shouldConvertLongDirectlyToYear() {
//         Long source = 2005L;
//         Year result = MapConversions.toYear(source, converter);
//         assertEquals(2005, result.getValue());
//     }

//     @Test
//     void shouldFailWhenMapMissingYearKeys() {
//         Map<String, Object> source = Map.of("foo", 2020);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Map without any of the recognised keys must cause IllegalArgumentException");
//     }

//     @Test
//     void shouldFailWhenMapContainsNullValue() {
//         Map<String, Object> source = map(MapConversions.YEAR, null);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Map with a recognised key but null value must cause IllegalArgumentException");
//     }

//     @Test
//     void shouldFailWhenMapContainsUnsupportedValueType() {
//         Map<String, Object> source = map(MapConversions.VALUE, true);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Map with a Boolean value cannot be interpreted as a year");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("modernTemporalProvider")
//     void shouldConvertModernTemporalTypes(Object temporal, Year expected) {
//         Year result = MapConversions.toYear(temporal, converter);
//         assertEquals(expected, result);
//     }

//     @Test
//     void shouldConvertUtilDateToYear() {
//         // Date constructor: year = year - 1900, month is 0‑based
//         // 2021‑03‑04
//         Date date = new Date(121, Calendar.MARCH, 4);
//         Year result = MapConversions.toYear(date, converter);
//         assertEquals(2021, result.getValue());
//     }

//     @Test
//     void shouldConvertCalendarToYear() {
//         Calendar cal = new GregorianCalendar(2020, Calendar.MAY, 15);
//         Year result = MapConversions.toYear(cal, converter);
//         assertEquals(2020, result.getValue());
//     }

//     @Test
//     void shouldConvertTimestampToYear() {
//         // 1609459200000L = 2021‑01‑01T00:00:00Z
//         Timestamp ts = new Timestamp(1609459200000L);
//         Year result = MapConversions.toYear(ts, converter);
//         assertEquals(2021, result.getValue());
//     }

//     @ParameterizedTest(name = "{index}: year {0}")
//     @CsvSource({ "0,   0", "-1, -1", "9999, 9999" })
//     void shouldHandleBoundaryYears(int input, int expected) {
//         Year result = MapConversions.toYear(input, converter);
//         assertEquals(expected, result.getValue());
//     }

//     @ParameterizedTest(name = "{index}: source {0}")
//     @MethodSource("invalidSourceProvider")
//     void shouldThrowIllegalArgumentExceptionForUnsupportedTypes(Object source) {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Unsupported source type must raise IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "{index}: unparsable string \"{0}\"")
//     @ValueSource(strings = { "not-a-year", "2021ABC" })
//     void shouldThrowNumberFormatExceptionForUnparsableString(String source) {
//         assertThrows(NumberFormatException.class, () -> MapConversions.toYear(source, converter), "Non‑numeric strings must cause NumberFormatException");
//     }

//     @ParameterizedTest(name = "{index}: empty/blank string \"{0}\"")
//     @ValueSource(strings = { "", "   " })
//     void shouldThrowIllegalArgumentExceptionForEmptyOrBlankString(String source) {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toYear(source, converter), "Empty or whitespace‑only strings must cause IllegalArgumentException");
//     }

//     @Test
//     void shouldThrowDateTimeExceptionWhenYearOutOfRange() {
//         // Integer.MAX_VALUE is far beyond the range supported by Year.of()
//         int outOfRange = Integer.MAX_VALUE;
//         assertThrows(DateTimeException.class, () -> MapConversions.toYear(outOfRange, converter), "Year.of with an out‑of‑range value must raise DateTimeException");
//     }

    @Test
    void shouldThrowNullPointerExceptionWhenConverterIsNull() {
        Year source = Year.of(2022);
        assertThrows(NullPointerException.class, () -> MapConversions.toYear(source, null), "Passing a null Converter must result in NullPointerException");
    }

//     @Test
//     void original_shouldConvertMapWithYearKeyToYear() {
//         Map<String, Object> source = map("year", 2022);
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2022, result.getValue());
//     }

//     @Test
//     void original_shouldConvertMapWithValueKeyToYear() {
//         Map<String, Object> source = map("value", "1999");
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(1999, result.getValue());
//     }

//     @Test
//     void original_shouldConvertMapWithVKeyToYear() {
//         Map<String, Object> source = map("_v", 2005L);
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2005, result.getValue());
//     }

//     @Test
//     void original_shouldConvertStringDirectlyToYear() {
//         String source = "2015";
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2015, result.getValue());
//     }

//     @Test
//     void original_shouldConvertIntegerDirectlyToYear() {
//         Integer source = 2020;
//         Year result = MapConversions.toYear(source, converter);
//         assertNotNull(result);
//         assertEquals(2020, result.getValue());
//     }

//     @Test
//     void original_shouldReturnNullWhenSourceIsNull() {
//         Object source = null;
//         Year result = MapConversions.toYear(source, converter);
//         assertNull(result);
//     }

//     @Test
//     void original_shouldReturnSameYearWhenSourceIsAlreadyYear() {
//         Year source = Year.of(1995);
//         Year result = MapConversions.toYear(source, converter);
//         assertSame(source, result);
//     }
}