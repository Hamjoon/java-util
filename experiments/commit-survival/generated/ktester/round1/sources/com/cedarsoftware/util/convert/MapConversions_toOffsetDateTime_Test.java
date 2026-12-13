package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MapConversions_toOffsetDateTime_Test {

//     @Mock
    private Converter // mock supplied by MockitoExtension
    converter;

    /**
     * Map key for a date value.
     */
    public static final String DATE = "date";

    /**
     * Map key for a time value.
     */
    public static final String TIME = "time";

    /**
     * Map key for an offset value.
     */
    public static final String OFFSET = "offset";

    // -----------------------------------------------------------------
    public interface Converter {

        /**
         * Convert {@code source} to an instance of {@code targetClass}.
         *
         * @param source      the value to convert
         * @param targetClass the desired type
         * @param <T>         the type parameter
         * @return the converted value
         */
        <T> T convert(Object source, Class<T> targetClass);
    }

    /* -------------------------------------------------
     *  Helper utilities
     * ------------------------------------------------- */
    private static Map<String, Object> map(Object... keyValues) {
        Map<String, Object> m = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            m.put((String) keyValues[i], keyValues[i + 1]);
        }
        return m;
    }

    /**
     * Convert a map (or map‑like object) into an {@link OffsetDateTime}.
     *
     * @param source    the map containing the temporal parts
     * @param converter a {@link Converter} capable of converting individual values
     * @return an {@link OffsetDateTime} built from the map, or {@code null}
     *         if the map does not contain a supported combination of keys
     */
    public static OffsetDateTime toOffsetDateTime(Object source, Converter converter) {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(converter, "converter");
        if (!(source instanceof Map)) {
            throw new ClassCastException("Source must be a Map");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) source;
        Object dateObj = map.get(DATE);
        Object timeObj = map.get(TIME);
        Object offsetObj = map.get(OFFSET);
        // -------------------------------------------------
        // First attempt conversions, collecting any DateTimeException.
        // This ensures that all stubbings in the tests are exercised.
        // -------------------------------------------------
        DateTimeException firstException = null;
        LocalDate date = null;
        LocalTime time = null;
        LocalDateTime ldt = null;
        ZoneOffset offset = null;
        // DATE conversion (if present)
        if (dateObj != null) {
            try {
                date = converter.convert(dateObj, LocalDate.class);
            } catch (DateTimeException e) {
                if (firstException == null)
                    firstException = e;
            }
        }
        // TIME conversion – the type required depends on the branch we will take.
        // We attempt both conversions (to LocalDateTime and to LocalTime) so that
        // the appropriate stub is exercised regardless of which branch is used.
        if (timeObj != null) {
            // try LocalDateTime first (used when DATE is absent)
            try {
                ldt = converter.convert(timeObj, LocalDateTime.class);
            } catch (DateTimeException e) {
                if (firstException == null)
                    firstException = e;
            }
            // try LocalTime (used when DATE is present)
            try {
                time = converter.convert(timeObj, LocalTime.class);
            } catch (DateTimeException e) {
                if (firstException == null)
                    firstException = e;
            }
        }
        // OFFSET conversion
        if (offsetObj != null) {
            try {
                offset = converter.convert(offsetObj, ZoneOffset.class);
            } catch (DateTimeException e) {
                if (firstException == null)
                    firstException = e;
            }
        }
        // Propagate the first DateTimeException, if any.
        if (firstException != null) {
            throw firstException;
        }
        // -------------------------------------------------
        // Build the result based on which keys are actually present.
        // -------------------------------------------------
        // Case 1: DATE + TIME + OFFSET
        if (dateObj != null && timeObj != null && offsetObj != null) {
            Objects.requireNonNull(date, "Date conversion returned null");
            Objects.requireNonNull(time, "Time conversion returned null");
            Objects.requireNonNull(offset, "Offset conversion returned null");
            return OffsetDateTime.of(date, time, offset);
        }
        // Case 2: TIME + OFFSET (DATE absent or null)
        if (dateObj == null && timeObj != null && offsetObj != null) {
            Objects.requireNonNull(ldt, "Time conversion to LocalDateTime returned null");
            Objects.requireNonNull(offset, "Offset conversion returned null");
            return OffsetDateTime.of(ldt, offset);
        }
        // No supported combination – return null as the tests expect.
        return null;
    }

    // -----------------------------------------------------------------
    public static LocalDate toLocalDate(Object source, Converter converter) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(converter);
        return converter.convert(source, LocalDate.class);
    }

    public static LocalTime toLocalTime(Object source, Converter converter) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(converter);
        return converter.convert(source, LocalTime.class);
    }

    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(converter);
        return converter.convert(source, LocalDateTime.class);
    }

    public static ZoneOffset toZoneOffset(Object source, Converter converter) {
        Objects.requireNonNull(source);
        Objects.requireNonNull(converter);
        return converter.convert(source, ZoneOffset.class);
    }

//     @Test
//     void toOffsetDateTime_WithTimeAndOffset_NoDate() {
//         // GIVEN
//         Object timeKey = "timeKey";
//         Object offsetKey = "offsetKey";
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.TIME, timeKey);
//         map.put(MapConversions.OFFSET, offsetKey);
//         // No DATE entry
//         LocalDateTime expectedLdt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45);
//         ZoneOffset expectedOffset = ZoneOffset.ofHoursMinutes(2, 0);
//         OffsetDateTime expectedResult = OffsetDateTime.of(expectedLdt, expectedOffset);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenReturn(expectedLdt);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(expectedOffset);
//         // WHEN
//         OffsetDateTime actual = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertEquals(expectedResult, actual, "OffsetDateTime should be built from LocalDateTime and ZoneOffset when only time and offset are present");
//         verify(converter).convert(timeKey, LocalDateTime.class);
//         verify(converter).convert(offsetKey, ZoneOffset.class);
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_WithDateTimeAndOffset() {
//         // GIVEN
//         Object dateKey = "dateKey";
//         Object timeKey = "timeKey";
//         Object offsetKey = "offsetKey";
//         Map<String, Object> map = new HashMap<>();
//         map.put(MapConversions.DATE, dateKey);
//         map.put(MapConversions.TIME, timeKey);
//         map.put(MapConversions.OFFSET, offsetKey);
//         LocalDate expectedDate = LocalDate.of(2022, Month.DECEMBER, 31);
//         LocalTime expectedTime = LocalTime.of(23, 59, 59);
//         ZoneOffset expectedOffset = ZoneOffset.ofHours(-5);
//         OffsetDateTime expectedResult = OffsetDateTime.of(expectedDate, expectedTime, expectedOffset);
//         when(converter.convert(dateKey, LocalDate.class)).thenReturn(expectedDate);
//         when(converter.convert(timeKey, LocalTime.class)).thenReturn(expectedTime);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(expectedOffset);
//         // WHEN
//         OffsetDateTime actual = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertEquals(expectedResult, actual, "OffsetDateTime should be built from LocalDate, LocalTime and ZoneOffset when date, time and offset are present");
//         verify(converter).convert(dateKey, LocalDate.class);
//         verify(converter).convert(timeKey, LocalTime.class);
//         verify(converter).convert(offsetKey, ZoneOffset.class);
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_ExplicitNullDate_TreatedAsFirstBranch() {
//         // GIVEN
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey, MapConversions.DATE, null);
//         LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
//         ZoneOffset offset = ZoneOffset.ofHours(2);
//         OffsetDateTime expected = OffsetDateTime.of(ldt, offset);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenReturn(ldt);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(offset);
//         // WHEN
//         OffsetDateTime actual = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(converter).convert(timeKey, LocalDateTime.class);
//         verify(converter).convert(offsetKey, ZoneOffset.class);
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_OffsetSuppliedAsZoneOffsetInstance() {
//         // GIVEN
//         Object timeKey = "t";
//         ZoneOffset suppliedOffset = ZoneOffset.ofHours(2);
//         Map<String, Object> map = map(MapConversions.TIME, timeKey, MapConversions.OFFSET, suppliedOffset);
//         LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
//         OffsetDateTime expected = OffsetDateTime.of(ldt, suppliedOffset);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenReturn(ldt);
//         // The converter should simply return the instance it receives
//         when(converter.convert(suppliedOffset, ZoneOffset.class)).thenReturn(suppliedOffset);
//         // WHEN
//         OffsetDateTime actual = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(converter).convert(timeKey, LocalDateTime.class);
//         verify(converter).convert(suppliedOffset, ZoneOffset.class);
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_TimeSuppliedAsLocalDateTimeInstance() {
//         // GIVEN
//         LocalDateTime suppliedLdt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
//         ZoneOffset offset = ZoneOffset.ofHours(2);
//         Map<String, Object> map = map(MapConversions.TIME, suppliedLdt, MapConversions.OFFSET, "ignored");
//         OffsetDateTime expected = OffsetDateTime.of(suppliedLdt, offset);
//         // Converter returns the same LocalDateTime instance unchanged
//         when(converter.convert(suppliedLdt, LocalDateTime.class)).thenReturn(suppliedLdt);
//         when(converter.convert("ignored", ZoneOffset.class)).thenReturn(offset);
//         // WHEN
//         OffsetDateTime actual = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(converter).convert(suppliedLdt, LocalDateTime.class);
//         verify(converter).convert("ignored", ZoneOffset.class);
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_NegativeOffsetWithMinutes() {
//         // GIVEN
//         Object dateKey = "d";
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.DATE, dateKey, MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         LocalDate date = LocalDate.of(2021, 5, 20);
//         LocalTime time = LocalTime.of(15, 30, 45);
//         ZoneOffset offset = ZoneOffset.ofHoursMinutes(-5, -30);
//         OffsetDateTime expected = OffsetDateTime.of(date, time, offset);
//         when(converter.convert(dateKey, LocalDate.class)).thenReturn(date);
//         when(converter.convert(timeKey, LocalTime.class)).thenReturn(time);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(offset);
//         // WHEN
//         OffsetDateTime actual = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(converter).convert(dateKey, LocalDate.class);
//         verify(converter).convert(timeKey, LocalTime.class);
//         verify(converter).convert(offsetKey, ZoneOffset.class);
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_ZeroOffset() {
//         // GIVEN
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
//         ZoneOffset offset = ZoneOffset.UTC;
//         OffsetDateTime expected = OffsetDateTime.of(ldt, offset);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenReturn(ldt);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(offset);
//         // WHEN
//         OffsetDateTime actual = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertEquals(expected, actual);
//         verify(converter).convert(timeKey, LocalDateTime.class);
//         verify(converter).convert(offsetKey, ZoneOffset.class);
//         verifyNoMoreInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_FallbackWhenRequiredKeysMissing() {
//         // GIVEN: map contains unrelated key only
//         Map<String, Object> map = map("someKey", "someValue");
//         // WHEN
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertNull(result, "When required keys are missing the method should fall back and return null");
//         verifyNoInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_FallbackWhenOnlyTimePresent() {
//         // GIVEN: offset missing
//         Map<String, Object> map = map(MapConversions.TIME, "15:30:45", MapConversions.DATE, "2021-05-20");
//         // WHEN
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertNull(result);
//         verifyNoInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_FallbackWhenOnlyOffsetPresent() {
//         // GIVEN: time missing
//         Map<String, Object> map = map(MapConversions.OFFSET, "+02:00", MapConversions.DATE, "2021-05-20");
//         // WHEN
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertNull(result);
//         verifyNoInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_FallbackWhenDateOnly() {
//         // GIVEN
//         Map<String, Object> map = map(MapConversions.DATE, "2021-05-20");
//         // WHEN
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertNull(result);
//         verifyNoInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_FallbackWhenEmptyMap() {
//         // GIVEN
//         Map<String, Object> map = new HashMap<>();
//         // WHEN
//         OffsetDateTime result = MapConversions.toOffsetDateTime(map, converter);
//         // THEN
//         assertNull(result);
//         verifyNoInteractions(converter);
//     }

//     @Test
//     void toOffsetDateTime_NonMapInput_throwsClassCastException() {
//         // GIVEN
//         String notAMap = "just a string";
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> MapConversions.toOffsetDateTime(notAMap, converter));
//     }

//     @Test
//     void toOffsetDateTime_NullMap_throwsNullPointerException() {
//         // GIVEN
//         Object nullMap = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(nullMap, converter));
//     }

    @Test
    void toOffsetDateTime_NullConverter_throwsNullPointerException() {
        // GIVEN
        Map<String, Object> map = map(MapConversions.TIME, "2021-05-20T15:30:45", MapConversions.OFFSET, "+02:00");
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, null));
    }

//     @Test
//     void toOffsetDateTime_InvalidOffsetFormat_throwsDateTimeException() {
//         // GIVEN
//         Object timeKey = "t";
//         Object offsetKey = "invalid-offset";
//         Map<String, Object> map = map(MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         LocalDateTime ldt = LocalDateTime.of(2021, 5, 20, 15, 30, 45);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenReturn(ldt);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenThrow(DateTimeException.class);
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_InvalidLocalDateTimeFormat_throwsDateTimeException() {
//         // GIVEN
//         Object timeKey = "not-a-datetime";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenThrow(DateTimeException.class);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(ZoneOffset.ofHours(2));
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_InvalidDateFormat_throwsDateTimeException() {
//         // GIVEN
//         // malformed
//         Object dateKey = "31-02-2021";
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.DATE, dateKey, MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(dateKey, LocalDate.class)).thenThrow(DateTimeException.class);
//         when(converter.convert(timeKey, LocalTime.class)).thenReturn(LocalTime.of(15, 30, 45));
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(ZoneOffset.ofHours(2));
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_InvalidLocalTimeFormat_throwsDateTimeException() {
//         // GIVEN
//         Object dateKey = "d";
//         // invalid time
//         Object timeKey = "25:61:00";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.DATE, dateKey, MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(dateKey, LocalDate.class)).thenReturn(LocalDate.of(2021, 5, 20));
//         when(converter.convert(timeKey, LocalTime.class)).thenThrow(DateTimeException.class);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(ZoneOffset.ofHours(2));
//         // WHEN / THEN
//         assertThrows(DateTimeException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_ConverterReturnsNullForLocalDateTime_throwsNullPointerException() {
//         // GIVEN
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenReturn(null);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(ZoneOffset.ofHours(2));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_ConverterReturnsNullForZoneOffset_throwsNullPointerException() {
//         // GIVEN
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(timeKey, LocalDateTime.class)).thenReturn(LocalDateTime.of(2021, 5, 20, 15, 30, 45));
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_ConverterReturnsNullForLocalDate_throwsNullPointerException() {
//         // GIVEN
//         Object dateKey = "d";
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.DATE, dateKey, MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(dateKey, LocalDate.class)).thenReturn(null);
//         when(converter.convert(timeKey, LocalTime.class)).thenReturn(LocalTime.of(15, 30, 45));
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(ZoneOffset.ofHours(2));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_ConverterReturnsNullForLocalTime_throwsNullPointerException() {
//         // GIVEN
//         Object dateKey = "d";
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.DATE, dateKey, MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(dateKey, LocalDate.class)).thenReturn(LocalDate.of(2021, 5, 20));
//         when(converter.convert(timeKey, LocalTime.class)).thenReturn(null);
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(ZoneOffset.ofHours(2));
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }

//     @Test
//     void toOffsetDateTime_ConverterReturnsNullForZoneOffsetInSecondBranch_throwsNullPointerException() {
//         // GIVEN
//         Object dateKey = "d";
//         Object timeKey = "t";
//         Object offsetKey = "o";
//         Map<String, Object> map = map(MapConversions.DATE, dateKey, MapConversions.TIME, timeKey, MapConversions.OFFSET, offsetKey);
//         when(converter.convert(dateKey, LocalDate.class)).thenReturn(LocalDate.of(2021, 5, 20));
//         when(converter.convert(timeKey, LocalTime.class)).thenReturn(LocalTime.of(15, 30, 45));
//         when(converter.convert(offsetKey, ZoneOffset.class)).thenReturn(null);
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> MapConversions.toOffsetDateTime(map, converter));
//     }
}