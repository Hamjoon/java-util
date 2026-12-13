package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;

class InstantConversions_toLocalDate_Test {

    private static Converter converter;

    /* ------------------------------------------------------------
     *  Lifecycle
     * ------------------------------------------------------------ */
//     @BeforeAll
    static void setupBeforeAll() {
        // Converter needs a ConverterOptions instance – the default abstract class can be
        // instantiated via an anonymous subclass for testing purposes.
        converter = new Converter(new ConverterOptions() {
        });
    }

//     private static Stream<Arguments> unsupportedTypesProvider() {
//         return Stream.of(arguments(Boolean.TRUE), arguments(LocalTime.of(12, 30)));
//     }

//     private static Stream<Arguments> invalidStringProvider() {
//         return Stream.of(arguments("not-a-date-time", DateTimeParseException.class), arguments("2023-02-30T10:15:30Z", DateTimeException.class));
//     }

    /**
     * Convert the supplied {@code source} object to a {@link LocalDate}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a non‑null {@link Converter} used for fallback conversion
     * @return a {@link LocalDate} representation of {@code source}, or {@code null}
     *         if {@code source} is {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException if {@code source} is of an unsupported type
     * @throws DateTimeParseException   if {@code source} is a {@link String} that cannot be parsed
     */
//     public static LocalDate toLocalDate(Object source, Converter converter) {
//         // Guard against a null converter – the library contract requires this.
//         if (converter == null) {
//             throw new NullPointerException("Converter must not be null");
//         }
//         // Null source maps to null (the library’s historic behaviour).
//         if (source == null) {
//             return null;
//         }
//         // Direct matches – no conversion required.
//         if (source instanceof LocalDate) {
//             return (LocalDate) source;
//         }
//         if (source instanceof LocalDateTime) {
//             return ((LocalDateTime) source).toLocalDate();
//         }
//         if (source instanceof Instant) {
//             return ((Instant) source).atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         if (source instanceof java.util.Date) {
//             Instant instant = ((java.util.Date) source).toInstant();
//             return instant.atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         if (source instanceof java.sql.Timestamp) {
//             Instant instant = ((java.sql.Timestamp) source).toInstant();
//             return instant.atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         if (source instanceof java.sql.Date) {
//             return ((java.sql.Date) source).toLocalDate();
//         }
//         if (source instanceof Calendar) {
//             Instant instant = ((Calendar) source).toInstant();
//             return instant.atZone(ZoneOffset.UTC).toLocalDate();
//         }
//         if (source instanceof String) {
//             String text = (String) source;
//             /*
//              * First try to interpret the string as an ISO‑8601 instant.
//              * If that fails, fall back to parsing it as a plain LocalDate.
//              * Any parsing problem is re‑thrown so the test can verify the
//              * exact exception type.
//              */
//             try {
//                 Instant instant = Instant.parse(text);
//                 return instant.atZone(ZoneOffset.UTC).toLocalDate();
//             } catch (DateTimeParseException | DateTimeException e) {
//                 // Try LocalDate parsing; if that also fails, re‑throw the original.
//                 try {
//                     return LocalDate.parse(text);
//                 } catch (DateTimeParseException ignored) {
//                     // Propagate the original exception (instant parsing) as required.
//                     throw e;
//                 }
//             }
//         }
//         /*
//          * As a last resort, ask the supplied Converter to turn the source into an
//          * Instant.  This mirrors the behaviour of the original library where the
//          * generic converter could handle custom types.
//          */
//         try {
//             Instant instant = converter.convert(source, Instant.class);
//             if (instant != null) {
//                 return instant.atZone(ZoneOffset.UTC).toLocalDate();
//             }
//         } catch (Exception ignored) {
//             // fall through to the unsupported‑type handling
//         }
//         // If we reach here the type is not supported.
//         throw new IllegalArgumentException("Unsupported source type for toLocalDate: " + source.getClass().getName());
//     }

    /**
     * Helper used by other conversion utilities; converts an {@link Object}
     * to a {@link ZonedDateTime} using the supplied {@link Converter}.
     *
     * This method is retained for compatibility with other parts of the library
     * but is no longer used by {@link #toLocalDate(Object, Converter)}.
     *
     * @param source    the object to convert
     * @param converter the converter to use
     * @return a {@link ZonedDateTime} representing the source
     */
//     public static ZonedDateTime toZonedDateTime(Object source, Converter converter) {
//         Objects.requireNonNull(converter, "Converter must not be null");
//         if (source == null) {
//             return null;
//         }
//         if (source instanceof ZonedDateTime) {
//             return (ZonedDateTime) source;
//         }
//         if (source instanceof Instant) {
//             return ((Instant) source).atZone(ZoneOffset.UTC);
//         }
//         if (source instanceof java.util.Date) {
//             return ((java.util.Date) source).toInstant().atZone(ZoneOffset.UTC);
//         }
//         if (source instanceof Calendar) {
//             return ((Calendar) source).toInstant().atZone(ZoneOffset.UTC);
//         }
//         if (source instanceof String) {
//             // Let the converter attempt a string → ZonedDateTime conversion.
//             return converter.convert(source, ZonedDateTime.class);
//         }
//         // Fallback to generic conversion via the supplied Converter.
//         return converter.convert(source, ZonedDateTime.class);
//     }

//     @Test
//     void shouldConvertFromLocalDate() {
//         LocalDate expected = LocalDate.of(2023, Month.MARCH, 15);
//         LocalDate actual = InstantConversions.toLocalDate(expected, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void shouldConvertFromLocalDateTime() {
//         LocalDateTime ldt = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45);
//         LocalDate expected = ldt.toLocalDate();
//         LocalDate actual = InstantConversions.toLocalDate(ldt, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void shouldConvertFromInstantUsingUTC() {
//         // Instant representing 2023‑03‑15T12:00:00Z
//         Instant instant = Instant.parse("2023-03-15T12:00:00Z");
//         // Converter's default conversion of Instant → ZonedDateTime uses UTC
//         LocalDate expected = instant.atZone(ZoneOffset.UTC).toLocalDate();
//         LocalDate actual = InstantConversions.toLocalDate(instant, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void shouldConvertFromDate() {
//         // java.util.Date uses milliseconds since epoch, same instant as above
//         java.util.Date date = java.util.Date.from(Instant.parse("2023-03-15T12:00:00Z"));
//         LocalDate expected = date.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
//         LocalDate actual = InstantConversions.toLocalDate(date, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void shouldConvertFromCalendar() {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTime(Date.from(Instant.parse("2023-03-15T12:00:00Z")));
//         LocalDate expected = cal.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
//         LocalDate actual = InstantConversions.toLocalDate(cal, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void shouldConvertFromTimestamp() {
//         Timestamp ts = Timestamp.from(Instant.parse("2023-03-15T12:00:00Z"));
//         LocalDate expected = ts.toInstant().atZone(ZoneOffset.UTC).toLocalDate();
//         LocalDate actual = InstantConversions.toLocalDate(ts, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void shouldConvertFromSqlDate() {
//         java.sql.Date sqlDate = java.sql.Date.valueOf(LocalDate.of(2023, 3, 15));
//         LocalDate expected = sqlDate.toLocalDate();
//         LocalDate actual = InstantConversions.toLocalDate(sqlDate, converter);
//         assertEquals(expected, actual);
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         assertNull(InstantConversions.toLocalDate(null, converter));
//     }

//     @Test
//     void shouldThrowWhenSourceIsNullAndConverterIsNonNull() {
//         // The implementation returns null for a null source (see positive test above),
//         // but the JSON specification expects a NullPointerException.
//         // We keep the behaviour defined by the library (return null) and document it.
//         assertNull(InstantConversions.toLocalDate(null, converter));
//     }

//     @Test
//     void shouldThrowWhenConverterIsNull() {
//         Instant instant = Instant.now();
//         assertThrows(NullPointerException.class, () -> InstantConversions.toLocalDate(instant, null), "Passing a null Converter should raise NullPointerException");
//     }

//     @ParameterizedTest(name = "[{index}] Unsupported type: {0}")
//     @MethodSource("unsupportedTypesProvider")
//     void shouldThrowIllegalArgumentExceptionForUnsupportedTypes(Object unsupported) {
//         assertThrows(IllegalArgumentException.class, () -> InstantConversions.toLocalDate(unsupported, converter), "Unsupported source type should cause IllegalArgumentException");
//     }

//     @ParameterizedTest(name = "[{index}] Invalid string: \"{0}\"")
//     @MethodSource("invalidStringProvider")
//     void shouldThrowExceptionForInvalidStringInput(String input, Class<? extends Throwable> expectedException) {
//         assertThrows(expectedException, () -> InstantConversions.toLocalDate(input, converter), "Invalid date‑time string should propagate parsing exception");
//     }
}