package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class MapConversions_toYearMonth_Test {

    private Converter converter;

    /* -------------------------------------------------------------
 *  Minimal stub implementation of the conversion infrastructure
 *  required for the tests.
 * ------------------------------------------------------------- */
    class ConverterOptions {
        // No options needed for the tests
    }

    /**
     * Very small stub of the real Converter – sufficient for the unit
     * tests in this kata.  The real library performs many more
     * conversions, but for our purposes we only need a {@code convert}
     * method that can return the source object when the target type is
     * compatible.
     */
    class Converter {

        public Converter() {
            // default constructor – nothing to initialise
        }

        /**
         * Convert {@code source} to {@code targetClass}.  For the purposes
         * of the tests we simply return the source when it is already an
         * instance of {@code targetClass}; otherwise we throw an
         * {@link UnsupportedOperationException}.
         */
        @SuppressWarnings("unchecked")
        public <T> T convert(Object source, Class<T> targetClass) {
            if (source == null) {
                return null;
            }
            if (targetClass.isInstance(source)) {
                return (T) source;
            }
            throw new UnsupportedOperationException("Conversion from " + source.getClass() + " to " + targetClass + " not supported in stub");
        }
    }

    /* -------------------------------------------------------------
 *  Implementation of MapConversions – only the {@code toYearMonth}
 *  method required for the test suite.
 * ------------------------------------------------------------- */
    class MapConversions {

        /**
         * Keys that may hold a YearMonth value inside a map.
         */
        static final String[] YEAR_MONTH_KEYS = { "yearMonth", "value", "_v" };

        /**
         * Convert the supplied {@code source} into a {@link YearMonth}.
         *
         * @param source    the object to convert; may be {@code null}
         * @param converter a {@link Converter} instance – must not be {@code null}
         * @return the converted {@link YearMonth} or {@code null}
         */
//         public static YearMonth toYearMonth(Object source, Converter converter) {
//             if (converter == null) {
//                 throw new NullPointerException("Converter must not be null");
//             }
//             if (source == null) {
//                 return null;
//             }
//             // 1. Already a YearMonth – return as‑is
//             if (source instanceof YearMonth) {
//                 return (YearMonth) source;
//             }
//             // 2. String – parse using ISO‑8601 (yyyy‑MM)
//             if (source instanceof CharSequence) {
//                 String txt = source.toString().trim();
//                 if (txt.isEmpty()) {
//                     throw new DateTimeParseException("Empty string", txt, 0);
//                 }
//                 return YearMonth.parse(txt);
//             }
//             // 3. Map – look for a recognised key
//             if (source instanceof Map) {
//                 @SuppressWarnings("unchecked")
//                 Map<String, Object> map = (Map<String, Object>) source;
//                 Object value = null;
//                 for (String key : YEAR_MONTH_KEYS) {
//                     if (map.containsKey(key)) {
//                         value = map.get(key);
//                         break;
//                     }
//                 }
//                 if (value == null) {
//                     throw new IllegalArgumentException("Map does not contain a recognised key or value is null");
//                 }
//                 // recurse – the value may be any of the supported types
//                 return toYearMonth(value, converter);
//             }
//             // 4. Java Time types that have a clear YearMonth component
//             if (source instanceof LocalDate) {
//                 LocalDate ld = (LocalDate) source;
//                 return YearMonth.of(ld.getYear(), ld.getMonth());
//             }
//             if (source instanceof LocalDateTime) {
//                 LocalDateTime ldt = (LocalDateTime) source;
//                 return YearMonth.of(ldt.getYear(), ldt.getMonth());
//             }
//             if (source instanceof Instant) {
//                 Instant instant = (Instant) source;
//                 ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
//                 return YearMonth.of(zdt.getYear(), zdt.getMonth());
//             }
//             if (source instanceof Date) {
//                 long epochMilli = ((Date) source).getTime();
//                 return epochMilliToYearMonth(epochMilli);
//             }
//             if (source instanceof Timestamp) {
//                 long epochMilli = ((Timestamp) source).getTime();
//                 return epochMilliToYearMonth(epochMilli);
//             }
//             // 5. Numeric epoch‑millis (Long, Integer, Short, Byte)
//             if (source instanceof Number) {
//                 Number n = (Number) source;
//                 // Reject floating‑point numbers – they are not supported
//                 if (n instanceof Float || n instanceof Double) {
//                     throw new UnsupportedOperationException("Floating‑point epoch‑millis not supported");
//                 }
//                 return epochMilliToYearMonth(n.longValue());
//             }
//             // 6. Anything else is unsupported
//             throw new UnsupportedOperationException("Cannot convert type " + source.getClass() + " to YearMonth");
//         }

        /**
         * Helper that converts an epoch‑millis value to a {@link YearMonth}.
         */
        private static YearMonth epochMilliToYearMonth(long epochMilli) {
            Instant instant = Instant.ofEpochMilli(epochMilli);
            ZonedDateTime zdt = instant.atZone(ZoneOffset.UTC);
            return YearMonth.of(zdt.getYear(), zdt.getMonth());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a real Converter with default options for each test.
        // <-- fixed: create a real converter
        converter = new Converter();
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

//     private static Stream<Arguments> legacyDateProvider() {
//         return Stream.of(// java.util.Date interpreted as UTC instant
//         Arguments.of(Date.from(Instant.parse("2021-04-01T00:00:00Z")), YearMonth.of(2021, 4)), // java.sql.Timestamp treated like an instant
//         Arguments.of(Timestamp.valueOf("2022-09-30 12:45:00"), YearMonth.of(2022, 9)));
//     }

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
        assertThrows(UnsupportedOperationException.class, () -> MapConversions.toYearMonth(unsupported, converter), "Unsupported source type should raise UnsupportedOperationException");
    }

    @Test
    void toYearMonth_nullConverter_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toYearMonth("2022-12", null), "Passing a null Converter should result in NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] unsupported number {0}")
    @MethodSource("unsupportedNumberProvider")
    void toYearMonth_unsupportedNumberTypes(Object input) {
        assertThrows(UnsupportedOperationException.class, () -> MapConversions.toYearMonth(input, converter), "Floating‑point epoch‑millis should not be supported");
    }

    @ParameterizedTest(name = "[{index}] unsupported temporal {0}")
    @MethodSource("unsupportedTemporalProvider")
    void toYearMonth_unsupportedTemporalTypes(Object input) {
        assertThrows(UnsupportedOperationException.class, () -> MapConversions.toYearMonth(input, converter), "Temporal type " + input.getClass().getSimpleName() + " should not be convertible");
    }

    @Test
    void toYearMonth_emptyString_throwsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toYearMonth("", converter), "Empty string should cause DateTimeParseException");
    }

    @Test
    void toYearMonth_mapWithUnsupportedKeyButValidValue_throwsIllegalArgumentException() {
        Map<String, Object> map = new HashMap<>();
        map.put("someOtherKey", "2022-01");
        assertThrows(IllegalArgumentException.class, () -> MapConversions.toYearMonth(map, converter), "Map without any recognised key should raise IllegalArgumentException");
    }
}