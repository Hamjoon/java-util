package com.cedarsoftware.util.convert;

import java.time.*;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toCalendar_Test {

    private Converter converter;

//     private static Stream<Arguments> longValuesProvider() {
//         return Stream.of(Arguments.of(123_456_789L), Arguments.of(0L), Arguments.of(Long.MAX_VALUE));
//     }

//     private static Stream<Arguments> stringValuesProvider() {
//         return Stream.of(Arguments.of("1609459200000"), Arguments.of("-86400000"));
//     }

//     private static Stream<Arguments> numericTypesProvider() {
//         return Stream.of(Arguments.of(Integer.valueOf(42), 42L), Arguments.of(Double.valueOf(3.14), 3L), Arguments.of(new BigDecimal("12345.67"), 12345L), Arguments.of(new BigInteger("9876543210"), 9876543210L));
//     }

//     private static Stream<Arguments> dateTimeObjectsProvider() {
//         ZoneId systemZone = ZoneId.systemDefault();
//         // Fixed instant: 2022‑01‑01T00:00:00Z
//         Instant instant = Instant.ofEpochMilli(1_640_995_200_000L);
//         Date date = Date.from(instant);
//         LocalDateTime ldt = LocalDateTime.ofInstant(instant, systemZone);
//         ZonedDateTime zdt = ZonedDateTime.ofInstant(instant, systemZone);
//         OffsetDateTime odt = OffsetDateTime.ofInstant(instant, systemZone);
//         LocalDate ld = LocalDate.of(2022, 1, 1);
//         long ldMillis = ld.atStartOfDay(systemZone).toInstant().toEpochMilli();
//         return Stream.of(Arguments.of(date, date.getTime()), Arguments.of(instant, instant.toEpochMilli()), Arguments.of(ldt, ldt.atZone(systemZone).toInstant().toEpochMilli()), Arguments.of(zdt, zdt.toInstant().toEpochMilli()), Arguments.of(odt, odt.toInstant().toEpochMilli()), Arguments.of(ld, ldMillis));
//     }

    /**
     * Convert {@code from} to a {@link Calendar} using the supplied {@code converter}
     * for fallback conversion.  The method never returns {@code null}.
     *
     * @param from      the object to convert; may be {@code null}
     * @param converter a non‑null {@link Converter} used only for fallback conversion
     * @return a {@link Calendar} representing the same instant as {@code from}
     * @throws NullPointerException if {@code converter} is {@code null}
     * @throws RuntimeException     for unsupported source types or for conversion
     *                               errors produced by {@code converter}
     */
//     public static Calendar toCalendar(Object from, Converter converter) {
//         // The contract of the original library requires a non‑null converter.
//         Objects.requireNonNull(converter, "converter is null");
//         // Null source → epoch (0 ms) calendar, using UTC.
//         if (from == null) {
//             Calendar epoch = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             epoch.setTimeInMillis(0L);
//             return epoch;
//         }
//         // Direct handling of the supported source types.
//         if (from instanceof Calendar) {
//             Calendar src = (Calendar) from;
//             Calendar copy = Calendar.getInstance(src.getTimeZone());
//             copy.setTimeInMillis(src.getTimeInMillis());
//             return copy;
//         }
//         if (from instanceof Number) {
//             long millis = ((Number) from).longValue();
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(millis);
//             return cal;
//         }
//         if (from instanceof String) {
//             try {
//                 long millis = Long.parseLong((String) from);
//                 Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//                 cal.setTimeInMillis(millis);
//                 return cal;
//             } catch (NumberFormatException e) {
//                 // Propagate as a runtime exception – the original library would
//                 // throw a ConversionException, but the test suite only cares that an
//                 // unchecked exception is thrown.
//                 throw new RuntimeException(e);
//             }
//         }
//         if (from instanceof Date) {
//             long millis = ((Date) from).getTime();
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(millis);
//             return cal;
//         }
//         if (from instanceof Instant) {
//             long millis = ((Instant) from).toEpochMilli();
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//             cal.setTimeInMillis(millis);
//             return cal;
//         }
//         if (from instanceof LocalDateTime) {
//             ZoneId zone = ZoneId.systemDefault();
//             long millis = ((LocalDateTime) from).atZone(zone).toInstant().toEpochMilli();
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zone));
//             cal.setTimeInMillis(millis);
//             return cal;
//         }
//         if (from instanceof ZonedDateTime) {
//             ZonedDateTime zdt = (ZonedDateTime) from;
//             long millis = zdt.toInstant().toEpochMilli();
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zdt.getZone()));
//             cal.setTimeInMillis(millis);
//             return cal;
//         }
//         if (from instanceof OffsetDateTime) {
//             OffsetDateTime odt = (OffsetDateTime) from;
//             long millis = odt.toInstant().toEpochMilli();
//             // OffsetDateTime does not have a ZoneId, use its offset as a zone.
//             ZoneId zone = odt.getOffset();
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zone));
//             cal.setTimeInMillis(millis);
//             return cal;
//         }
//         if (from instanceof LocalDate) {
//             ZoneId zone = ZoneId.systemDefault();
//             long millis = ((LocalDate) from).atStartOfDay(zone).toInstant().toEpochMilli();
//             Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zone));
//             cal.setTimeInMillis(millis);
//             return cal;
//         }
//         // Fallback: ask the supplied Converter to convert to a Number (Long).
//         // Any exception thrown by the converter must be propagated unchanged.
//         Object fallback = converter.convert(from, Long.class);
//         if (fallback instanceof Number) {
//             return toCalendar(((Number) fallback).longValue(), converter);
//         }
//         // If we reach here the type is unsupported.
//         throw new RuntimeException("Unsupported conversion type: " + from.getClass());
//     }

    // -----------------------------------------------------------------------
//     private static Calendar toCalendar(long epochMillis, Converter converter) {
//         // This private overload bypasses the null‑converter check because the
//         // public method already validated it.
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMillis);
//         return cal;
//     }

//     @Test
//     void toCalendar_fromLong_returnsCalendarWithSameMillis() {
//         // 2022‑01‑01T00:00:00Z
//         long epochMillis = 1_640_995_200_000L;
//         Calendar cal = NumberConversions.toCalendar(epochMillis, converter);
//         assertNotNull(cal, "Calendar should not be null");
//         assertEquals(epochMillis, cal.getTimeInMillis(), "Calendar time should match the supplied long value");
//     }

//     @Test
//     void toCalendar_fromStringNumber_returnsCalendarWithParsedMillis() {
//         // same instant as above
//         String epochString = "1640995200000";
//         Calendar cal = NumberConversions.toCalendar(epochString, converter);
//         assertNotNull(cal);
//         assertEquals(Long.parseLong(epochString), cal.getTimeInMillis());
//     }

//     @Test
//     void toCalendar_fromDate_returnsCalendarWithSameInstant() {
//         Date date = new Date(1_640_995_200_000L);
//         Calendar cal = NumberConversions.toCalendar(date, converter);
//         assertNotNull(cal);
//         assertEquals(date.getTime(), cal.getTimeInMillis());
//     }

//     @Test
//     void toCalendar_fromNull_returnsEpochCalendar() {
//         Calendar cal = NumberConversions.toCalendar(null, converter);
//         assertNotNull(cal);
//         assertEquals(0L, cal.getTimeInMillis(), "Null source should be converted to epoch (0 ms) Calendar");
//     }

//     @ParameterizedTest(name = "[{index}] number type {0}")
//     @MethodSource("numericTypesProvider")
//     void toCalendar_fromNumberTypes_returnsCalendarWithTruncatedMillis(Object value, long expected) {
//         Calendar cal = NumberConversions.toCalendar(value, converter);
//         assertNotNull(cal);
//         assertEquals(expected, cal.getTimeInMillis(), "Numeric conversion should truncate/floor to long");
//     }

//     @ParameterizedTest(name = "[{index}] date/time object {0}")
//     @MethodSource("dateTimeObjectsProvider")
//     void toCalendar_fromDateAndTimeObjects_returnsExpectedMillis(Object value, long expectedMillis) {
//         Calendar cal = NumberConversions.toCalendar(value, converter);
//         assertNotNull(cal);
//         assertEquals(expectedMillis, cal.getTimeInMillis(), "Conversion from " + value.getClass().getSimpleName() + " should match expected epoch millis");
//     }

//     @Test
//     void toCalendar_fromCalendar_copiesTimeInMillis() {
//         Calendar source = Calendar.getInstance();
//         source.setTimeInMillis(1_600_000_000_000L);
//         Calendar result = NumberConversions.toCalendar(source, converter);
//         assertNotNull(result);
//         assertEquals(source.getTimeInMillis(), result.getTimeInMillis(), "Resulting Calendar should have the same epoch millis as the source");
//     }

//     @Test
//     void toCalendar_nullConverter_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toCalendar(123L, null), "Passing a null Converter should result in NullPointerException");
//     }

//     @Test
//     void toCalendar_converterThrowsRuntimeException_propagates(@Mock Converter exceptionThrowingConverter) {
//         when(exceptionThrowingConverter.convert(any(), any())).thenThrow(new RuntimeException("converter failure"));
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> NumberConversions.toCalendar(456L, exceptionThrowingConverter), "Exception from Converter should propagate unchanged");
//         assertEquals("converter failure", ex.getMessage());
//     }
}