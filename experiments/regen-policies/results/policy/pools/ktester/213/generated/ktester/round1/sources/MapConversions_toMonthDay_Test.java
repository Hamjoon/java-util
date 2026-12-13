package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.sql.Timestamp;

class MapConversions_toMonthDay_Test {

    private Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic default time‑zone for date‑time based tests.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone (optional, not required for CI).
        TimeZone.setDefault(null);
    }

    @Test
    void testToMonthDayFromMonthDayInstance() {
        MonthDay md = MonthDay.of(12, 25);
        MonthDay result = MapConversions.toMonthDay(md, converter);
        assertEquals(md, result, "When the source object is already a MonthDay, it should be returned unchanged.");
    }

    @Test
    void testToMonthDayFromMapWithValueKey() {
        MonthDay md = MonthDay.of(7, 4);
        Map<String, Object> map = new HashMap<>();
        map.put("value", md);
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(md, result, "Should extract MonthDay from map using the 'value' key");
    }

    @Test
    void testToMonthDayFromMapWithMonthDayKeyString() {
        // ISO‑8601 format accepted by MonthDay.parse
        String monthDayStr = "--10-31";
        Map<String, Object> map = new HashMap<>();
        map.put("monthDay", monthDayStr);
        MonthDay expected = MonthDay.parse(monthDayStr);
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(expected, result, "Should parse MonthDay from string stored under 'monthDay' key");
    }

    @Test
    void testToMonthDayFromMapWithUnderscoreVKeyString() {
        String monthDayStr = "--02-29";
        Map<String, Object> map = new HashMap<>();
        map.put("_v", monthDayStr);
        MonthDay expected = MonthDay.parse(monthDayStr);
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(expected, result, "Should parse MonthDay from string stored under '_v' key");
    }

    @Test
    void testToMonthDayWithNullSource() {
        MonthDay result = MapConversions.toMonthDay(null, converter);
        assertNull(result, "Converting a null source should return null");
    }

    @Test
    void testToMonthDayFromMapWithMonthDayKey() {
        MonthDay md = MonthDay.of(3, 15);
        Map<String, Object> map = Map.of("monthDay", md);
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(md, result, "Map with key 'monthDay' containing a MonthDay should be extracted.");
    }

    @Test
    void testToMonthDayFromMapWithUnderscoreVKey() {
        MonthDay md = MonthDay.of(1, 1);
        Map<String, Object> map = Map.of("_v", md);
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(md, result, "Map with key '_v' containing a MonthDay should be extracted.");
    }

    @Test
    void testToMonthDayFromMapWithValueKeyLocalDate() {
        LocalDate ld = LocalDate.of(2021, 12, 31);
        Map<String, Object> map = Map.of("value", ld);
        MonthDay expected = MonthDay.of(12, 31);
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertEquals(expected, result, "Map with key 'value' containing a LocalDate should be converted.");
    }

    @Test
    void testToMonthDayFromMapWithUnderscoreVKeyNull() {
        Map<String, Object> map = Map.of("_v", null);
        MonthDay result = MapConversions.toMonthDay(map, converter);
        assertNull(result, "Map with key '_v' whose value is null should return null.");
    }

    @ParameterizedTest(name = "[{index}] string=\"{0}\" → {1}")
    @CsvSource({ "'12-31',          12,31", "'--02-29',        2,29", "'  03-14  ',      3,14", "'  --11-30  ',    11,30" })
    void testToMonthDayFromStringValid(String input, int month, int day) {
        MonthDay expected = MonthDay.of(month, day);
        MonthDay result = MapConversions.toMonthDay(input, converter);
        assertEquals(expected, result, "String '" + input + "' should be parsed to " + expected);
    }

    @Test
    void testToMonthDayFromLocalDate() {
        LocalDate ld = LocalDate.of(2023, 10, 5);
        MonthDay expected = MonthDay.of(10, 5);
        MonthDay result = MapConversions.toMonthDay(ld, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, 2, 28, 14, 30);
        MonthDay expected = MonthDay.of(2, 28);
        MonthDay result = MapConversions.toMonthDay(ldt, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromJavaUtilDate() {
        Instant instant = Instant.parse("2021-06-15T00:00:00Z");
        Date date = Date.from(instant);
        MonthDay expected = MonthDay.of(6, 15);
        MonthDay result = MapConversions.toMonthDay(date, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromTimestamp() {
        Timestamp ts = Timestamp.valueOf("2020-12-31 23:59:59");
        MonthDay expected = MonthDay.of(12, 31);
        MonthDay result = MapConversions.toMonthDay(ts, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromCalendarUTC() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2024, Calendar.APRIL, 30, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        MonthDay expected = MonthDay.of(4, 30);
        MonthDay result = MapConversions.toMonthDay(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromCalendarNonUTC() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/Los_Angeles"));
        cal.set(2025, Calendar.JUNE, 15, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        MonthDay expected = MonthDay.of(6, 15);
        MonthDay result = MapConversions.toMonthDay(cal, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromInstant() {
        Instant instant = Instant.parse("2023-11-22T12:00:00Z");
        MonthDay expected = MonthDay.of(11, 22);
        MonthDay result = MapConversions.toMonthDay(instant, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 5, 20, 10, 15, 0, 0, ZoneOffset.ofHours(-5));
        MonthDay expected = MonthDay.of(5, 20);
        MonthDay result = MapConversions.toMonthDay(odt, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 31, 23, 59, 59, 0, ZoneId.of("Europe/Paris"));
        MonthDay expected = MonthDay.of(8, 31);
        MonthDay result = MapConversions.toMonthDay(zdt, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromYearMonth() {
        YearMonth ym = YearMonth.of(2025, 9);
        // first day of month
        MonthDay expected = MonthDay.of(9, 1);
        MonthDay result = MapConversions.toMonthDay(ym, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromInstantAtEpoch() {
        Instant epoch = Instant.ofEpochMilli(0);
        MonthDay expected = MonthDay.of(1, 1);
        MonthDay result = MapConversions.toMonthDay(epoch, converter);
        assertEquals(expected, result);
    }

    @Test
    void testToMonthDayFromNullSource() {
        MonthDay result = MapConversions.toMonthDay(null, converter);
        assertNull(result, "Converting a null source should return null");
    }

//     @Test
//     void testInvalidConversionUnsupportedType_UUID() {
//         UUID uuid = UUID.randomUUID();
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(uuid, converter), "UUID cannot be converted to MonthDay");
//     }

//     @Test
//     void testInvalidConversionUnsupportedType_Boolean() {
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(Boolean.TRUE, converter), "Boolean cannot be converted to MonthDay");
//     }

//     @Test
//     void testInvalidConversionUnsupportedType_Integer() {
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(42, converter), "Integer cannot be converted to MonthDay");
//     }

//     @Test
//     void testInvalidConversionUnsupportedType_LocalTime() {
//         LocalTime lt = LocalTime.of(14, 30);
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(lt, converter), "LocalTime lacks a date component");
//     }

//     @Test
//     void testInvalidConversionUnsupportedType_OffsetTime() {
//         OffsetTime ot = OffsetTime.of(13, 45, 0, 0, ZoneOffset.UTC);
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(ot, converter), "OffsetTime lacks a date component");
//     }

    @Test
    void testInvalidConversionMalformedString() {
        String bad = "invalid-monthday";
        assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay(bad, converter), "Malformed string should cause DateTimeParseException");
    }

    @Test
    void testInvalidConversionEmptyString() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("", converter), "Empty string cannot be parsed");
    }

    @Test
    void testInvalidConversionWhitespaceOnlyString() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("   \t  ", converter), "Whitespace‑only string should fail parsing");
    }

    @Test
    void testInvalidConversionStringInvalidMonth() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("13-01", converter), "Month 13 is out of range");
    }

    @Test
    void testInvalidConversionStringInvalidDay() {
        assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay("02-30", converter), "February 30 is invalid");
    }

//     @Test
//     void testInvalidConversionEmptyMap() {
//         Map<String, Object> empty = Collections.emptyMap();
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(empty, converter), "Empty map should raise ConversionException");
//     }

//     @Test
//     void testInvalidConversionMapUnrelatedKeys() {
//         Map<String, Object> map = Map.of("foo", "bar");
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(map, converter), "Map without recognised keys should raise ConversionException");
//     }

//     @Test
//     void testInvalidConversionMapUnsupportedValueType() {
//         Map<String, Object> map = Map.of("monthDay", new Object());
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(map, converter), "Map with recognised key but unsupported value type should raise ConversionException");
//     }

    @Test
    void testInvalidConversionMapMalformedStringValue() {
        Map<String, Object> map = Map.of("monthDay", "bad-format");
        assertThrows(DateTimeParseException.class, () -> MapConversions.toMonthDay(map, converter), "Map with malformed string value should raise DateTimeParseException");
    }

//     @Test
//     void testInvalidConversionMapListValue() {
//         Map<String, Object> map = Map.of("value", List.of("12-31"));
//         assertThrows(ConversionException.class, () -> MapConversions.toMonthDay(map, converter), "Map with List value cannot be converted to MonthDay");
//     }
}