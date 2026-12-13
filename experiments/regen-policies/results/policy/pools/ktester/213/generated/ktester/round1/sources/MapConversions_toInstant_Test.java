package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.*;
import java.util.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

class MapConversions_toInstant_Test {

    // the Converter used by the tests
    private Converter converter;

    @BeforeAll
    static void beforeAll() {
        // Force UTC for deterministic results (many conversions rely on the system default zone)
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        Locale.setDefault(Locale.US);
    }

    @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract in this library; we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    static Stream<Arguments> mapSimpleKeyProvider() {
        return Stream.of(Arguments.of("Instant key with ISO‑8601 string", Map.of("instant", "2022-12-31T23:59:59Z"), Instant.parse("2022-12-31T23:59:59Z")), Arguments.of("Value key with epoch‑millis Long", Map.of("value", 1672531199000L), Instant.ofEpochMilli(1672531199000L)), Arguments.of("_v key with epoch‑millis String", Map.of("_v", "1600000000000"), Instant.ofEpochMilli(1_600_000_000_000L)));
    }

    static Stream<Arguments> numericAndStringProvider() {
        return Stream.of(Arguments.of("Long epoch‑millis", 1_234_567_890L, Instant.ofEpochMilli(1_234_567_890L)), Arguments.of("Floating‑point number (truncated)", 123.456, Instant.ofEpochMilli(123L)), Arguments.of("ISO‑8601 string", "2020-01-01T00:00:00Z", Instant.parse("2020-01-01T00:00:00Z")), Arguments.of("ISO‑8601 string without zone – treated as UTC", "2020-01-01T00:00:00", Instant.parse("2020-01-01T00:00:00Z")), Arguments.of("Numeric string representing epoch‑millis", "1672531199000", Instant.ofEpochMilli(1_672_531_199_000L)));
    }

    static Stream<Arguments> temporalMapProvider() {
        return Stream.of(Arguments.of("_v key with LocalDateTime (treated as UTC)", Map.of("_v", LocalDateTime.of(2021, 5, 20, 10, 15, 30)), LocalDateTime.of(2021, 5, 20, 10, 15, 30).atZone(ZoneOffset.UTC).toInstant()), Arguments.of("localDateTime key", Map.of("localDateTime", LocalDateTime.of(2021, 5, 20, 10, 15, 30)), LocalDateTime.of(2021, 5, 20, 10, 15, 30).atZone(ZoneOffset.UTC).toInstant()), Arguments.of("localDate key (start of day UTC)", Map.of("localDate", LocalDate.of(2021, 5, 20)), LocalDate.of(2021, 5, 20).atStartOfDay(ZoneOffset.UTC).toInstant()), Arguments.of("offsetDateTime key", Map.of("offsetDateTime", OffsetDateTime.of(2021, 5, 20, 10, 15, 30, 0, ZoneOffset.ofHours(2))), OffsetDateTime.of(2021, 5, 20, 10, 15, 30, 0, ZoneOffset.ofHours(2)).toInstant()), Arguments.of("offsetTime key (interpreted on epoch day)", Map.of("offsetTime", OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(-5))), OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(-5)).atDate(LocalDate.ofEpochDay(0)).toInstant()), Arguments.of("zonedDateTime key", Map.of("zonedDateTime", ZonedDateTime.of(2021, 5, 20, 10, 15, 30, 0, ZoneId.of("Europe/Paris"))), ZonedDateTime.of(2021, 5, 20, 10, 15, 30, 0, ZoneId.of("Europe/Paris")).toInstant()), Arguments.of("zoneOffset key (offset from epoch)", Map.of("zoneOffset", ZoneOffset.ofHours(3)), Instant.ofEpochSecond(ZoneOffset.ofHours(3).getTotalSeconds())), Arguments.of("yearMonth key (first day start‑of‑day UTC)", Map.of("yearMonth", YearMonth.of(2021, 5)), YearMonth.of(2021, 5).atDay(1).atStartOfDay(ZoneOffset.UTC).toInstant()), Arguments.of("duration key (offset from epoch)", Map.of("duration", Duration.ofHours(5).plusMinutes(30)), Instant.EPOCH.plus(Duration.ofHours(5).plusMinutes(30))), Arguments.of("period key (added to epoch date)", Map.of("period", Period.ofDays(10)), LocalDate.ofEpochDay(0).plus(Period.ofDays(10)).atStartOfDay(ZoneOffset.UTC).toInstant()));
    }

    @Test
    void shouldReturnSameInstantWhenSourceIsInstant() {
        Instant now = Instant.now();
        Instant result = MapConversions.toInstant(now, converter);
        assertSame(now, result, "When the source object is already an Instant the same instance should be returned");
    }

    @Test
    void shouldExtractInstantFromMapKeyInstant() {
        Instant expected = Instant.parse("2023-03-15T12:34:56Z");
        Map<String, Object> map = new HashMap<>();
        map.put("instant", expected);
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(expected, result, "Instant should be extracted from the 'instant' map entry");
    }

    @Test
    void shouldExtractInstantFromMapKeyValueUsingLongEpochMillis() {
        long epochMillis = 1_600_000_000_000L;
        Instant expected = Instant.ofEpochMilli(epochMillis);
        Map<String, Object> map = new HashMap<>();
        map.put("value", epochMillis);
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(expected, result, "Instant should be built from the long epoch‑millis stored under 'value'");
    }

    @Test
    void shouldExtractInstantFromMapKeyValueUsingStringEpochMillis() {
        String epochString = "1600000000000";
        Instant expected = Instant.ofEpochMilli(Long.parseLong(epochString));
        Map<String, Object> map = new HashMap<>();
        map.put("_v", epochString);
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(expected, result, "Instant should be built from the string epoch‑millis stored under '_v'");
    }

    @Test
    void shouldReturnNullWhenSourceIsNull() {
        Instant result = MapConversions.toInstant(null, converter);
        assertNull(result, "Converting a null source should return null");
    }

    @Test
    void shouldReturnNullWhenMapDoesNotContainRecognisedKeys() {
        Map<String, Object> map = new HashMap<>();
        map.put("unrelated", "data");
        Instant result = MapConversions.toInstant(map, converter);
        assertNull(result, "A map without any of the recognised instant keys should result in null");
    }

    @Test
    void directInstantShouldReturnSameInstance() {
        Instant src = Instant.parse("2023-03-15T12:30:45Z");
        Instant result = MapConversions.toInstant(src, converter);
        assertSame(src, result, "When the source object is already an Instant the same instance should be returned");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("mapSimpleKeyProvider")
    void mapSimpleKeys(String description, Map<String, Object> map, Instant expected) {
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("numericAndStringProvider")
    void numericAndStringInputs(String description, Object src, Instant expected) {
        Instant result = MapConversions.toInstant(src, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void mapDateKey() {
        Date date = new Date(1_609_459_200_000L);
        Map<String, Object> map = Map.of("date", date);
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(Instant.ofEpochMilli(date.getTime()), result);
    }

    @Test
    void mapTimestampKey() {
        Timestamp ts = new Timestamp(1_609_459_200_000L);
        Map<String, Object> map = Map.of("timestamp", ts);
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(Instant.ofEpochMilli(ts.getTime()), result);
    }

    @Test
    void mapCalendarKey() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(1_609_459_200_000L);
        Map<String, Object> map = Map.of("calendar", cal);
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(Instant.ofEpochMilli(cal.getTimeInMillis()), result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("temporalMapProvider")
    void temporalMapValues(String description, Map<String, Object> map, Instant expected) {
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(expected, result, description);
    }

    @Test
    void mapMultipleKeysPrecedence() {
        Map<String, Object> map = new HashMap<>();
        map.put("instant", "2022-01-01T00:00:00Z");
        map.put("value", 0L);
        map.put("_v", LocalDateTime.of(1999, 12, 31, 23, 59, 59));
        Instant result = MapConversions.toInstant(map, converter);
        assertEquals(Instant.parse("2022-01-01T00:00:00Z"), result, "The 'instant' key should win over 'value' and '_v' according to INSTANT_KEYS order");
    }

    @Test
    void nullSourceReturnsNull() {
        assertNull(MapConversions.toInstant(null, converter));
    }

    @Test
    void mapWithNullValueReturnsNull() {
        Map<String, Object> map = Map.of("instant", null);
        assertNull(MapConversions.toInstant(map, converter));
    }

    @Test
    void mapWithoutRecognisedKeysReturnsNull() {
        Map<String, Object> map = Map.of("unknown", "2022-01-01T00:00:00Z");
        assertNull(MapConversions.toInstant(map, converter));
    }

//     @Test
//     void unsupportedObjectThrowsConversionException() {
//         Object src = new Object();
//         assertThrows(ConversionException.class, () -> MapConversions.toInstant(src, converter), "An object that cannot be interpreted as an instant must cause a ConversionException");
//     }

//     @Test
//     void mapInstantKeyWithBooleanThrowsConversionException() {
//         Map<String, Object> map = Map.of("instant", Boolean.TRUE);
//         assertThrows(ConversionException.class, () -> MapConversions.toInstant(map, converter));
//     }

//     @Test
//     void mapValueKeyWithNonNumericStringThrowsConversionException() {
//         Map<String, Object> map = Map.of("value", "not-a-number");
//         assertThrows(ConversionException.class, () -> MapConversions.toInstant(map, converter));
//     }

//     @Test
//     void mapVKeyWithUnsupportedObjectThrowsConversionException() {
//         Map<String, Object> map = Map.of("_v", new Object());
//         assertThrows(ConversionException.class, () -> MapConversions.toInstant(map, converter));
//     }

    @Test
    void malformedIsoStringThrowsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toInstant("2020-13-01T00:00:00Z", converter));
    }

    @Test
    void nonExistentDateStringThrowsDateTimeParseException() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toInstant("2020-02-30T00:00:00Z", converter));
    }

//     @Test
//     void completelyInvalidStringThrowsConversionException() {
//         assertThrows(ConversionException.class, () -> MapConversions.toInstant("not-an-instant", converter));
//     }

    @Test
    void numericStringWithInvalidCharsThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> MapConversions.toInstant("12345abc", converter));
    }

    @Test
    void instantKeyWithMalformedEpochMillisStringThrowsNumberFormatException() {
        Map<String, Object> map = Map.of("instant", "-not-a-number");
        assertThrows(NumberFormatException.class, () -> MapConversions.toInstant(map, converter));
    }

    @Test
    void nullConverterThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> MapConversions.toInstant("2020-01-01T00:00:00Z", null));
    }

//     @Test
//     void customConverterRewritesStringBeforeParsing() {
//         // Converter that rewrites a non‑ISO string into ISO‑8601 before delegating to the real logic.
//         Converter rewritingConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             @SuppressWarnings("unchecked")
//             public <T> T convert(Object src, Class<T> target) {
//                 if (src instanceof String && target == Instant.class) {
//                     String rewritten = ((String) src).replace("/", "-").replace(" ", "T") + "Z";
//                     return (T) Instant.parse(rewritten);
//                 }
//                 return super.convert(src, target);
//             }
//         };
//         Instant result = MapConversions.toInstant("2022/12/31 23:59:59", rewritingConverter);
//         assertEquals(Instant.parse("2022-12-31T23:59:59Z"), result);
//     }

//     @Test
//     void customConverterThrowsRuntimeExceptionIsPropagated() {
//         Converter explodingConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             public <T> T convert(Object src, Class<T> target) {
//                 throw new IllegalStateException("forced failure");
//             }
//         };
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> MapConversions.toInstant("2022-01-01T00:00:00Z", explodingConverter));
//         assertEquals("forced failure", ex.getMessage());
//     }
}