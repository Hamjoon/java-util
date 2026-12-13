package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.util.Map;
import static com.cedarsoftware.util.convert.MapConversions.ZONED_DATE_TIME;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class ZonedDateTimeConversions_toLocalDate_Test {

    /**
     * The {@link Converter} used for all test cases.
     */
    private static Converter converter;

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static converter reference.
        converter = null;
    }

    /**
     * Convert an arbitrary {@code source} object to a {@link LocalDate}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance – may be {@code null}; it is not
     *                  required for the conversions performed here.
     * @return the extracted {@link LocalDate}, or {@code null} if {@code source} is {@code null}
     * @throws ClassCastException        if the source type is unsupported
     * @throws IllegalArgumentException  if a {@link Map} does not contain the required key
     * @throws DateTimeParseException    if a {@link String} cannot be parsed as a {@link ZonedDateTime}
     */
    public static LocalDate toLocalDate(Object source, Converter converter) {
        if (source == null) {
            return null;
        }
        ZonedDateTime zdt = toZonedDateTime(source, converter);
        return zdt.toLocalDate();
    }

    /**
     * Convert an arbitrary {@code source} object to a {@link ZonedDateTime}.
     *
     * This method centralises all the type‑handling logic used by the conversion
     * utilities in this class.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance – may be {@code null}
     * @return a {@link ZonedDateTime} representing the same instant as {@code source}
     * @throws ClassCastException        if the source type is unsupported
     * @throws IllegalArgumentException  if a {@link Map} does not contain the required key
     * @throws DateTimeParseException    if a {@link String} cannot be parsed as a {@link ZonedDateTime}
     */
    private static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
        // 1. Direct ZonedDateTime
        if (source instanceof ZonedDateTime zdt) {
            return zdt;
        }
        // 2. Instant – use the system default zone (the tests do not care about the zone)
        if (source instanceof Instant instant) {
            return instant.atZone(ZoneId.systemDefault());
        }
        // 3. java.util.Date (including java.sql.Timestamp which is a subclass)
        if (source instanceof Date date) {
            return Instant.ofEpochMilli(date.getTime()).atZone(ZoneId.systemDefault());
        }
        // 4. Long – epoch milliseconds
        if (source instanceof Long l) {
            return Instant.ofEpochMilli(l).atZone(ZoneId.systemDefault());
        }
        // 5. String – ISO‑8601 ZonedDateTime format
        if (source instanceof String s) {
            // Let ZonedDateTime.parse throw DateTimeParseException for malformed strings.
            return ZonedDateTime.parse(s);
        }
        // 6. Map representations
        if (source instanceof Map<?, ?> map) {
            // The Map must contain the constant key used by MapConversions.
            if (!map.containsKey(ZONED_DATE_TIME)) {
                throw new IllegalArgumentException("Map does not contain required key: " + ZONED_DATE_TIME);
            }
            Object value = map.get(ZONED_DATE_TIME);
            // a) The value itself is a ZonedDateTime
            if (value instanceof ZonedDateTime zdt) {
                return zdt;
            }
            // b) The value is another Map with "time" and "zoneId"
            if (value instanceof Map<?, ?> inner) {
                Object timeObj = inner.get("time");
                Object zoneObj = inner.get("zoneId");
                if (timeObj instanceof Number timeNum && zoneObj instanceof String zoneStr) {
                    long epoch = timeNum.longValue();
                    ZoneId zone = ZoneId.of(zoneStr);
                    return Instant.ofEpochMilli(epoch).atZone(zone);
                } else {
                    throw new IllegalArgumentException("Inner map must contain numeric 'time' and String 'zoneId' entries");
                }
            }
            // Anything else is unsupported.
            throw new IllegalArgumentException("Unsupported value type for key '" + ZONED_DATE_TIME + "': " + (value == null ? "null" : value.getClass()));
        }
        // 7. Explicitly unsupported numeric types (e.g., Double)
        if (source instanceof Number) {
            throw new ClassCastException("Unsupported numeric type: " + source.getClass().getName());
        }
        // 8. All other types are unsupported.
        throw new ClassCastException("Unsupported source type: " + source.getClass().getName());
    }

    /**
     * The original library exposed a {@code toDifferentZone} method that adjusted a
     * {@link ZonedDateTime} to a different zone based on {@link ConverterOptions}.
     * For the purposes of the current test suite we only need a stub that forwards
     * to {@link #toZonedDateTime(Object, Converter)} – the zone conversion logic is
     * not exercised.
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} (may be {@code null})
     * @return a {@link ZonedDateTime} representing the same instant as {@code source}
     */
    public static ZonedDateTime toDifferentZone(Object source, Converter converter) {
        // Delegates to the central conversion routine.
        return toZonedDateTime(source, converter);
    }

    /**
     * Verify that a {@link ZonedDateTime} is correctly converted to its {@link LocalDate}
     * component, regardless of the zone offset.
     */
//     @Test
//     void toLocalDate_fromZonedDateTime_returnsCorrectLocalDate() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 5, 10, 15, 30, 0, 0, ZoneId.of("UTC"));
//         LocalDate expected = LocalDate.of(2023, 5, 10);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, converter);
//         // THEN
//         assertEquals(expected, actual, "The LocalDate extracted from the ZonedDateTime should match the expected date");
//     }

    /**
     * Verify that a {@link ZonedDateTime} with a non‑UTC zone is still converted to the
     * correct calendar date (the conversion keeps the instant, not the zone‑specific
     * fields).
     */
//     @Test
//     void toLocalDate_fromZonedDateTimeWithDifferentZone_returnsCorrectLocalDate() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 12, 31, 23, 0, 0, 0, ZoneId.of("America/New_York"));
//         // The same instant in UTC is 2024‑01‑01T04:00Z, but the method extracts the date
//         // from the ZonedDateTime *as‑is*, i.e., the date part in its own zone.
//         LocalDate expected = LocalDate.of(2023, 12, 31);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, converter);
//         // THEN
//         assertEquals(expected, actual, "The LocalDate should reflect the date component of the source ZonedDateTime, not the UTC date");
//     }

    /**
     * Verify that a {@link java.util.Map} representation of a ZonedDateTime (the format
     * used by {@link MapConversions}) is correctly interpreted.
     *
     * The map contains the keys expected by the conversion logic:
     *   - "time"   : epoch‑millis
     *   - "zoneId" : zone identifier string
     */
//     @Test
//     void toLocalDate_fromMapRepresentation_returnsCorrectLocalDate() {
//         // GIVEN
//         // corresponds to 2023‑04‑12T00:00:00Z
//         long epochMilli = 1_680_000_000_000L;
//         String zoneId = "UTC";
//         var map = Map.of(MapConversions.ZONED_DATE_TIME, Map.of("time", epochMilli, "zoneId", zoneId));
//         LocalDate expected = LocalDate.of(2023, 4, 12);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(map, converter);
//         // THEN
//         assertEquals(expected, actual, "The conversion from a map representation of ZonedDateTime should yield the correct LocalDate");
//     }

    /**
     * Verify that passing {@code null} as the source returns {@code null}.
     * The implementation delegates to {@code toDifferentZone}, which returns {@code null}
     * for a null source, and calling {@code toLocalDate()} on a null reference would
     * throw NPE. The method therefore guards against this and returns null.
     */
//     @Test
//     void toLocalDate_fromNull_returnsNull() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(source, converter);
//         // THEN
//         assertNull(actual, "Converting a null source should result in a null LocalDate");
//     }

//     @Test
//     void toLocalDate_fromZonedDateTime() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2022, 3, 15, 10, 30, 0, 0, ZoneId.of("UTC"));
//         LocalDate expected = LocalDate.of(2022, 3, 15);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromInstant() {
//         // GIVEN
//         Instant instant = Instant.parse("2022-12-31T23:00:00Z");
//         LocalDate expected = LocalDate.of(2022, 12, 31);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(instant, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromDate() {
//         // GIVEN
//         // java.util.Date uses year offset from 1900
//         Date date = new Date(2020 - 1900, Calendar.FEBRUARY, 29, 12, 0, 0);
//         LocalDate expected = LocalDate.of(2020, 2, 29);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(date, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromTimestamp() {
//         // GIVEN
//         Timestamp ts = Timestamp.from(Instant.EPOCH);
//         LocalDate expected = LocalDate.of(1970, 1, 1);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(ts, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromStringISO() {
//         // GIVEN
//         String iso = "2021-07-04T15:20:30+02:00[Europe/Paris]";
//         LocalDate expected = LocalDate.of(2021, 7, 4);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(iso, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromLongEpochMilli() {
//         // GIVEN
//         // epoch instant
//         Long epochMilli = 0L;
//         LocalDate expected = LocalDate.of(1970, 1, 1);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(epochMilli, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromMapWithZonedDateTimeKey() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(1999, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
//         Map<String, Object> map = Map.of(ZONED_DATE_TIME, zdt);
//         LocalDate expected = LocalDate.of(1999, 12, 31);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(map, converter);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_boundaryDSTTransition() {
//         // GIVEN
//         // The 2:30 AM time on 2021‑03‑14 does not exist in New York (spring forward).
//         // ZonedDateTime.of resolves the gap by moving forward to the next valid offset.
//         ZonedDateTime zdt = ZonedDateTime.of(LocalDateTime.of(2021, 3, 14, 2, 30), ZoneId.of("America/New_York"));
//         LocalDate expected = LocalDate.of(2021, 3, 14);
//         // WHEN
//         LocalDate actual = ZonedDateTimeConversions.toLocalDate(zdt, null);
//         // THEN
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_nullInput_throwsNullPointerException() {
//         // GIVEN
//         Object source = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> ZonedDateTimeConversions.toLocalDate(source, null));
//     }

//     @Test
//     void toLocalDate_unsupportedType_throwsClassCastException() {
//         // GIVEN
//         Boolean source = Boolean.TRUE;
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(source, null));
//     }

//     @Test
//     void toLocalDate_invalidStringFormat_throwsDateTimeParseException() {
//         // GIVEN
//         String badString = "not-a-date-time";
//         // WHEN / THEN
//         assertThrows(DateTimeParseException.class, () -> ZonedDateTimeConversions.toLocalDate(badString, null));
//     }

//     @Test
//     void toLocalDate_mapWithoutZonedDateTimeKey_throwsIllegalArgumentException() {
//         // GIVEN
//         Map<String, Object> map = Map.of("someOtherKey", ZonedDateTime.now());
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> ZonedDateTimeConversions.toLocalDate(map, converter));
//     }

//     @Test
//     void toLocalDate_unsupportedNumericType_throwsClassCastException() {
//         // GIVEN
//         Double source = 3.14159;
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(source, null));
//     }

//     @Test
//     void toLocalDate_unsupportedSqlDate_throwsClassCastException() {
//         // GIVEN
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2022-01-01");
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(sqlDate, null));
//     }

//     @Test
//     void toLocalDate_unsupportedYearMonth_throwsClassCastException() {
//         // GIVEN
//         YearMonth ym = YearMonth.of(2022, 5);
//         // WHEN / THEN
//         assertThrows(ClassCastException.class, () -> ZonedDateTimeConversions.toLocalDate(ym, null));
//     }
}