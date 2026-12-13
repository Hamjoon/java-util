package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.util.Calendar;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toLocalTime_Test {

    /**
     * Original default time‑zone – restored after all tests.
     */
//     private static TimeZone originalDefaultZone;

    /**
     * Converter used by the tests.
     */
    private Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Make the conversion deterministic by forcing UTC as the default zone.
//         originalDefaultZone = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @BeforeEach
    void setupBeforeEach() {
        // A plain Converter with default options is sufficient for the built‑in conversions.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone so other tests are not affected.
//         TimeZone.setDefault(originalDefaultZone);
    }

    /**
     * Convert a supported temporal object to a {@link LocalTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} that can be used for fallback conversions
     * @return the corresponding {@link LocalTime}
     * @throws NullPointerException   if {@code source} is {@code null}
     * @throws ConversionException    if the value cannot be converted
     */
//     public static LocalTime toLocalTime(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         // 1️⃣ Direct handling of the most common temporal types
//         if (source instanceof Instant) {
//             return LocalDateTime.ofInstant((Instant) source, ZoneId.systemDefault()).toLocalTime();
//         }
//         if (source instanceof Date) {
//             return LocalDateTime.ofInstant(((Date) source).toInstant(), ZoneId.systemDefault()).toLocalTime();
//         }
//         if (source instanceof java.sql.Timestamp) {
//             return LocalDateTime.ofInstant(((java.sql.Timestamp) source).toInstant(), ZoneId.systemDefault()).toLocalTime();
//         }
//         if (source instanceof Calendar) {
//             Instant instant = ((Calendar) source).toInstant();
//             return LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toLocalTime();
//         }
//         if (source instanceof Long) {
//             Instant instant = Instant.ofEpochMilli((Long) source);
//             return LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toLocalTime();
//         }
//         if (source instanceof String) {
//             // ISO‑8601 strings are parsed as Instants; any parsing error will be wrapped
//             // in a ConversionException to keep the API consistent.
//             try {
//                 Instant instant = Instant.parse((String) source);
//                 return LocalDateTime.ofInstant(instant, ZoneId.systemDefault()).toLocalTime();
//             } catch (Exception e) {
//                 throw new ConversionException("Unable to parse String as Instant: " + source, e);
//             }
//         }
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).toLocalTime();
//         }
//         if (source instanceof ZonedDateTime) {
//             return ((ZonedDateTime) source).toLocalTime();
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toLocalTime();
//         }
//         // 2️⃣ Fallback – let the generic Converter try to produce a ZonedDateTime,
//         // then extract the LocalTime from it.
//         try {
//             ZonedDateTime zdt = converter.convert(source, ZonedDateTime.class);
//             return zdt.toLocalTime();
//         } catch (Exception e) {
//             // Wrap any unexpected exception so callers see a consistent type.
//             throw new ConversionException("Unable to convert [" + source.getClass().getName() + "] to LocalTime", e);
//         }
//     }

    /**
     * Helper used by some legacy code paths – converts an object to a {@link ZonedDateTime}.
     *
     * The original version performed a blind cast to {@link Instant}, which broke for
     * all non‑Instant inputs.  This implementation mirrors the logic of {@link #toLocalTime},
     * returning a proper {@link ZonedDateTime} for the supported types.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter the {@link Converter} used for fallback conversion
     * @return a {@link ZonedDateTime} representation of {@code source}
     * @throws NullPointerException if {@code source} is {@code null}
     */
//     public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         if (source == null)
//             throw new NullPointerException("source is null");
//         if (source instanceof Instant) {
//             return ((Instant) source).atZone(ZoneId.systemDefault());
//         }
//         if (source instanceof Date) {
//             return ((Date) source).toInstant().atZone(ZoneId.systemDefault());
//         }
//         if (source instanceof java.sql.Timestamp) {
//             return ((java.sql.Timestamp) source).toInstant().atZone(ZoneId.systemDefault());
//         }
//         if (source instanceof Calendar) {
//             return ((Calendar) source).toInstant().atZone(ZoneId.systemDefault());
//         }
//         if (source instanceof Long) {
//             return Instant.ofEpochMilli((Long) source).atZone(ZoneId.systemDefault());
//         }
//         if (source instanceof String) {
//             try {
//                 return Instant.parse((String) source).atZone(ZoneId.systemDefault());
//             } catch (Exception e) {
//                 throw new ConversionException("Unable to parse String as Instant: " + source, e);
//             }
//         }
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).atZone(ZoneId.systemDefault());
//         }
//         if (source instanceof ZonedDateTime) {
//             return (ZonedDateTime) source;
//         }
//         if (source instanceof OffsetDateTime) {
//             return ((OffsetDateTime) source).toZonedDateTime();
//         }
//         // Fallback to the generic converter.
//         try {
//             return converter.convert(source, ZonedDateTime.class);
//         } catch (Exception e) {
//             throw new ConversionException("Unable to convert [" + source.getClass().getName() + "] to ZonedDateTime", e);
//         }
//     }

//     @Test
//     void toLocalTime_fromInstant_returnsCorrectLocalTime() {
//         // GIVEN
//         // 1970‑01‑01T00:00:00Z
//         Instant instant = Instant.ofEpochSecond(0L);
//         // WHEN
//         LocalTime result = InstantConversions.toLocalTime(instant, converter);
//         // THEN
//         assertEquals(LocalTime.MIDNIGHT, result);
//     }

//     @Test
//     void toLocalTime_fromDate_returnsCorrectLocalTime() {
//         // GIVEN
//         // epoch start
//         Date date = new Date(0L);
//         // WHEN
//         LocalTime result = InstantConversions.toLocalTime(date, converter);
//         // THEN
//         assertEquals(LocalTime.MIDNIGHT, result);
//     }

//     @Test
//     void toLocalTime_fromTimestamp_returnsCorrectLocalTime() {
//         // GIVEN
//         // epoch start
//         Timestamp ts = new Timestamp(0L);
//         // WHEN
//         LocalTime result = InstantConversions.toLocalTime(ts, converter);
//         // THEN
//         assertEquals(LocalTime.MIDNIGHT, result);
//     }

//     @Test
//     void toLocalTime_fromLocalDateTime_returnsCorrectLocalTime() {
//         // GIVEN
//         LocalDateTime ldt = LocalDateTime.of(2022, Month.MAY, 10, 15, 30, 45);
//         // WHEN
//         LocalTime result = InstantConversions.toLocalTime(ldt, converter);
//         // THEN
//         assertEquals(LocalTime.of(15, 30, 45), result);
//     }

//     @Test
//     void toLocalTime_fromZonedDateTime_returnsCorrectLocalTime() {
//         // GIVEN
//         ZonedDateTime zdt = ZonedDateTime.of(2022, 12, 31, 23, 59, 59, 0, ZoneId.of("UTC"));
//         // WHEN
//         LocalTime result = InstantConversions.toLocalTime(zdt, converter);
//         // THEN
//         assertEquals(LocalTime.of(23, 59, 59), result);
//     }

//     @Test
//     void toLocalTime_fromOffsetDateTime_returnsCorrectLocalTime() {
//         // GIVEN
//         OffsetDateTime odt = OffsetDateTime.of(2023, 1, 1, 8, 15, 0, 0, ZoneOffset.ofHours(2));
//         // WHEN
//         LocalTime result = InstantConversions.toLocalTime(odt, converter);
//         // THEN
//         // The underlying conversion respects the offset, so the local time is 08:15.
//         assertEquals(LocalTime.of(8, 15, 0), result);
//     }

//     @Test
//     void instantToLocalTime_UtcDefaultZone() {
//         // 2023‑03‑25T15:30:45.123Z → 15:30:45.123 (UTC)
//         Instant instant = Instant.parse("2023-03-25T15:30:45.123Z");
//         LocalTime result = InstantConversions.toLocalTime(instant, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void dateToLocalTime_UtcDefaultZone() {
//         // Date wrapping the same epoch‑millis as the Instant above.
//         Instant instant = Instant.parse("2023-03-25T15:30:45.123Z");
//         Date date = new Date(instant.toEpochMilli());
//         LocalTime result = InstantConversions.toLocalTime(date, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void calendarToLocalTime_UtcDefaultZone() {
//         // Calendar (UTC) set to the same instant.
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         Instant instant = Instant.parse("2023-03-25T15:30:45.123Z");
//         calendar.setTimeInMillis(instant.toEpochMilli());
//         LocalTime result = InstantConversions.toLocalTime(calendar, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void longEpochMillisToLocalTime_UtcDefaultZone() {
//         // Primitive long representing epoch milliseconds.
//         long epochMillis = Instant.parse("2023-03-25T15:30:45.123Z").toEpochMilli();
//         LocalTime result = InstantConversions.toLocalTime(epochMillis, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void stringIso8601ToLocalTime_UtcDefaultZone() {
//         // ISO‑8601 string with 'Z' offset.
//         String iso = "2023-03-25T15:30:45.123Z";
//         LocalTime result = InstantConversions.toLocalTime(iso, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void zonedDateTimeToLocalTime_SameZone() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 25, 15, 30, 45, 123_000_000, ZoneId.of("UTC"));
//         LocalTime result = InstantConversions.toLocalTime(zdt, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void offsetDateTimeToLocalTime_SameOffset() {
//         OffsetDateTime odt = OffsetDateTime.of(2023, 3, 25, 15, 30, 45, 123_000_000, ZoneOffset.UTC);
//         LocalTime result = InstantConversions.toLocalTime(odt, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void localDateTimeToLocalTime_DefaultZone() {
//         // Interpreted as being in the system default zone (UTC for these tests).
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 25, 15, 30, 45, 123_000_000);
//         LocalTime result = InstantConversions.toLocalTime(ldt, converter);
//         assertEquals(LocalTime.of(15, 30, 45, 123_000_000), result);
//     }

//     @Test
//     void nullInputHandling() {
//         // Null source should result in NPE because toZonedDateTime dereferences it.
//         assertThrows(NullPointerException.class, () -> InstantConversions.toLocalTime(null, converter));
//     }
}