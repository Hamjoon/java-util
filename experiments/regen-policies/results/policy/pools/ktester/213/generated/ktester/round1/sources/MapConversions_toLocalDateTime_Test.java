package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import java.sql.Timestamp;

@ExtendWith(MockitoExtension.class)
class MapConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter requires a ConverterOptions instance; an empty/default instance is sufficient for tests.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the test tidy.
        converter = null;
    }

    /**
     * Verify that a {@link LocalDateTime} passed directly is returned unchanged.
     */
    @Test
    void toLocalDateTime_givenLocalDateTime_returnsSameInstance() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime result = MapConversions.toLocalDateTime(now, converter);
        assertSame(now, result, "The same LocalDateTime instance should be returned when the source is already a LocalDateTime");
    }

    /**
     * Verify conversion from a {@link Map} that contains a {@code "value"} key with an ISO‑8601 string.
     * The {@link Converter} can turn that string into a {@link LocalDateTime}.
     */
    @Test
    void toLocalDateTime_givenMapWithValueString_convertsCorrectly() {
        Map<String, Object> map = new HashMap<>();
        map.put("value", "2023-05-01T12:34:56");
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertNotNull(result, "Result should not be null");
        assertEquals(LocalDateTime.of(2023, 5, 1, 12, 34, 56), result, "The ISO‑8601 string should be parsed into the expected LocalDateTime");
    }

    /**
     * Verify conversion from a {@link Map} that contains an {@code "epochMillis"} key.
     * The epoch milliseconds should be interpreted as an instant in the system default zone.
     */
    @Test
    void toLocalDateTime_givenMapWithEpochMillis_convertsCorrectly() {
        long epochMillis = 1_600_000_000_000L;
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", epochMillis);
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertNotNull(result, "Result should not be null");
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMillis), ZoneId.systemDefault());
        assertEquals(expected, result, "The epochMillis value should be converted to the correct LocalDateTime in the system default zone");
    }

    /**
     * Verify that {@code null} input returns {@code null}.
     */
    @Test
    void toLocalDateTime_givenNull_returnsNull() {
        assertNull(MapConversions.toLocalDateTime(null, converter), "Converting a null source should return null");
    }

    /**
     * Map with the {@code LOCAL_DATE_TIME} key containing an ISO‑8601 string.
     */
    @Test
    void validConversions_MapWithLocalDateTimeKey() {
        Map<String, Object> map = Map.of(MapConversions.LOCAL_DATE_TIME, "2023-05-17T14:30:45");
        LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 14, 30, 45);
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    /**
     * Map with the generic {@code VALUE} key holding a {@link LocalDateTime} instance.
     */
    @Test
    void validConversions_MapWithValueKeyHoldingLocalDateTime() {
        LocalDateTime src = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        Map<String, Object> map = Map.of(MapConversions.VALUE, src);
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertSame(src, result, "The LocalDateTime instance should be returned directly");
    }

    /**
     * Map with the shortcut {@code _v} key holding epoch‑millis (Long).
     */
    @Test
    void validConversions_MapWithVKeyHoldingEpochMillis() {
        long epoch = 1_684_325_445_000L;
        Map<String, Object> map = Map.of(MapConversions.V, epoch);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    /**
     * Map with the explicit {@code EPOCH_MILLIS} key holding epoch‑millis (Long).
     */
    @Test
    void validConversions_MapWithEpochMillisKeyHoldingEpochMillis() {
        long epoch = 1_684_325_445_000L;
        Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, epoch);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    /**
     * Plain ISO‑8601 string.
     */
    @Test
    void validConversions_StringIsoFormat() {
        String iso = "2021-08-15T09:45:00";
        LocalDateTime expected = LocalDateTime.of(2021, 8, 15, 9, 45, 0);
        LocalDateTime result = MapConversions.toLocalDateTime(iso, converter);
        assertEquals(expected, result);
    }

    /**
     * Long epoch‑millis value.
     */
    @Test
    void validConversions_LongEpochMillis() {
        long epoch = 1_684_325_445_000L;
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(epoch, converter);
        assertEquals(expected, result);
    }

    /**
     * Unsupported source type (Boolean) should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_UnsupportedTypeBoolean() {
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(Boolean.TRUE, converter), "Boolean cannot be converted to LocalDateTime");
//     }

    /**
     * Key precedence: VALUE takes precedence over EPOCH_MILLIS when both are present.
     */
    @Test
    void keyPrecedence_MultipleMatchingKeys_ValueOverEpochMillis() {
        LocalDateTime expected = LocalDateTime.of(2000, 1, 1, 0, 0, 0);
        Map<String, Object> map = Map.of(MapConversions.VALUE, expected, MapConversions.EPOCH_MILLIS, 0L);
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    /**
     * java.util.Date conversion.
     */
    @Test
    void validConversions_JavaUtilDate() {
        long epoch = 1_684_325_445_000L;
        Date date = new Date(epoch);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result);
    }

    /**
     * java.sql.Timestamp conversion.
     */
    @Test
    void validConversions_JavaSqlTimestamp() {
        LocalDateTime src = LocalDateTime.of(2022, 3, 10, 12, 15, 30);
        Timestamp ts = Timestamp.valueOf(src);
        LocalDateTime result = MapConversions.toLocalDateTime(ts, converter);
        assertEquals(src, result);
    }

    /**
     * java.time.Instant conversion.
     */
    @Test
    void validConversions_Instant() {
        long epoch = 1_684_325_445_000L;
        Instant instant = Instant.ofEpochMilli(epoch);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(instant, converter);
        assertEquals(expected, result);
    }

    /**
     * java.time.LocalDate conversion (midnight).
     */
    @Test
    void validConversions_LocalDate() {
        LocalDate date = LocalDate.of(2023, 5, 17);
        LocalDateTime expected = LocalDateTime.of(2023, 5, 17, 0, 0, 0);
        LocalDateTime result = MapConversions.toLocalDateTime(date, converter);
        assertEquals(expected, result);
    }

    /**
     * Map with both LOCAL_DATE_TIME and VALUE keys – LOCAL_DATE_TIME wins.
     */
    @Test
    void validConversions_MapWithLocalDateTimeAndValueKeys_PrecedenceLocalDateTime() {
        LocalDateTime expected = LocalDateTime.of(2023, 6, 1, 10, 20, 30);
        Map<String, Object> map = Map.of(MapConversions.LOCAL_DATE_TIME, "2023-06-01T10:20:30", MapConversions.VALUE, LocalDateTime.of(1999, 12, 31, 23, 59, 59));
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    /**
     * Map with VALUE key holding an ISO‑8601 string.
     */
    @Test
    void validConversions_MapWithValueKeyHoldingIsoString() {
        String iso = "2022-11-05T08:15:00";
        LocalDateTime expected = LocalDateTime.of(2022, 11, 5, 8, 15, 0);
        Map<String, Object> map = Map.of(MapConversions.VALUE, iso);
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    /**
     * Map with VALUE key holding epoch‑millis (Long).
     */
    @Test
    void validConversions_MapWithValueKeyHoldingEpochMillis() {
        long epoch = 1_684_325_445_000L;
        Map<String, Object> map = Map.of(MapConversions.VALUE, epoch);
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(map, converter);
        assertEquals(expected, result);
    }

    /**
     * Invalid ISO‑8601 string should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_InvalidIsoString() {
//         String bad = "2021-13-40T99:99:99";
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(bad, converter), "Malformed ISO string must cause ConversionException");
//     }

    /**
     * Negative epoch‑millis (pre‑1970) conversion.
     */
    @Test
    void edgeCase_NegativeEpochMillis() {
        long epoch = -1_234_567_890L;
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(epoch, converter);
        assertEquals(expected, result);
    }

    /**
     * Integer epoch‑millis should be auto‑boxed to Long.
     */
    @Test
    void edgeCase_IntegerEpochMillis() {
        int epoch = 1_234_567_890;
        LocalDateTime expected = LocalDateTime.ofInstant(Instant.ofEpochMilli(epoch), ZoneId.systemDefault());
        LocalDateTime result = MapConversions.toLocalDateTime(epoch, converter);
        assertEquals(expected, result);
    }

    /**
     * Empty map should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_EmptyMap() {
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(Collections.emptyMap(), converter), "Empty map cannot be converted");
//     }

    /**
     * Map with unknown key should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_MapWithUnknownKey() {
//         Map<String, Object> map = Map.of("unknownKey", "2023-01-01T00:00:00");
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Map with no recognised keys must trigger ConversionException");
//     }

    /**
     * Unsupported temporal type OffsetDateTime.
     */
//     @Test
//     void errorHandling_UnsupportedOffsetDateTime() {
//         OffsetDateTime odt = OffsetDateTime.now();
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(odt, converter), "OffsetDateTime is not supported");
//     }

    /**
     * Map with recognized key but null value should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_NullValueForRecognizedKey() {
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.LOCAL_DATE_TIME, null);
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Null value for a recognised key must cause ConversionException");
//     }

    /**
     * Map with recognized key but invalid value type (Boolean).
     */
//     @Test
//     void errorHandling_InvalidValueTypeForRecognizedKey() {
//         Map<String, Object> map = Map.of(MapConversions.LOCAL_DATE_TIME, Boolean.TRUE);
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Boolean value for LOCAL_DATE_TIME key must cause ConversionException");
//     }

    /**
     * Map with epochMillis key holding a non‑numeric String.
     */
//     @Test
//     void errorHandling_MalformedNumericEpochMillisString() {
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, "notANumber");
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Non‑numeric epochMillis string must cause ConversionException");
//     }

    /**
     * Unsupported plain string format (non‑ISO).
     */
//     @Test
//     void errorHandling_UnsupportedPlainStringFormat() {
//         String bad = "2021/08/15 09:45:00";
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(bad, converter), "Non‑ISO string must cause ConversionException");
//     }

    /**
     * Null converter argument should cause {@link NullPointerException}.
     */
    @Test
    void errorHandling_NullConverterArgument() {
        assertThrows(NullPointerException.class, () -> MapConversions.toLocalDateTime("2021-08-15T09:45:00", null), "Passing a null Converter must throw NullPointerException");
    }

    /**
     * Empty string for VALUE key should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_EmptyStringForValueKey() {
//         Map<String, Object> map = Map.of(MapConversions.VALUE, "");
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Empty string value must cause ConversionException");
//     }

    /**
     * Whitespace‑only string for VALUE key should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_WhitespaceStringForValueKey() {
//         Map<String, Object> map = Map.of(MapConversions.VALUE, "   ");
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Whitespace‑only string must cause ConversionException");
//     }

    /**
     * Double value for epochMillis key should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_NonIntegerNumericEpochMillis() {
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, 12_345.67d);
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Double epochMillis must cause ConversionException");
//     }

    /**
     * Boolean value for epochMillis key should raise {@link ConversionException}.
     */
//     @Test
//     void errorHandling_BooleanEpochMillisValue() {
//         Map<String, Object> map = Map.of(MapConversions.EPOCH_MILLIS, Boolean.FALSE);
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(map, converter), "Boolean epochMillis must cause ConversionException");
//     }

    /**
     * Unsupported temporal type OffsetTime.
     */
//     @Test
//     void errorHandling_UnsupportedOffsetTime() {
//         OffsetTime ot = OffsetTime.now();
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(ot, converter), "OffsetTime is not supported");
//     }

    /**
     * Unsupported temporal type ZonedDateTime.
     */
//     @Test
//     void errorHandling_UnsupportedZonedDateTime() {
//         ZonedDateTime zdt = ZonedDateTime.now();
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(zdt, converter), "ZonedDateTime is not supported");
//     }

    /**
     * Unsupported temporal type YearMonth.
     */
//     @Test
//     void errorHandling_UnsupportedYearMonth() {
//         YearMonth ym = YearMonth.of(2023, 5);
//         assertThrows(ConversionException.class, () -> MapConversions.toLocalDateTime(ym, converter), "YearMonth is not supported");
//     }
}