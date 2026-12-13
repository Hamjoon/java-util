package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import java.time.*;
import java.util.*;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class MapConversions_toOffsetDateTime_Test {

    /**
     * The Converter instance used for all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance – the default options are sufficient for the tests.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        converter = null;
    }

    /**
     * Verify that passing an {@link OffsetDateTime} instance returns the same instance
     * (i.e. the conversion is a no‑op for the correct target type).
     */
    @Test
    void shouldReturnSameInstanceWhenSourceIsOffsetDateTime() {
        // given
        OffsetDateTime now = OffsetDateTime.now();
        // when
        OffsetDateTime result = MapConversions.toOffsetDateTime(now, converter);
        // then
        assertSame(now, result, "Conversion of an OffsetDateTime should return the original instance");
    }

    /**
     * Verify that a map containing a {@code "value"} key with an ISO‑8601 string is correctly
     * converted to an {@link OffsetDateTime}.
     */
    @Test
    void shouldConvertMapWithValueKeyStringToOffsetDateTime() {
        // given
        String isoString = "2023-01-02T03:04:05+02:00";
        Map<String, Object> map = new HashMap<>();
        // matches the OFFSET_KEYS entry "value"
        map.put("value", isoString);
        // when
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        // then
        assertNotNull(result, "Result must not be null");
        assertEquals(OffsetDateTime.parse(isoString), result, "The ISO‑8601 string should be parsed into the expected OffsetDateTime");
    }

    /**
     * Verify that a map containing the {@code "_v"} key with an epoch‑millis {@code Long}
     * value is converted to an {@link OffsetDateTime} at UTC.
     */
    @Test
    void shouldConvertMapWithEpochMillisKeyToOffsetDateTime() {
        // given
        // corresponds to 2023‑01‑02T03:04:05Z
        long epochMillis = 1_672_611_845_000L;
        Map<String, Object> map = new HashMap<>();
        // matches the OFFSET_KEYS entry "_v"
        map.put("_v", epochMillis);
        // when
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        // then
        OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
        assertNotNull(result, "Result must not be null");
        assertEquals(expected, result, "Epoch millis should be interpreted as UTC and converted to the correct OffsetDateTime");
    }

    /**
     * Verify that a {@code null} source yields {@code null} for the target type.
     */
    @Test
    void shouldReturnNullWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        OffsetDateTime result = MapConversions.toOffsetDateTime(source, converter);
        // then
        assertNull(result, "Converting null should produce null for object target types");
    }

    /**
     * Verify that an unsupported source type (e.g., an Integer) results in a {@code null}
     * rather than throwing an exception – this mirrors the behaviour of {@link Converter}
     * for unsupported map conversions.
     */
    @Test
    void shouldReturnNullForUnsupportedSourceType() {
        // given
        Integer unsupported = 42;
        // when
        OffsetDateTime result = MapConversions.toOffsetDateTime(unsupported, converter);
        // then
        assertNull(result, "Unsupported source types should result in null rather than an exception");
    }

    @Test
    void shouldConvertMapWithOffsetDateTimeKeyString() {
        String iso = "2023-08-15T13:45:30+02:00";
        Map<String, Object> map = Map.of(MapConversions.OFFSET_DATE_TIME, iso);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.parse(iso), result);
    }

    @Test
    void shouldConvertMapWithValueKeyString() {
        String iso = "2023-08-15T13:45:30+02:00";
        Map<String, Object> map = Map.of(MapConversions.VALUE, iso);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.parse(iso), result);
    }

    @Test
    void shouldConvertMapWithVKeyString() {
        String iso = "2023-08-15T13:45:30+02:00";
        Map<String, Object> map = Map.of(MapConversions.V, iso);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.parse(iso), result);
    }

    @Test
    void shouldConvertMapWithEpochMillisLong() {
        // 2023‑08‑15T13:45:30Z
        long epochMillis = 1692101130000L;
        Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, epochMillis);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertMapWithEpochMillisString() {
        String epochString = "1692101130000";
        Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, epochString);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        OffsetDateTime expected = Instant.ofEpochMilli(Long.parseLong(epochString)).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldParsePlainIsoString() {
        String iso = "2023-08-15T13:45:30+02:00";
        OffsetDateTime result = MapConversions.toOffsetDateTime(iso, converter);
        assertEquals(OffsetDateTime.parse(iso), result);
    }

    @Test
    void shouldParseStringBuilder() {
        StringBuilder sb = new StringBuilder("2023-08-15T13:45:30+02:00");
        OffsetDateTime result = MapConversions.toOffsetDateTime(sb, converter);
        assertEquals(OffsetDateTime.parse(sb.toString()), result);
    }

    @Test
    void shouldParseCharBuffer() {
        CharBuffer cb = CharBuffer.wrap("2023-08-15T13:45:30+02:00");
        OffsetDateTime result = MapConversions.toOffsetDateTime(cb, converter);
        assertEquals(OffsetDateTime.parse(cb.toString()), result);
    }

    @Test
    void shouldConvertLongEpochMillis() {
        long epochMillis = 1692101130000L;
        OffsetDateTime result = MapConversions.toOffsetDateTime(epochMillis, converter);
        OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertIntegerEpochMillis() {
        // Use a value that safely fits into an int to avoid overflow.
        // corresponds to 1970‑01‑19T15:33:20Z
        int epochInt = 1_600_000_000;
        OffsetDateTime result = MapConversions.toOffsetDateTime(epochInt, converter);
        OffsetDateTime expected = Instant.ofEpochMilli(epochInt).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertDateInstance() {
        long epochMillis = 1692101130000L;
        Date date = new Date(epochMillis);
        OffsetDateTime result = MapConversions.toOffsetDateTime(date, converter);
        OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertTimestampInstance() {
        long epochMillis = 1692101130000L;
        Timestamp ts = Timestamp.from(Instant.ofEpochMilli(epochMillis));
        OffsetDateTime result = MapConversions.toOffsetDateTime(ts, converter);
        OffsetDateTime expected = Instant.ofEpochMilli(epochMillis).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertInstantInstance() {
        long epochMillis = 1692101130000L;
        Instant instant = Instant.ofEpochMilli(epochMillis);
        OffsetDateTime result = MapConversions.toOffsetDateTime(instant, converter);
        OffsetDateTime expected = instant.atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldConvertZonedDateTimeInstance() {
        ZonedDateTime zdt = ZonedDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(2));
        OffsetDateTime result = MapConversions.toOffsetDateTime(zdt, converter);
        OffsetDateTime expected = OffsetDateTime.of(2023, 8, 15, 13, 45, 30, 0, ZoneOffset.ofHours(2));
        assertEquals(expected, result);
    }

    @Test
    void shouldPreferOffsetDateTimeKeyOverOthers() {
        Map<String, Object> map = Map.of(MapConversions.OFFSET_DATE_TIME, "2023-08-15T13:45:30+02:00", MapConversions.VALUE, "2023-01-01T00:00:00+00:00");
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.parse("2023-08-15T13:45:30+02:00"), result);
    }

    @Test
    void shouldPreferValueKeyWhenOffsetDateTimeMissing() {
        Map<String, Object> map = Map.of(MapConversions.VALUE, "2023-01-01T00:00:00+00:00", MapConversions.V, "2022-12-31T23:59:59+00:00");
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        assertEquals(OffsetDateTime.parse("2023-01-01T00:00:00+00:00"), result);
    }

    @Test
    void shouldReturnOffsetDateTimeFromMapValueKeyWhenValueIsAlreadyOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.parse("2023-08-15T13:45:30+02:00");
        Map<String, Object> map = Map.of(MapConversions.VALUE, odt);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        assertSame(odt, result);
    }

    @Test
    void shouldConvertMapWithEpochMillisIntegerValue() {
        // fits in int
        int epochInt = 1_600_000_000;
        Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, epochInt);
        OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
        OffsetDateTime expected = Instant.ofEpochMilli(epochInt).atOffset(ZoneOffset.UTC);
        assertEquals(expected, result);
    }

    @Test
    void shouldThrowNullPointerExceptionWhenSourceIsNull() {
        assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(null, converter));
    }

//     @Test
//     void shouldThrowConversionExceptionForUnsupportedSourceType() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(new Object(), converter));
//     }

//     @Test
//     void shouldThrowConversionExceptionForEmptyMap() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(Map.of(), converter));
//     }

//     @Test
//     void shouldThrowConversionExceptionForMapWithUnrelatedKey() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(Map.of("foo", "bar"), converter));
//     }

    @Test
    void shouldThrowDateTimeParseExceptionForInvalidIsoString() {
        String bad = "2023-13-40T25:61:61+99:99";
        assertThrows(DateTimeParseException.class, () -> MapConversions.toOffsetDateTime(bad, converter));
    }

    @Test
    void shouldThrowNullPointerExceptionWhenOffsetDateTimeKeyValueIsNull() {
        Map<String, Object> map = Map.of(MapConversions.OFFSET_DATE_TIME, null);
        assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, converter));
    }

    @Test
    void shouldThrowNumberFormatExceptionWhenEpochMillisIsNonNumericString() {
        Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, "notANumber");
        assertThrows(NumberFormatException.class, () -> MapConversions.toOffsetDateTime(map, converter));
    }

//     @Test
//     void shouldThrowConversionExceptionForLocalDate() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(LocalDate.of(2023, 8, 15), converter));
//     }

//     @Test
//     void shouldThrowConversionExceptionForLocalTime() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(LocalTime.of(13, 45, 30), converter));
//     }

//     @Test
//     void shouldThrowConversionExceptionForYearMonth() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(YearMonth.of(2023, 8), converter));
//     }

//     @Test
//     void shouldThrowConversionExceptionForYear() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(Year.of(2023), converter));
//     }

//     @Test
//     void shouldThrowConversionExceptionForOffsetTime() {
//         assertThrows(ConversionException.class, () -> MapConversions.toOffsetDateTime(OffsetTime.of(13, 45, 30, 0, ZoneOffset.ofHours(2)), converter));
//     }
}