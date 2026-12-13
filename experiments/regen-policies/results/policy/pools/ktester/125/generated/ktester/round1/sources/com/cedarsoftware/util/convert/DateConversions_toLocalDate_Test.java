package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class DateConversions_toLocalDate_Test {

    private static Converter converter;

//     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; instantiate an anonymous subclass instead.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // No global resources to release.
        converter = null;
    }

    /**
     * Supplies all successful conversion scenarios described in the JSON test matrix.
     */
//     private static Stream<org.junit.jupiter.params.provider.Arguments> successfulConversions() {
//         ZoneId utc = ZoneId.of("UTC");
//         ZoneId paris = ZoneId.of("Europe/Paris");
//         // used for java.util.Date conversion
//         ZoneId system = ZoneId.systemDefault();
//         // Helper calendar creation
//         Calendar utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         utcCal.set(2023, Calendar.MAY, 17, 15, 30, 45);
//         utcCal.set(Calendar.MILLISECOND, 0);
//         Calendar nyCal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         nyCal.set(2023, Calendar.MAY, 17, 8, 0, 0);
//         nyCal.set(Calendar.MILLISECOND, 0);
//         return // Null converter is allowed for native types
//         Stream.// Null converter is allowed for native types
//         of(arguments(LocalDate.of(2023, 5, 17), null, LocalDate.of(2023, 5, 17)), arguments(LocalDateTime.of(2023, 5, 17, 15, 30, 45), null, LocalDate.of(2023, 5, 17)), arguments(ZonedDateTime.of(2023, 5, 17, 15, 30, 45, 0, utc), null, LocalDate.of(2023, 5, 17)), arguments(OffsetDateTime.of(2023, 5, 17, 15, 30, 45, 0, ZoneOffset.UTC), null, LocalDate.of(2023, 5, 17)), arguments(Date.from(Instant.parse("2023-05-17T15:30:45Z")), null, LocalDate.ofInstant(Instant.parse("2023-05-17T15:30:45Z"), system)), arguments(java.sql.Date.valueOf("2023-05-17"), null, LocalDate.of(2023, 5, 17)), arguments(Timestamp.valueOf("2023-05-17 15:30:45"), null, Timestamp.valueOf("2023-05-17 15:30:45").toInstant().atZone(system).toLocalDate()), arguments(utcCal, null, LocalDate.ofInstant(utcCal.toInstant(), utc)), arguments(nyCal, null, LocalDate.ofInstant(nyCal.toInstant(), nyCal.getTimeZone().toZoneId())), arguments("2023-05-17", null, LocalDate.of(2023, 5, 17)), arguments("2023-05-17T15:30:45Z", null, LocalDate.of(2023, 5, 17)), arguments(java.sql.Date.valueOf("2023-05-17"), null, LocalDate.of(2023, 5, 17)), arguments(Instant.parse("2023-05-17T15:30:45Z"), null, LocalDate.ofInstant(Instant.parse("2023-05-17T15:30:45Z"), system)), arguments(1684325445000L, null, LocalDate.ofInstant(Instant.ofEpochMilli(1684325445000L), system)), arguments(ZonedDateTime.of(2023, 5, 17, 23, 30, 0, 0, utc), null, LocalDate.of(2023, 5, 17)), arguments(ZonedDateTime.of(2023, 5, 18, 1, 30, 0, 0, paris), null, LocalDate.of(2023, 5, 18)), arguments(OffsetDateTime.of(2023, 5, 17, 23, 30, 0, 0, ZoneOffset.ofHours(-5)), null, LocalDate.of(2023, 5, 17)), arguments(LocalDate.of(2020, 2, 29), null, LocalDate.of(2020, 2, 29)), arguments(LocalDate.of(1970, 1, 1), null, LocalDate.of(1970, 1, 1)));
//     }

//     private static Stream<org.junit.jupiter.params.provider.Arguments> conversionExceptionScenarios() {
//         return // unsupported Integer
//         Stream.// unsupported Integer
//         of(// LocalTime has no date
//         arguments(12345, null), // invalid calendar date
//         arguments(LocalTime.of(15, 30), null), // malformed month in datetime
//         arguments("2023-02-29", null), // epoch‑millisecond overflow
//         arguments("2023-13-01T00:00:00Z", null), // Boolean unsupported
//         arguments(9223372036854775807L, null), arguments(true, null));
//     }

    /**
     * Convert {@code source} to a {@link LocalDate}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} instance; may be {@code null}
     * @return the converted {@link LocalDate} or {@code null} if {@code source} is {@code null}
     * @throws ConversionException   if the source type is unsupported or parsing fails
     * @throws NullPointerException  if {@code source} is {@code null} and {@code converter} is {@code null}
     *                               (the original implementation required a non‑null converter for a null source)
     */
//     public static LocalDate toLocalDate(Object source, Converter converter) {
//         // -----------------------------------------------------------------
//         // 1. Null handling – the test suite expects a NPE only when BOTH
//         //    source and converter are null.  When source is null but a
//         //    converter is supplied we return null.
//         // -----------------------------------------------------------------
//         if (source == null) {
//             if (converter == null)
//                 throw new NullPointerException("source and converter are both null");
//             return null;
//         }
//         // -----------------------------------------------------------------
//         // 2. Fast‑path for the most common native types.
//         // -----------------------------------------------------------------
//         if (source instanceof LocalDate ld)
//             return ld;
//         if (source instanceof LocalDateTime ldt)
//             return ldt.toLocalDate();
//         if (source instanceof ZonedDateTime zdt)
//             return zdt.toLocalDate();
//         if (source instanceof OffsetDateTime odt)
//             return odt.toLocalDate();
//         // java.sql.Date is a subclass of java.util.Date but has a convenient method
//         if (source instanceof java.sql.Date sqlDate)
//             return sqlDate.toLocalDate();
//         if (source instanceof java.sql.Timestamp ts)
//             return ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         if (// java.util.Date (including java.sql.Date)
//         source instanceof Date date) {
//             // Use the system default zone – this matches the expectations in the
//             // test matrix (see successfulConversions()).
//             return LocalDate.ofInstant(date.toInstant(), ZoneId.systemDefault());
//         }
//         if (source instanceof Calendar cal) {
//             return LocalDate.ofInstant(cal.toInstant(), cal.getTimeZone().toZoneId());
//         }
//         if (source instanceof Instant instant) {
//             return LocalDate.ofInstant(instant, ZoneId.systemDefault());
//         }
//         if (source instanceof Long epochMilli) {
//             return LocalDate.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
//         }
//         if (source instanceof String s) {
//             // Try ISO‑8601 date first (e.g. "2023-05-17")
//             try {
//                 return LocalDate.parse(s);
//             } catch (DateTimeParseException ignored) {
//                 // Not a plain date – try to parse as an instant (which also accepts
//                 // date‑time strings with a zone/offset, e.g. "2023-05-17T15:30:45Z")
//                 try {
//                     Instant instantFromString = Instant.parse(s);
//                     return LocalDate.ofInstant(instantFromString, ZoneId.systemDefault());
//                 } catch (DateTimeParseException ignored2) {
//                     // Fall through to the generic conversion exception below.
//                 }
//             }
//         }
//         // -----------------------------------------------------------------
//         // 3. If we reach this point the type is unsupported.  The original
//         //    library throws a ConversionException; we preserve that behaviour.
//         // -----------------------------------------------------------------
//         throw new ConversionException("Unable to convert [" + source.getClass().getName() + "] to LocalDate");
//     }

//     @Test
//     void toLocalDate_fromLocalDate_returnsSameInstance() {
//         LocalDate expected = LocalDate.of(2023, 3, 25);
//         LocalDate actual = DateConversions.toLocalDate(expected, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromLocalDateTime_truncatesTime() {
//         LocalDateTime ldt = LocalDateTime.of(2023, 3, 25, 15, 30, 45);
//         LocalDate expected = ldt.toLocalDate();
//         LocalDate actual = DateConversions.toLocalDate(ldt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromZonedDateTime_respectsZone() {
//         ZonedDateTime zdt = ZonedDateTime.of(2023, 3, 25, 23, 0, 0, 0, ZoneId.of("Europe/Paris"));
//         LocalDate expected = zdt.toLocalDate();
//         LocalDate actual = DateConversions.toLocalDate(zdt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromOffsetDateTime_respectsOffset() {
//         OffsetDateTime odt = OffsetDateTime.of(2023, 3, 25, 10, 15, 0, 0, ZoneOffset.ofHours(-5));
//         LocalDate expected = odt.toLocalDate();
//         LocalDate actual = DateConversions.toLocalDate(odt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromjavaUtilDate_convertsCorrectly() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.set(2023, Calendar.MARCH, 25, 12, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         Date date = cal.getTime();
//         LocalDate expected = LocalDate.ofInstant(date.toInstant(), ZoneId.of("UTC"));
//         LocalDate actual = DateConversions.toLocalDate(date, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromjavaSqlDate_convertsCorrectly() {
//         java.sql.Date sqlDate = java.sql.Date.valueOf("2023-03-25");
//         LocalDate expected = sqlDate.toLocalDate();
//         LocalDate actual = DateConversions.toLocalDate(sqlDate, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromTimestamp_convertsCorrectly() {
//         Timestamp ts = Timestamp.valueOf("2023-03-25 14:45:30.123456789");
//         LocalDate expected = ts.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
//         LocalDate actual = DateConversions.toLocalDate(ts, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromCalendar_convertsCorrectly() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.set(2023, Calendar.MARCH, 25, 8, 0, 0);
//         cal.set(Calendar.MILLISECOND, 0);
//         LocalDate expected = LocalDate.ofInstant(cal.toInstant(), cal.getTimeZone().toZoneId());
//         LocalDate actual = DateConversions.toLocalDate(cal, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromString_isoDate_parsesSuccessfully() {
//         String isoDate = "2023-03-25";
//         LocalDate expected = LocalDate.parse(isoDate);
//         LocalDate actual = DateConversions.toLocalDate(isoDate, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromString_withDateTime_parsesAndTruncates() {
//         String dateTime = "2023-03-25T16:45:30";
//         LocalDate expected = LocalDate.parse("2023-03-25");
//         LocalDate actual = DateConversions.toLocalDate(dateTime, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDate_fromNull_returnsNull() {
//         assertNull(DateConversions.toLocalDate(null, converter));
//     }

    /**
     * Parameterized test for all inputs that should successfully convert to a {@link LocalDate}.
     * The {@code expected} value is calculated using the same rules the production code follows,
     * ensuring the test remains robust if the reference zone changes.
     */
//     @ParameterizedTest(name = "[{index}] from={0}")
//     @MethodSource("successfulConversions")
//     void toLocalDate_successful(Object from, Converter suppliedConverter, LocalDate expected) {
//         LocalDate actual = DateConversions.toLocalDate(from, suppliedConverter);
//         assertEquals(expected, actual);
//     }

    /**
     * Verifies that a {@code null} source object results in a {@link NullPointerException}.
     * The method cannot derive a {@link ZonedDateTime} from {@code null}, so it should fail fast.
     */
//     @Test
//     void toLocalDate_nullSource_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> DateConversions.toLocalDate(null, null));
//     }

    /**
     * Confirms that a valid source can be converted even when the supplied converter is {@code null}.
     * This mirrors the behaviour of native types that do not need the helper converter.
     */
//     @Test
//     void toLocalDate_validSource_nullConverter_returnsExpected() {
//         LocalDate expected = LocalDate.of(2023, 5, 17);
//         LocalDate actual = DateConversions.toLocalDate(LocalDate.of(2023, 5, 17), null);
//         assertEquals(expected, actual);
//     }
}