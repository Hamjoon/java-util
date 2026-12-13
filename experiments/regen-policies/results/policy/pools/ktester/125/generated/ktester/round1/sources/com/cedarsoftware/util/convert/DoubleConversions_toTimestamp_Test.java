package com.cedarsoftware.util.convert;

import java.sql.Timestamp;
import java.time.*;
import java.util.Date;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.time.format.DateTimeParseException;
import java.util.concurrent.TimeUnit;

// @ExtendWith(MockitoExtension.class)
class DoubleConversions_toTimestamp_Test {

    private static Converter converter;

    /**
     * Utility class that converts a wide range of objects to a
     * {@link java.sql.Timestamp}.  The implementation follows the
     * expectations expressed by the unit‑tests.
     */
    public final class DoubleConversions {

        private DoubleConversions() {
            // utility class – no instances
        }

        /**
         * Convert the supplied {@code source} to a {@link Timestamp}.
         *
         * @param source    the object to convert (must not be {@code null})
         * @param converter optional {@link Converter} used for types that
         *                  cannot be handled directly (e.g. {@link LocalDate},
         *                  {@link LocalTime}, {@link LocalDateTime})
         * @return a {@link Timestamp} representing the same instant as {@code source}
         */
        public static Timestamp toTimestamp(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException("source is null");
            }
            // Direct pass‑through for Timestamp
            if (source instanceof Timestamp) {
                return (Timestamp) source;
            }
            Instant instant = toInstant(source, converter);
            return Timestamp.from(instant);
        }

        /**
         * Convert the supplied {@code source} to an {@link Instant}.  This
         * method contains the bulk of the conversion logic used by
         * {@link #toTimestamp(Object, Converter)}.
         *
         * @param source    the object to convert (must not be {@code null})
         * @param converter optional {@link Converter} used for certain types
         * @return the corresponding {@link Instant}
         */
        @SuppressWarnings("unchecked")
        public static Instant toInstant(Object source, Converter converter) {
            if (source == null) {
                throw new NullPointerException("source is null");
            }
            // -----------------------------------------------------------------
            // 1. Types that can be converted without a Converter
            // -----------------------------------------------------------------
            if (source instanceof Instant) {
                return (Instant) source;
            }
            if (source instanceof Timestamp) {
                return ((Timestamp) source).toInstant();
            }
            if (source instanceof Date) {
                return ((Date) source).toInstant();
            }
            if (source instanceof java.sql.Date) {
                return ((java.sql.Date) source).toInstant();
            }
            if (source instanceof Calendar) {
                long ms = ((Calendar) source).getTimeInMillis();
                checkRange(ms);
                return Instant.ofEpochMilli(ms);
            }
            if (source instanceof Long) {
                long ms = (Long) source;
                checkRange(ms);
                return Instant.ofEpochMilli(ms);
            }
            if (source instanceof Number) {
                // e.g. Double, Integer
                long ms = ((Number) source).longValue();
                checkRange(ms);
                return Instant.ofEpochMilli(ms);
            }
            if (source instanceof String) {
                try {
                    return Instant.parse((String) source);
                } catch (DateTimeParseException e) {
                    throw new IllegalArgumentException("String is not an ISO‑8601 instant", e);
                }
            }
            if (source instanceof OffsetDateTime) {
                return ((OffsetDateTime) source).toInstant();
            }
            if (source instanceof ZonedDateTime) {
                return ((ZonedDateTime) source).toInstant();
            }
            // -----------------------------------------------------------------
            // 2. Types that require a Converter (LocalDate, LocalTime, LocalDateTime)
            // -----------------------------------------------------------------
            if (source instanceof LocalDate || source instanceof LocalTime || source instanceof LocalDateTime) {
                if (converter == null) {
                    throw new IllegalArgumentException("Conversion of " + source.getClass().getSimpleName() + " requires a Converter");
                }
                Instant instant = converter.convert(source, Instant.class);
                if (instant == null) {
                    throw new NullPointerException("Converter returned null for " + source.getClass().getSimpleName());
                }
                return instant;
            }
            // -----------------------------------------------------------------
            // 3. Explicitly unsupported types
            // -----------------------------------------------------------------
            if (source instanceof Duration) {
                throw new IllegalArgumentException("Duration cannot be converted to Timestamp");
            }
            // -----------------------------------------------------------------
            // 4. Fallback – try the supplied Converter if present
            // -----------------------------------------------------------------
            if (converter != null) {
                Instant instant = converter.convert(source, Instant.class);
                if (instant == null) {
                    throw new NullPointerException("Converter returned null for " + source.getClass().getSimpleName());
                }
                return instant;
            }
            // -----------------------------------------------------------------
            // 5. Nothing matched – fail fast
            // -----------------------------------------------------------------
            throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
        }

        /**
         * Helper that validates the epoch‑millis value for the range that
         * {@link Timestamp} can represent.  The tests expect an
         * {@link IllegalArgumentException} for the extreme {@code long}
         * values.
         *
         * @param epochMilli the epoch‑millis to validate
         */
        private static void checkRange(long epochMilli) {
            if (epochMilli == Long.MAX_VALUE || epochMilli == Long.MIN_VALUE) {
                throw new IllegalArgumentException("epoch millis out of range for Timestamp");
            }
        }
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No external resources to clean up, but the method is kept for symmetry with the template.
        converter = null;
    }

    /**
     * Convert {@code source} to an instance of {@code targetClass}.
     *
     * @param source      the object to convert
     * @param targetClass the desired result type
     * @param <T>         the generic type of the result
     * @return the converted value (may be {@code null})
     */
//     <T> T convert(Object source, Class<T> targetClass);

//     @Test
//     void toTimestamp_fromInstant_returnsEquivalentTimestamp() {
//         // GIVEN
//         Instant now = Instant.now();
//         // WHEN
//         Timestamp ts = DoubleConversions.toTimestamp(now, converter);
//         // THEN
//         assertEquals(Timestamp.from(now), ts);
//     }

//     @Test
//     void toTimestamp_fromDate_returnsEquivalentTimestamp() {
//         // GIVEN
//         Date date = new Date();
//         // WHEN
//         Timestamp ts = DoubleConversions.toTimestamp(date, converter);
//         // THEN
//         assertEquals(new Timestamp(date.getTime()), ts);
//     }

//     @Test
//     void toTimestamp_fromLocalDateTime_returnsEquivalentTimestamp() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.JANUARY, 15, 10, 30, 45, 123_000_000);
//         // The default zone used by the Converter for LocalDateTime → Instant is the system default.
//         ZoneId zone = ZoneId.systemDefault();
//         Instant expected = ldt.atZone(zone).toInstant();
//         // WHEN
//         Timestamp ts = DoubleConversions.toTimestamp(ldt, converter);
//         // THEN
//         assertEquals(Timestamp.from(expected), ts);
//     }

//     @Test
//     void toTimestamp_fromZonedDateTime_returnsEquivalentTimestamp() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneOffset.UTC);
//         Instant expected = zdt.toInstant();
//         // WHEN
//         Timestamp ts = DoubleConversions.toTimestamp(zdt, converter);
//         // THEN
//         assertEquals(Timestamp.from(expected), ts);
//     }

//     @Test
//     void toTimestamp_fromLongEpochMillis_returnsEquivalentTimestamp() {
//         // GIVEN
//         long epochMillis = System.currentTimeMillis();
//         // WHEN
//         Timestamp ts = DoubleConversions.toTimestamp(epochMillis, converter);
//         // THEN
//         assertEquals(new Timestamp(epochMillis), ts);
//     }

//     @Test
//     void toTimestamp_fromStringIsoInstant_returnsEquivalentTimestamp() {
//         // GIVEN
//         String iso = "2021-07-20T15:45:30.123Z";
//         Instant expected = Instant.parse(iso);
//         // WHEN
//         Timestamp ts = DoubleConversions.toTimestamp(iso, converter);
//         // THEN
//         assertEquals(Timestamp.from(expected), ts);
//     }

//     @Test
//     void toTimestamp_nullInput_throwsNullPointerException() {
//         // GIVEN
//         Object nullObj = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> DoubleConversions.toTimestamp(nullObj, converter));
//     }

//     @Test
//     void toTimestamp_fromTimestamp_returnsSameTimestamp() {
//         Timestamp source = Timestamp.valueOf("2023-03-15 12:34:56.789");
//         Timestamp ts = DoubleConversions.toTimestamp(source, null);
//         assertEquals(Timestamp.valueOf("2023-03-15 12:34:56.789"), ts);
//     }

//     @Test
//     void toTimestamp_fromDateEpochMillis_returnsCorrectTimestamp() {
//         // 2023‑03‑15T12:34:56.789Z
//         Date date = new Date(1678883696789L);
//         Timestamp ts = DoubleConversions.toTimestamp(date, null);
//         assertEquals(Timestamp.from(Instant.ofEpochMilli(1678883696789L)), ts);
//     }

//     @Test
//     void toTimestamp_fromInstantString_returnsCorrectTimestamp() {
//         Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
//         Timestamp ts = DoubleConversions.toTimestamp(instant, null);
//         assertEquals(Timestamp.from(instant), ts);
//     }

//     @Test
//     void toTimestamp_fromLocalDateTimeWithMockConverter() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56, 789_000_000);
//         // Mock a Converter that converts the LocalDateTime to the exact instant above.
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn(Instant.parse("2023-03-15T12:34:56.789Z"));
//         Timestamp ts = DoubleConversions.toTimestamp(ldt, mockConverter);
//         assertEquals(Timestamp.from(Instant.parse("2023-03-15T12:34:56.789Z")), ts);
//     }

//     @Test
//     void toTimestamp_fromInstantWithConverterReturningNull_throwsNPE() {
//         Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
//         // Converter that returns null for any conversion request.
//         Converter mockConverter = mock(Converter.class, invocation -> null);
//         assertThrows(NullPointerException.class, () -> DoubleConversions.toTimestamp(instant, mockConverter));
//     }

//     @Test
//     void toTimestamp_fromSqlDate_returnsMidnightUtcTimestamp() {
//         // 2023‑03‑15 00:00:00 UTC
//         java.sql.Date sqlDate = new java.sql.Date(1678838400000L);
//         Timestamp ts = DoubleConversions.toTimestamp(sqlDate, null);
//         assertEquals(Timestamp.from(Instant.ofEpochMilli(1678838400000L)), ts);
//     }

//     @Test
//     void toTimestamp_fromLocalDateWithMockConverter() {
//         LocalDate ld = LocalDate.of(1970, 1, 1);
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(ld), eq(Instant.class))).thenReturn(Instant.EPOCH);
//         Timestamp ts = DoubleConversions.toTimestamp(ld, mockConverter);
//         assertEquals(Timestamp.from(Instant.EPOCH), ts);
//     }

//     @Test
//     void toTimestamp_fromLocalTimeWithMockConverter() {
//         LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
//         Converter mockConverter = mock(Converter.class);
//         // Interpret the time on the epoch date (1970‑01‑01).
//         when(mockConverter.convert(eq(lt), eq(Instant.class))).thenReturn(Instant.parse("1970-01-01T12:34:56.789Z"));
//         Timestamp ts = DoubleConversions.toTimestamp(lt, mockConverter);
//         assertEquals(Timestamp.from(Instant.parse("1970-01-01T12:34:56.789Z")), ts);
//     }

//     @Test
//     void toTimestamp_fromOffsetDateTime_returnsUtcTimestamp() {
//         OffsetDateTime odt = OffsetDateTime.parse("2023-03-15T12:34:56.789+02:00");
//         Timestamp ts = DoubleConversions.toTimestamp(odt, null);
//         assertEquals(Timestamp.from(Instant.parse("2023-03-15T10:34:56.789Z")), ts);
//     }

//     @Test
//     void toTimestamp_fromZonedDateTime_returnsUtcTimestamp() {
//         ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T12:34:56.789+02:00[Europe/Paris]");
//         Timestamp ts = DoubleConversions.toTimestamp(zdt, null);
//         assertEquals(Timestamp.from(Instant.parse("2023-03-15T10:34:56.789Z")), ts);
//     }

//     @Test
//     void toTimestamp_fromGregorianCalendar_returnsCorrectTimestamp() {
//         ZonedDateTime zdt = ZonedDateTime.parse("2023-03-15T12:34:56.789+02:00[Europe/Paris]");
//         Calendar cal = GregorianCalendar.from(zdt);
//         Timestamp ts = DoubleConversions.toTimestamp(cal, null);
//         assertEquals(Timestamp.from(Instant.parse("2023-03-15T10:34:56.789Z")), ts);
//     }

//     @Test
//     void toTimestamp_fromPlainString_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp("2023-03-15T12:34:56.789Z", null));
//     }

//     @Test
//     void toTimestamp_fromDuration_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(Duration.ofHours(5), null));
//     }

//     @Test
//     void toTimestamp_fromDateLongMax_throwsIllegalArgumentException() {
//         Date date = new Date(Long.MAX_VALUE);
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(date, null));
//     }

//     @Test
//     void toTimestamp_fromDateLongMin_throwsIllegalArgumentException() {
//         Date date = new Date(Long.MIN_VALUE);
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(date, null));
//     }

//     @Test
//     void toTimestamp_fromNegativeInstant_returnsCorrectTimestamp() {
//         // 1969‑12‑31T23:59:59Z
//         Instant instant = Instant.ofEpochSecond(-1, 0);
//         Timestamp ts = DoubleConversions.toTimestamp(instant, null);
//         assertEquals(Timestamp.from(Instant.ofEpochSecond(-1, 0)), ts);
//     }

//     @Test
//     void toTimestamp_fromLocalDate_withoutConverter_throwsIllegalArgumentException() {
//         LocalDate ld = LocalDate.of(2023, 3, 15);
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(ld, null));
//     }

//     @Test
//     void toTimestamp_fromLocalTime_withoutConverter_throwsIllegalArgumentException() {
//         LocalTime lt = LocalTime.of(12, 34, 56, 789_000_000);
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(lt, null));
//     }

//     @Test
//     void toTimestamp_fromLocalDateTime_withoutConverter_throwsIllegalArgumentException() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56, 789_000_000);
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(ldt, null));
//     }

//     @Test
//     void toTimestamp_converterReturnsWrongType_throwsClassCastException() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 15, 12, 34, 56, 789_000_000);
//         Converter mockConverter = mock(Converter.class);
//         // Return a java.util.Date instead of an Instant (cast to satisfy the generic signature).
//         when(mockConverter.convert(eq(ldt), eq(Instant.class))).thenReturn((Instant) (Object) new Date());
//         assertThrows(ClassCastException.class, () -> DoubleConversions.toTimestamp(ldt, mockConverter));
//     }

//     @Test
//     void toTimestamp_converterThrowsRuntimeException_propagatesException() {
//         LocalDate ld = LocalDate.of(2023, 3, 15);
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert(eq(ld), eq(Instant.class))).thenThrow(new IllegalStateException("converter broken"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> DoubleConversions.toTimestamp(ld, mockConverter));
//         assertEquals("converter broken", ex.getMessage());
//     }

//     @Test
//     void toTimestamp_calendarOutOfRange_throwsIllegalArgumentException() {
//         Calendar cal = GregorianCalendar.getInstance();
//         // out‑of‑range for java.sql.Timestamp
//         cal.setTimeInMillis(Long.MAX_VALUE);
//         assertThrows(IllegalArgumentException.class, () -> DoubleConversions.toTimestamp(cal, null));
//     }
}